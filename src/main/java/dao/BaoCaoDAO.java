package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.BaoCao;
import model.TaiKhoan;
import model.Xe;
import util.DBConnection;

public final class BaoCaoDAO {
    public BaoCao doanhThu(TaiKhoan phien, LocalDate tu, LocalDate den) throws SQLException {
        if (den.isBefore(tu)) throw new IllegalArgumentException("Ngày kết thúc phải từ ngày bắt đầu trở đi.");
        String sql = """
                SELECT h.MaHopDong,CONVERT(DATE,t.NgayThanhToan) AS Ngay,k.HoTen,x.TenXe,x.HangXe,x.BienSo,
                       h.LoaiXe,t.TienThue,t.PhiQuaHan,t.PhuPhi,t.TongTien
                FROM dbo.ThanhToan t JOIN dbo.HopDong h ON h.MaHopDong=t.MaHopDong AND h.TrangThai=2
                JOIN dbo.Xe x ON x.MaXe=h.MaXe JOIN dbo.KhachHang k ON k.MaKhachHang=h.MaKhachHang
                WHERE t.NgayThanhToan>=? AND t.NgayThanhToan<DATEADD(DAY,1,CAST(? AS datetime2))
                ORDER BY t.NgayThanhToan DESC,h.MaHopDong DESC
                """;
        List<BaoCao.Dong> ds = new ArrayList<>();
        try (Connection cn = DBConnection.moKetNoi()) {
            TaiKhoanDAO.kiemQuyen(cn, phien, true);
            try (PreparedStatement s = cn.prepareStatement(sql)) {
                s.setObject(1, tu);
                s.setObject(2, den);
                try (ResultSet r = s.executeQuery()) {
                    while (r.next()) {
                        ds.add(new BaoCao.Dong(r.getInt("MaHopDong"), r.getDate("Ngay").toLocalDate(),
                                r.getNString("HoTen"),r.getNString("HangXe")+" "+r.getNString("TenXe"),
                                r.getNString("BienSo"), Xe.Loai.tuNhan(r.getNString("LoaiXe")),
                                r.getBigDecimal("TienThue"),r.getBigDecimal("PhiQuaHan"),r.getBigDecimal("PhuPhi"),r.getBigDecimal("TongTien")));
                    }
                }
            }
        }
        return new BaoCao(ds);
    }
}
