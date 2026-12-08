package dao;

import java.sql.*;
import model.CauHinh;
import model.TaiKhoan;
import util.DBConnection;
import util.KiemTra;

public final class CauHinhDAO {
    public CauHinh lay(TaiKhoan phien) throws SQLException {
        try (Connection cn = DBConnection.moKetNoi()) {
            TaiKhoanDAO.kiemQuyen(cn, phien, false);
            return doc(cn);
        }
    }

    public static CauHinh doc(Connection cn) throws SQLException {
        try (PreparedStatement s = cn.prepareStatement(
                "SELECT TenCuaHang,DiaChi,SoDienThoai,TyLeQuaHan FROM dbo.CauHinh WHERE Ma=1");
                ResultSet r = s.executeQuery()) {
            if (!r.next()) throw new SQLException("Thiếu cấu hình cửa hàng.");
            return new CauHinh(r.getNString(1), r.getNString(2), r.getNString(3), r.getBigDecimal(4));
        }
    }

    public void luu(TaiKhoan phien, CauHinh cauHinh) throws SQLException {
        String ten = KiemTra.chuoi(cauHinh.cuaHang(), "tên cửa hàng", 120);
        if (cauHinh.diaChi().length() > 250) throw new IllegalArgumentException("Địa chỉ tối đa 250 ký tự.");
        if (!cauHinh.dienThoai().isEmpty() && !cauHinh.dienThoai().matches("\\+?[0-9]{9,15}")) {
            throw new IllegalArgumentException("Điện thoại phải có từ 9 đến 15 chữ số, có thể bắt đầu bằng +.");
        }
        if (cauHinh.tyLeQuaHan().signum() < 0 || cauHinh.tyLeQuaHan().compareTo(java.math.BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Tỷ lệ quá hạn phải trong khoảng 0–100%.");
        }
        try (Connection cn = DBConnection.moKetNoi()) {
            TaiKhoanDAO.kiemQuyen(cn, phien, true);
            try (PreparedStatement s = cn.prepareStatement(
                    "UPDATE dbo.CauHinh SET TenCuaHang=?,DiaChi=?,SoDienThoai=?,TyLeQuaHan=? WHERE Ma=1")) {
                s.setNString(1, ten);
                s.setNString(2, cauHinh.diaChi());
                s.setNString(3, cauHinh.dienThoai());
                s.setBigDecimal(4, cauHinh.tyLeQuaHan());
                s.executeUpdate();
            }
        }
    }
}
