package controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import dao.*;
import model.*;
import service.*;
import util.AnhTaiSan;
import util.DinhDang;

@WebServlet("/app/*")
@MultipartConfig(maxFileSize = 8_000_000, maxRequestSize = 8_200_000)
public final class DriveHubServlet extends HttpServlet {
    private final XeDAO xe = new XeDAO();
    private final KhachHangDAO khach = new KhachHangDAO();
    private final HopDongDAO hopDong = new HopDongDAO();
    private final TaiKhoanDAO taiKhoan = new TaiKhoanDAO();
    private final CauHinhDAO cauHinh = new CauHinhDAO();
    private final TongQuanDAO tongQuan = new TongQuanDAO();
    private final HoSoService hoSo = new HoSoService();
    private final ThongKeService thongKe = new ThongKeService();

    public record ThongBao(String text, boolean loi) {}

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        var p = new ThamSo(req);
        var account = account(req);
        var homNay = DinhDang.homNay();
        String path = path(req);
        try {
            switch (path) {
                case "/", "/dashboard" -> dashboard(req, res, account, homNay);
                case "/vehicles" -> vehicles(req, res, p);
                case "/vehicle" -> {
                    int ma = p.id("id");
                    req.setAttribute("vehicle", xe.lay(ma));
                    req.setAttribute("history", hopDong.tim(account, new HopDongDAO.Loc("", null, null, null, ma, null)));
                    view(req, res, "vehicle", "Chi tiết phương tiện", "vehicles");
                }
                case "/image" -> anh(req, res, xe.lay(p.id("id")));
                case "/customers" -> customers(req, res, p);
                case "/customer" -> {
                    int ma = p.id("id");
                    req.setAttribute("customer", khach.lay(ma));
                    var lichSu = hopDong.tim(account, new HopDongDAO.Loc("", null, null, null, null, ma));
                    req.setAttribute("history", lichSu);
                    req.setAttribute("rentCount", lichSu.stream().filter(h -> h.daNhan() != null).count());
                    req.setAttribute("rentTotal", lichSu.stream().filter(h -> h.thanhToan() != null)
                            .map(h -> h.thanhToan().chiPhi().tongTien()).reduce(BigDecimal.ZERO, BigDecimal::add));
                    view(req, res, "customer", "Chi tiết khách hàng", "customers");
                }
                case "/rent" -> rent(req, res, p, homNay);
                case "/returns" -> returns(req, res, p, account);
                case "/contracts" -> contracts(req, res, p, account);
                case "/contract" -> {
                    req.setAttribute("contract", hopDong.lay(account, p.id("id")));
                    view(req, res, "contract", "Chi tiết hợp đồng", "contracts");
                }
                case "/calendar" -> calendar(req, res, p, account, homNay);
                case "/pdf" -> pdf(req, res, p, account);
                case "/revenue", "/revenue.csv" -> revenue(req, res, p, account, homNay, path.endsWith(".csv"));
                case "/accounts" -> accounts(req, res, p, account);
                case "/settings" -> {
                    req.setAttribute("store", cauHinh.lay(account));
                    view(req, res, "settings", "Cài đặt", "settings");
                }
                default -> res.sendError(404);
            }
        } catch (IllegalArgumentException ex) {
            req.setAttribute("message", ex.getMessage());
            res.setStatus(400);
            view(req, res, "problem", "Không thể tải trang", "");
        } catch (SQLException ex) {
            loiDuLieu(res, ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        var p = new ThamSo(req);
        var account = account(req);
        String path = path(req);
        String quayLai = switch (path) {
            case "/vehicle-save", "/vehicle-delete" -> "/vehicles";
            case "/customer-save", "/customer-delete" -> "/customers";
            case "/rent" -> "/rent";
            case "/handover", "/cancel" -> "/contracts";
            case "/return-preview", "/return" -> "/returns";
            case "/accounts" -> "/accounts";
            case "/password", "/store" -> "/settings";
            default -> "/dashboard";
        };
        try {
            switch (path) {
                case "/logout" -> {
                    req.getSession().invalidate();
                    res.sendRedirect(req.getContextPath() + "/login");
                }
                case "/vehicle-save" -> {
                    int ma = p.so("id", 0);
                    if (ma > 0) quayLai += "?edit=" + ma;
                    luuXe(req, p, account, ma);
                    chuyen(req, res, "/vehicles", "Đã lưu phương tiện.", false);
                }
                case "/vehicle-delete" -> {
                    int ma = p.id("id");
                    quayLai = "/vehicle?id=" + ma;
                    hoSo.xoaXe(account, ma);
                    chuyen(req, res, "/vehicles", "Đã xóa phương tiện.", false);
                }
                case "/customer-save" -> {
                    int ma = p.so("id", 0);
                    boolean thue = p.check("rent");
                    if (thue) quayLai = "/rent";
                    else if (ma > 0) quayLai += "?edit=" + ma;
                    int maMoi = hoSo.luuKhach(account, new KhachHang(ma, p.text("name", 100), p.text("cccd", 12),
                            p.text("phone", 16), p.text("address", 250), p.text("license", 25)));
                    chuyen(req, res, thue ? "/rent?step=2&customer=" + maMoi : "/customers", "Đã lưu hồ sơ khách hàng.", false);
                }
                case "/customer-delete" -> {
                    int ma = p.id("id");
                    quayLai = "/customer?id=" + ma;
                    hoSo.xoaKhach(account, ma);
                    chuyen(req, res, "/customers", "Đã xóa hồ sơ khách hàng.", false);
                }
                case "/rent" -> {
                    int k = p.id("customer");
                    var nhan = p.ngay("start", null);
                    var tra = p.ngay("end", null);
                    quayLai = "/rent?step=3&customer=" + k + "&start=" + nhan + "&end=" + tra;
                    khach.lay(k);
                    int ma = hopDong.dat(account, p.id("vehicle"), k, nhan, tra,
                            p.tien("deposit", "Tiền cọc", BigDecimal.ZERO), p.text("notes", 500), p.tien("rate", "Đơn giá", null));
                    chuyen(req, res, "/contract?id=" + ma, "Đã tạo hợp đồng. Bàn giao khi khách đến nhận xe.", false);
                }
                case "/handover", "/cancel" -> {
                    int ma = p.id("id");
                    quayLai = "/contract?id=" + ma;
                    boolean huy = path.equals("/cancel");
                    if (huy) hopDong.huy(account, ma);
                    else hopDong.banGiao(account, ma, p.ngay("date", null));
                    chuyen(req, res, quayLai, huy ? "Đã hủy hợp đồng và ghi nhận hoàn cọc." : "Đã ghi nhận bàn giao xe.", false);
                }
                case "/return-preview", "/return" -> {
                    int ma = p.id("id");
                    quayLai = "/returns?id=" + ma;
                    traXe(req, res, p, account, ma, path.equals("/return-preview"), quayLai);
                }
                case "/accounts" -> {
                    int ma = p.so("id", 0);
                    if (ma > 0) quayLai += "?edit=" + ma;
                    luuTaiKhoan(p, account, ma);
                    chuyen(req, res, "/accounts", "Đã lưu tài khoản.", false);
                }
                case "/store" -> {
                    cauHinh.luu(account, new CauHinh(p.text("name", 120), p.text("address", 250), p.text("phone", 16),
                            p.tien("lateRate", "Tỷ lệ quá hạn", null)));
                    chuyen(req, res, quayLai, "Đã lưu cài đặt cửa hàng.", false);
                }
                case "/password" -> {
                    doiMatKhau(p, account);
                    req.changeSessionId();
                    filter.AuthenticationFilter.doiCsrf(req.getSession());
                    chuyen(req, res, quayLai, "Đã đổi mật khẩu.", false);
                }
                default -> res.sendError(405);
            }
        } catch (IllegalArgumentException ex) {
            chuyen(req, res, quayLai, ex.getMessage(), true);
        } catch (IllegalStateException ex) {
            chuyen(req, res, quayLai, "Tệp tải lên quá lớn. Giới hạn 8 MB.", true);
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1205) chuyen(req, res, quayLai, "Dữ liệu đang được cập nhật. Vui lòng thử lại.", true);
            else loiDuLieu(res, ex);
        }
    }

    private void luuXe(HttpServletRequest req, ThamSo p, TaiKhoan account, int ma)
            throws IOException, ServletException, SQLException {
        var muc = new Xe(ma, p.text("name", 100), p.text("plate", 24),
                p.luaChon("type", Xe.Loai.class, Xe.Loai.O_TO), p.text("brand", 50), p.tien("rate", "Giá thuê", null),
                p.luaChon("status", Xe.TrangThai.class, Xe.TrangThai.SAN_SANG), p.soTuyChon("year"),
                p.text("color", 40), p.soTuyChon("seats"), p.text("notes", 500), null);
        Part file = req.getPart("photo");
        try (InputStream in = file == null || file.getSize() == 0 ? null : file.getInputStream()) {
            hoSo.luuXe(account, muc, in);
        }
    }

    private void traXe(HttpServletRequest req, HttpServletResponse res, ThamSo p, TaiKhoan account, int ma,
                       boolean tinhThu, String quayLai) throws SQLException, ServletException, IOException {
        LocalDate ngay = p.ngay("date", null);
        BigDecimal phuPhi = p.tien("fee", "Phụ phí", BigDecimal.ZERO);
        boolean baoDuong = p.check("maintenance");
        if (tinhThu) {
            HopDong h = hopDong.lay(account, ma);
            req.setAttribute("contract", h);
            req.setAttribute("returnDate", ngay);
            req.setAttribute("maintenance", baoDuong);
            req.setAttribute("quote", TinhTienThue.tinh(h, ngay, phuPhi, cauHinh.lay(account).tyLeQuaHan()));
            view(req, res, "return-preview", "Xác nhận trả xe", "returns");
        } else {
            hopDong.traXe(account, ma, ngay, phuPhi, p.tien("lateRate", "Tỷ lệ phí", null),
                    p.tien("total", "Tổng chi phí", null), baoDuong);
            chuyen(req, res, "/contract?id=" + ma, "Đã trả xe và ghi nhận thanh toán.", false);
        }
    }

    private void luuTaiKhoan(ThamSo p, TaiKhoan account, int ma) throws SQLException {
        char[] matKhau = p.matKhau("password");
        try {
            taiKhoan.luu(account, new TaiKhoan(ma, p.text("username", 50), p.text("name", 100),
                    p.luaChon("role", TaiKhoan.VaiTro.class, TaiKhoan.VaiTro.NHAN_VIEN), p.check("locked")), matKhau);
        } catch (SQLException ex) {
            if (HoSoService.trung(ex)) throw new IllegalArgumentException("Tên đăng nhập đã được sử dụng.");
            throw ex;
        } finally {
            Arrays.fill(matKhau, '\0');
        }
    }

    private void doiMatKhau(ThamSo p, TaiKhoan account) throws SQLException {
        char[] cu = p.matKhau("current");
        char[] moi = p.matKhau("password");
        char[] xacNhan = p.matKhau("confirm");
        try {
            if (!Arrays.equals(moi, xacNhan)) throw new IllegalArgumentException("Hai mật khẩu mới không khớp.");
            taiKhoan.doiMatKhau(account, cu, moi);
        } finally {
            Arrays.fill(cu, '\0');
            Arrays.fill(moi, '\0');
            Arrays.fill(xacNhan, '\0');
        }
    }

    private void dashboard(HttpServletRequest req, HttpServletResponse res, TaiKhoan account, LocalDate today)
            throws SQLException, ServletException, IOException {
        req.setAttribute("stats", tongQuan.lay(account, today));
        var ds = hopDong.tim(account, new HopDongDAO.Loc("", null, null, null, null, null));
        var sapDenHan = ds.stream().filter(h -> h.trangThai() == HopDong.TrangThai.DANG_THUE
                        && !h.duKien().isAfter(today.plusDays(7)))
                .sorted(Comparator.comparing(HopDong::duKien)).toList();
        req.setAttribute("due", sapDenHan.stream().limit(5).toList());
        req.setAttribute("overdue", sapDenHan.stream().filter(h -> h.duKien().isBefore(today)).count());
        req.setAttribute("recent", ds.stream().limit(6).toList());
        req.setAttribute("available", xe.timKiem("").stream().filter(x -> x.trangThai() == Xe.TrangThai.SAN_SANG).limit(5).toList());
        view(req, res, "dashboard", "Tổng quan", "dashboard");
    }

    private void vehicles(HttpServletRequest req, HttpServletResponse res, ThamSo p)
            throws SQLException, ServletException, IOException {
        var loc = new HoSoService.LocXe(p.text("q", 100), p.text("type", 15), p.text("brand", 50),
                p.text("status", 20), p.tienTuyChon("min", "Giá tối thiểu"), p.tienTuyChon("max", "Giá tối đa"), p.text("sort", 10));
        req.setAttribute("page", hoSo.danhSach(loc, p.so("p", 1)));
        req.setAttribute("brands", xe.timKiem("").stream().map(Xe::hang).distinct().sorted().toList());
        req.setAttribute("types", Xe.Loai.values());
        req.setAttribute("statuses", Xe.TrangThai.values());
        if (p.so("edit", 0) > 0) req.setAttribute("editVehicle", xe.lay(p.id("edit")));
        view(req, res, "vehicles", "Quản lý phương tiện", "vehicles");
    }

    private void customers(HttpServletRequest req, HttpServletResponse res, ThamSo p)
            throws SQLException, ServletException, IOException {
        String phone = p.text("phone", 16);
        String license = p.text("license", 25);
        var ds = khach.timKiem(p.text("q", 100)).stream()
                .filter(k -> k.soDienThoai().contains(phone) && k.soGiayPhepLaiXe().contains(license)).toList();
        req.setAttribute("page", HoSoService.trang(ds, p.so("p", 1), 10));
        if (p.so("edit", 0) > 0) req.setAttribute("editCustomer", khach.lay(p.id("edit")));
        view(req, res, "customers", "Quản lý khách hàng", "customers");
    }

    private void rent(HttpServletRequest req, HttpServletResponse res, ThamSo p, LocalDate homNay)
            throws SQLException, ServletException, IOException {
        int buoc = p.so("step", 1);
        if (buoc < 1 || buoc > 4) throw new IllegalArgumentException("Bước thuê xe không hợp lệ.");
        req.setAttribute("step", buoc);
        if (buoc == 1) {
            req.setAttribute("customers", khach.timKiem(p.text("q", 100)));
        } else {
            req.setAttribute("customer", khach.lay(p.id("customer")));
            LocalDate nhan = p.ngay("start", homNay);
            LocalDate tra = p.ngay("end", nhan.plusDays(1));
            req.setAttribute("start", nhan);
            req.setAttribute("end", tra);
            if (buoc >= 3) {
                req.setAttribute("days", TinhTienThue.kiemTraLich(nhan, tra));
                List<Xe> ds = xe.conTrong(nhan, tra);
                req.setAttribute("choices", ds);
                if (buoc == 4) {
                    int ma = p.id("vehicle");
                    req.setAttribute("vehicle", ds.stream().filter(x -> x.ma() == ma).findFirst()
                            .orElseThrow(() -> new IllegalArgumentException("Xe này hiện không còn trống trong khoảng đã chọn.")));
                }
            }
        }
        view(req, res, "rent", "Thuê xe", "rent");
    }

    private void returns(HttpServletRequest req, HttpServletResponse res, ThamSo p, TaiKhoan account)
            throws SQLException, ServletException, IOException {
        var lich = hopDong.tim(account, new HopDongDAO.Loc(p.text("q", 100), HopDong.TrangThai.DANG_THUE, null, null, null, null));
        req.setAttribute("page", HoSoService.trang(lich, p.so("p", 1), 10));
        if (p.so("id", 0) != 0) {
            HopDong h = hopDong.lay(account, p.id("id"));
            if (h.trangThai() == HopDong.TrangThai.DANG_THUE) {
                req.setAttribute("contract", h);
                req.setAttribute("lateRate", cauHinh.lay(account).tyLeQuaHan());
            } else {
                req.setAttribute("settled", h);
            }
        }
        view(req, res, "returns", "Trả xe", "returns");
    }

    private void contracts(HttpServletRequest req, HttpServletResponse res, ThamSo p, TaiKhoan account)
            throws SQLException, ServletException, IOException {
        LocalDate tu = p.ngayTuyChon("from");
        LocalDate den = p.ngayTuyChon("to");
        if (tu != null && den != null && den.isBefore(tu)) throw new IllegalArgumentException("Khoảng thời gian không hợp lệ.");
        var loc = new HopDongDAO.Loc(p.text("q", 100), p.luaChon("status", HopDong.TrangThai.class, null), tu, den, null, null);
        req.setAttribute("page", HoSoService.trang(hopDong.tim(account, loc), p.so("p", 1), 10));
        req.setAttribute("statuses", HopDong.TrangThai.values());
        view(req, res, "contracts", "Hợp đồng", "contracts");
    }

    private void calendar(HttpServletRequest req, HttpServletResponse res, ThamSo p, TaiKhoan account, LocalDate homNay)
            throws SQLException, ServletException, IOException {
        LocalDate monday = p.ngay("week", homNay).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        var loc = new HopDongDAO.Loc("", null, monday, monday.plusDays(6), null, null);
        var ds = hopDong.tim(account, loc).stream().filter(h -> h.trangThai() != HopDong.TrangThai.DA_HUY).toList();
        Map<LocalDate, List<HopDong>> lich = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            LocalDate ngay = monday.plusDays(i);
            lich.put(ngay, ds.stream().filter(h -> !ngay.isBefore(h.nhan()) && ngay.isBefore(h.duKien())).toList());
        }
        req.setAttribute("week", lich);
        req.setAttribute("weekStart", monday);
        req.setAttribute("weekEnd", monday.plusDays(6));
        view(req, res, "calendar", "Lịch thuê xe", "contracts");
    }

    private void revenue(HttpServletRequest req, HttpServletResponse res, ThamSo p, TaiKhoan account, LocalDate homNay, boolean csv)
            throws SQLException, ServletException, IOException {
        var tu = p.ngay("from", homNay.withDayOfYear(1));
        var den = p.ngay("to", homNay);
        String nhom = p.text("group", 10);
        if (!List.of("day", "month", "year").contains(nhom)) nhom = "month";
        var data = thongKe.lay(account, tu, den, nhom);
        if (csv) {
            res.setContentType("text/csv; charset=UTF-8");
            res.setHeader("Content-Disposition", "attachment; filename=\"doanh-thu-" + tu + "-" + den + ".csv\"");
            XuatCSV.doanhThu(res.getWriter(), data.baoCao());
            return;
        }
        req.setAttribute("report", data);
        req.setAttribute("page", HoSoService.trang(data.baoCao().chiTiet(), p.so("p", 1), 12));
        req.setAttribute("from", tu);
        req.setAttribute("to", den);
        req.setAttribute("group", nhom);
        view(req, res, "revenue", "Thống kê doanh thu", "revenue");
    }

    private void accounts(HttpServletRequest req, HttpServletResponse res, ThamSo p, TaiKhoan account)
            throws SQLException, ServletException, IOException {
        var ds = taiKhoan.danhSach(account, p.text("q", 100));
        req.setAttribute("page", HoSoService.trang(ds, p.so("p", 1), 12));
        TaiKhoan sua = null;
        if (p.so("edit", 0) > 0) {
            int ma = p.id("edit");
            sua = taiKhoan.danhSach(account, "").stream().filter(a -> a.ma() == ma).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
        }
        req.setAttribute("editAccount", sua);
        req.setAttribute("selectedRole", sua == null ? TaiKhoan.VaiTro.NHAN_VIEN : sua.vaiTro());
        req.setAttribute("roles", TaiKhoan.VaiTro.values());
        view(req, res, "accounts", "Quản lý tài khoản", "accounts");
    }

    private void pdf(HttpServletRequest req, HttpServletResponse res, ThamSo p, TaiKhoan account) throws SQLException, IOException {
        HopDong h = hopDong.lay(account, p.id("id"));
        boolean phieu = p.check("receipt");
        if (phieu && h.thanhToan() == null) throw new IllegalArgumentException("Hợp đồng chưa thanh toán.");
        var buffer = new ByteArrayOutputStream();
        InChungTu.xuat(buffer, h, cauHinh.lay(account), phieu);
        res.setContentType("application/pdf");
        res.setHeader("Content-Disposition", (p.check("download") ? "attachment" : "inline")
                + "; filename=\"" + (phieu ? "phieu-thanh-toan-" : "hop-dong-") + h.ma() + ".pdf\"");
        res.setContentLength(buffer.size());
        buffer.writeTo(res.getOutputStream());
    }

    private void anh(HttpServletRequest req, HttpServletResponse res, Xe x) throws IOException {
        var file = AnhTaiSan.tim(x.anh());
        if (file == null || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            res.sendRedirect(req.getContextPath() + AnhTaiSan.anhMau(x));
            return;
        }
        res.setContentType("image/jpeg");
        res.setContentLengthLong(Files.size(file));
        Files.copy(file, res.getOutputStream());
    }

    private void view(HttpServletRequest req, HttpServletResponse res, String view, String title, String page)
            throws ServletException, IOException {
        req.setAttribute("title", title);
        req.setAttribute("active", page);
        if (req.getSession().getAttribute("notice") instanceof ThongBao thongBao) {
            req.setAttribute("notice", thongBao);
            req.getSession().removeAttribute("notice");
        }
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, res);
    }

    private static TaiKhoan account(HttpServletRequest req) { return (TaiKhoan) req.getAttribute("account"); }
    private static String path(HttpServletRequest req) { return req.getPathInfo() == null ? "/" : req.getPathInfo(); }

    private void chuyen(HttpServletRequest req, HttpServletResponse res, String path, String text, boolean loi)
            throws IOException {
        req.getSession().setAttribute("notice", new ThongBao(text, loi));
        res.sendRedirect(req.getContextPath() + "/app" + path);
    }

    private void loiDuLieu(HttpServletResponse res, SQLException ex) throws IOException {
        getServletContext().log("Lỗi SQL Server trong DriveHub", ex);
        res.sendError(503);
    }
}
