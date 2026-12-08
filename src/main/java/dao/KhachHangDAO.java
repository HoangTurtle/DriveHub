package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.KhachHang;
import util.DBConnection;

public class KhachHangDAO {
    public List<KhachHang> timKiem(String tuKhoa) throws SQLException {
        String sql = """
                SELECT MaKhachHang, HoTen, CCCD, SoDienThoai, DiaChi, SoGiayPhepLaiXe
                FROM dbo.KhachHang
                WHERE CONVERT(NVARCHAR(12), MaKhachHang) LIKE ? ESCAPE '!'
                   OR HoTen LIKE ? ESCAPE '!' OR CCCD LIKE ? ESCAPE '!'
                   OR SoDienThoai LIKE ? ESCAPE '!' OR DiaChi LIKE ? ESCAPE '!'
                   OR SoGiayPhepLaiXe LIKE ? ESCAPE '!'
                ORDER BY MaKhachHang
                """;
        List<KhachHang> danhSach = new ArrayList<>();
        try (Connection ketNoi = DBConnection.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            String mau = TimKiemSQL.chua(tuKhoa);
            for (int i = 1; i <= 6; i++) {
                lenh.setNString(i, mau);
            }
            try (ResultSet duLieu = lenh.executeQuery()) {
                while (duLieu.next()) {
                    danhSach.add(new KhachHang(duLieu.getInt("MaKhachHang"), duLieu.getNString("HoTen"),
                            duLieu.getNString("CCCD"), duLieu.getNString("SoDienThoai"), duLieu.getNString("DiaChi"),
                            duLieu.getNString("SoGiayPhepLaiXe")));
                }
            }
        }
        return danhSach;
    }

    public KhachHang lay(int ma) throws SQLException {
        try (Connection cn = DBConnection.moKetNoi();
             PreparedStatement s = cn.prepareStatement("SELECT * FROM dbo.KhachHang WHERE MaKhachHang=?")) {
            s.setInt(1, ma);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next()) throw new IllegalArgumentException("Không tìm thấy khách hàng.");
                return new KhachHang(ma, r.getNString("HoTen"), r.getNString("CCCD"), r.getNString("SoDienThoai"),
                        r.getNString("DiaChi"), r.getNString("SoGiayPhepLaiXe"));
            }
        }
    }

    public int them(KhachHang khach) throws SQLException {
        String sql = "INSERT dbo.KhachHang (HoTen, CCCD, SoDienThoai, DiaChi, SoGiayPhepLaiXe) OUTPUT inserted.MaKhachHang VALUES (?, ?, ?, ?, ?)";
        return ghi(khach, sql, false);
    }

    public int sua(KhachHang khach) throws SQLException {
        String sql = "UPDATE dbo.KhachHang SET HoTen=?, CCCD=?, SoDienThoai=?, DiaChi=?, SoGiayPhepLaiXe=? WHERE MaKhachHang=?";
        return ghi(khach, sql, true);
    }

    private int ghi(KhachHang khach, String sql, boolean capNhat) throws SQLException {
        try (Connection ketNoi = DBConnection.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setNString(1, khach.hoTen());
            lenh.setNString(2, khach.cccd());
            lenh.setNString(3, khach.soDienThoai());
            lenh.setNString(4, khach.diaChi());
            lenh.setNString(5, khach.soGiayPhepLaiXe());
            if (capNhat) {
                lenh.setInt(6, khach.ma());
            }
            if (capNhat) return lenh.executeUpdate();
            try (ResultSet r = lenh.executeQuery()) {
                r.next();
                return r.getInt(1);
            }
        }
    }

    public int xoa(KhachHang khach) throws SQLException {
        String sql = "DELETE FROM dbo.KhachHang WHERE MaKhachHang = ?";
        try (Connection ketNoi = DBConnection.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setInt(1, khach.ma());
            try {
                return lenh.executeUpdate();
            } catch (SQLException e) {
                if (e.getErrorCode() == 547) {
                    throw new IllegalArgumentException("Khách hàng đã phát sinh hợp đồng và cần được giữ lại.");
                }
                throw e;
            }
        }
    }
}
