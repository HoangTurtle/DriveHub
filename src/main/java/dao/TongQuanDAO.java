package dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import model.TaiKhoan;
import util.DBConnection;

public final class TongQuanDAO {
    public record Diem(String nhan, Number giaTri) {}
    public record HoatDong(List<Diem> doiXe, int tongXe, int hopDongDangHoatDong,
                          List<Diem> doanhThu, BigDecimal doanhThuThang) {}

    public HoatDong lay(TaiKhoan taiKhoan, LocalDate homNay) throws SQLException {
        var trangThai = new LinkedHashMap<String, Integer>();
        trangThai.put("Sẵn sàng", 0);
        trangThai.put("Đang thuê", 0);
        trangThai.put("Đang bảo dưỡng", 0);
        trangThai.put("Ngừng hoạt động", 0);
        var thang = new LinkedHashMap<YearMonth, BigDecimal>();
        YearMonth hienTai = YearMonth.from(homNay);
        try (var cn = DBConnection.moKetNoi()) {
            TaiKhoanDAO.kiemQuyen(cn, taiKhoan, taiKhoan.laAdmin());
            try (var s = cn.prepareStatement("SELECT TrangThai,COUNT(*) FROM dbo.Xe GROUP BY TrangThai");
                 var r = s.executeQuery()) {
                while (r.next()) trangThai.put(r.getNString(1), r.getInt(2));
            }
            int dangHoatDong;
            try (var s = cn.prepareStatement("SELECT COUNT(*) FROM dbo.HopDong WHERE TrangThai IN (0,1)");
                 var r = s.executeQuery()) {
                r.next();
                dangHoatDong = r.getInt(1);
            }
            if (taiKhoan.laAdmin()) {
                for (int i = 5; i >= 0; i--) thang.put(hienTai.minusMonths(i), BigDecimal.ZERO);
                try (var s = cn.prepareStatement("""
                        SELECT YEAR(t.NgayThanhToan),MONTH(t.NgayThanhToan),SUM(t.TongTien)
                        FROM dbo.ThanhToan t JOIN dbo.HopDong h ON h.MaHopDong=t.MaHopDong AND h.TrangThai=2
                        WHERE t.NgayThanhToan>=? AND t.NgayThanhToan<?
                        GROUP BY YEAR(t.NgayThanhToan),MONTH(t.NgayThanhToan)
                        """)) {
                    s.setObject(1, hienTai.minusMonths(5).atDay(1));
                    s.setObject(2, hienTai.plusMonths(1).atDay(1));
                    try (var r = s.executeQuery()) {
                        while (r.next()) thang.put(YearMonth.of(r.getInt(1), r.getInt(2)), r.getBigDecimal(3));
                    }
                }
            }
            List<Diem> doanhThu = new ArrayList<>();
            thang.forEach((ky, soTien) -> doanhThu.add(new Diem("T" + ky.getMonthValue() + "/" + ky.getYear(), soTien)));
            return new HoatDong(trangThai.entrySet().stream().map(e -> new Diem(e.getKey(), e.getValue())).toList(),
                    trangThai.values().stream().mapToInt(Integer::intValue).sum(), dangHoatDong, doanhThu, thang.get(hienTai));
        }
    }
}

