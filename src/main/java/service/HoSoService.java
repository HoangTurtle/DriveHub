package service;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

import dao.KhachHangDAO;
import dao.TaiKhoanDAO;
import dao.XeDAO;
import model.KhachHang;
import model.TaiKhoan;
import model.Xe;
import util.AnhTaiSan;
import util.DBConnection;
import util.KiemTra;

public final class HoSoService {
    public record Trang<T>(List<T> danhSach, int so, int soTrang, int tong) {}
    public record LocXe(String tim, String loai, String hang, String trangThai, BigDecimal tuGia,
                        BigDecimal denGia, String sapXep) {}

    private final XeDAO xeDAO = new XeDAO();
    private final KhachHangDAO khachDAO = new KhachHangDAO();

    public Trang<Xe> danhSach(LocXe loc, int trang) throws SQLException {
        if (loc.tuGia() != null && loc.denGia() != null && loc.tuGia().compareTo(loc.denGia()) > 0) {
            throw new IllegalArgumentException("Giá tối đa phải lớn hơn hoặc bằng giá tối thiểu.");
        }
        Comparator<Xe> sapXep = switch (loc.sapXep()) {
            case "low" -> Comparator.comparing(Xe::giaThueNgay);
            case "high" -> Comparator.comparing(Xe::giaThueNgay).reversed();
            case "name" -> Comparator.comparing(Xe::ten, java.text.Collator.getInstance(java.util.Locale.forLanguageTag("vi-VN")));
            default -> Comparator.comparingInt(Xe::ma).reversed();
        };
        List<Xe> ds = xeDAO.timKiem(loc.tim()).stream()
                .filter(x -> loc.loai().isEmpty() || x.loai().name().equals(loc.loai()))
                .filter(x -> loc.hang().isEmpty() || x.hang().equalsIgnoreCase(loc.hang()))
                .filter(x -> loc.trangThai().isEmpty() || x.trangThai().name().equals(loc.trangThai()))
                .filter(x -> loc.tuGia() == null || x.giaThueNgay().compareTo(loc.tuGia()) >= 0)
                .filter(x -> loc.denGia() == null || x.giaThueNgay().compareTo(loc.denGia()) <= 0)
                .sorted(sapXep).toList();
        return trang(ds, trang, 9);
    }

    public static <T> Trang<T> trang(List<T> danhSach, int so, int kichThuoc) {
        int soTrang = Math.max(1, (danhSach.size() + kichThuoc - 1) / kichThuoc);
        int hienTai = Math.min(soTrang, Math.max(1, so));
        int tu = (hienTai - 1) * kichThuoc;
        return new Trang<>(danhSach.subList(tu, Math.min(tu + kichThuoc, danhSach.size())), hienTai, soTrang, danhSach.size());
    }

    public void luuXe(TaiKhoan phien, Xe xe, InputStream anh) throws SQLException, IOException {
        kiemQuyen(phien);
        String ten = KiemTra.chuoi(xe.ten(), "tên xe", 100);
        String hang = KiemTra.chuoi(xe.hang(), "hãng xe", 50);
        String bienSo = xe.bienSo().replaceAll("\\s+", "").toUpperCase(java.util.Locale.ROOT);
        if (!bienSo.matches("(?=.*[0-9])[A-Z0-9.-]{3,20}")) throw new IllegalArgumentException("Biển số cần có chữ số và chỉ dùng chữ không dấu, số, dấu chấm hoặc gạch ngang.");
        if (xe.giaThueNgay().signum() <= 0) throw new IllegalArgumentException("Giá thuê phải lớn hơn 0.");
        if (xe.nam() != null && (xe.nam() < 1886 || xe.nam() > 2100)) throw new IllegalArgumentException("Năm sản xuất phải từ 1886 đến 2100.");
        if (xe.soCho() != null && (xe.soCho() < 1 || xe.soCho() > 65)) throw new IllegalArgumentException("Số chỗ phải từ 1 đến 65.");
        String tep = anh == null ? null : AnhTaiSan.nhap(anh);
        Xe deLuu = new Xe(xe.ma(), ten, bienSo, xe.loai(), hang, xe.giaThueNgay(), xe.trangThai(), xe.nam(),
                xe.mau(), xe.soCho(), xe.ghiChu(), tep);
        try {
            if ((xe.ma() == 0 ? xeDAO.them(deLuu) : xeDAO.sua(deLuu)) == 0) {
                throw new IllegalArgumentException("Phương tiện đã thay đổi. Vui lòng tải lại.");
            }
        } catch (SQLException | RuntimeException ex) {
            AnhTaiSan.donAnhLoi(tep, ex);
            if (ex instanceof SQLException sql && trung(sql)) throw new IllegalArgumentException("Biển số này đã tồn tại.");
            throw ex;
        }
    }

    public void xoaXe(TaiKhoan phien, int ma) throws SQLException {
        kiemQuyen(phien);
        if (xeDAO.xoa(xeDAO.lay(ma)) == 0) throw new IllegalArgumentException("Không tìm thấy phương tiện.");
    }

    public int luuKhach(TaiKhoan phien, KhachHang k) throws SQLException {
        kiemQuyen(phien);
        var khach = new KhachHang(k.ma(), KiemTra.chuoi(k.hoTen(), "họ tên", 100), k.cccd(),
                k.soDienThoai(), KiemTra.chuoi(k.diaChi(), "địa chỉ", 250),
                KiemTra.chuoi(k.soGiayPhepLaiXe(), "giấy phép lái xe", 25));
        if (!khach.cccd().matches("[0-9]{12}")) throw new IllegalArgumentException("CCCD phải gồm đúng 12 chữ số.");
        if (!khach.soDienThoai().matches("\\+?[0-9]{9,15}")) throw new IllegalArgumentException("Số điện thoại phải có 9–15 chữ số, có thể bắt đầu bằng +.");
        try {
            if (khach.ma() == 0) return khachDAO.them(khach);
            if (khachDAO.sua(khach) == 0) throw new IllegalArgumentException("Không tìm thấy khách hàng.");
            return khach.ma();
        } catch (SQLException ex) {
            if (trung(ex)) throw new IllegalArgumentException("Số CCCD này đã có trong hồ sơ khách hàng.");
            throw ex;
        }
    }

    public void xoaKhach(TaiKhoan phien, int ma) throws SQLException {
        kiemQuyen(phien);
        if (khachDAO.xoa(khachDAO.lay(ma)) == 0) throw new IllegalArgumentException("Không tìm thấy khách hàng.");
    }

    public static boolean trung(SQLException ex) { return ex.getErrorCode() == 2601 || ex.getErrorCode() == 2627; }

    private void kiemQuyen(TaiKhoan phien) throws SQLException {
        try (var cn = DBConnection.moKetNoi()) { TaiKhoanDAO.kiemQuyen(cn, phien, false); }
    }
}

