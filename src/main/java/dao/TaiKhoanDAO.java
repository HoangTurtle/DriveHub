package dao;

import java.security.GeneralSecurityException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import model.TaiKhoan;
import util.DBConnection;
import util.KiemTra;
import util.MatKhau;

public class TaiKhoanDAO {
    private static final String COT = "MaTaiKhoan,TenDangNhap,HoTen,VaiTro,DaKhoa";

    public TaiKhoan dangNhap(String ten, char[] matKhau) throws SQLException {
        String sql = "SELECT " + COT + ",MatKhauBam,Salt,SoVongLap FROM dbo.TaiKhoan WHERE TenDangNhap=?";
        try (Connection cn = DBConnection.moKetNoi(); PreparedStatement s = cn.prepareStatement(sql)) {
            s.setNString(1, ten);
            try (ResultSet r = s.executeQuery()) {
                if (r.next() && !r.getBoolean("DaKhoa") && khop(matKhau, r)) return doc(r);
                return null;
            }
        }
    }

    public boolean xacThuc(String ten, char[] matKhau) throws SQLException { return dangNhap(ten, matKhau) != null; }

    public TaiKhoan timPhien(int ma) throws SQLException {
        try (Connection cn = DBConnection.moKetNoi();
             PreparedStatement s = cn.prepareStatement("SELECT " + COT + " FROM dbo.TaiKhoan WHERE MaTaiKhoan=? AND DaKhoa=0")) {
            s.setInt(1, ma);
            try (ResultSet r = s.executeQuery()) { return r.next() ? doc(r) : null; }
        }
    }

    public static void kiemQuyen(Connection cn, TaiKhoan phien, boolean canAdmin) throws SQLException {
        try (PreparedStatement s = cn.prepareStatement("SELECT VaiTro, DaKhoa FROM dbo.TaiKhoan WHERE MaTaiKhoan=?")) {
            s.setInt(1, phien.ma());
            try (ResultSet r = s.executeQuery()) {
                if (!r.next() || r.getBoolean("DaKhoa")) {
                    throw new IllegalArgumentException("Tài khoản đã bị khóa. Vui lòng đăng xuất.");
                }
                if (canAdmin && !"ADMIN".equals(r.getNString("VaiTro"))) {
                    throw new IllegalArgumentException("Chức năng này cần quyền quản trị viên.");
                }
            }
        }
    }

    public List<TaiKhoan> danhSach(TaiKhoan phien, String tuKhoa) throws SQLException {
        String sql = "SELECT " + COT + " FROM dbo.TaiKhoan WHERE TenDangNhap LIKE ? ESCAPE '!' "
                + "OR HoTen LIKE ? ESCAPE '!' ORDER BY TenDangNhap";
        List<TaiKhoan> data = new ArrayList<>();
        try (Connection cn = DBConnection.moKetNoi()) {
            kiemQuyen(cn, phien, true);
            try (PreparedStatement s = cn.prepareStatement(sql)) {
                String mau = TimKiemSQL.chua(tuKhoa);
                s.setNString(1, mau);
                s.setNString(2, mau);
                try (ResultSet r = s.executeQuery()) {
                    while (r.next()) data.add(doc(r));
                }
            }
        }
        return data;
    }

    public void luu(TaiKhoan phien, TaiKhoan muc, char[] matKhau) throws SQLException {
        String ten = KiemTra.chuoi(muc.tenDangNhap(), "tên đăng nhập", 50);
        if (!ten.matches("[A-Za-z0-9._-]{3,50}")) {
            throw new IllegalArgumentException("Tên đăng nhập có 3–50 ký tự, gồm chữ không dấu, số, dấu chấm, gạch ngang hoặc gạch dưới.");
        }
        String hoTen = KiemTra.chuoi(muc.hoTen(), "họ tên", 100);
        DBConnection.trongGiaoDich(cn -> {
            int soAdmin = demAdminHoatDong(cn);
            kiemQuyen(cn, phien, true);
            if (muc.ma() == 0) {
                try (PreparedStatement s = cn.prepareStatement("""
                        INSERT dbo.TaiKhoan (TenDangNhap,HoTen,VaiTro,DaKhoa,MatKhauBam,Salt,SoVongLap)
                        VALUES (?,?,?,?,?,?,?)
                        """)) {
                    s.setNString(1, ten);
                    s.setNString(2, hoTen);
                    s.setNString(3, muc.vaiTro().name());
                    s.setBoolean(4, muc.daKhoa());
                    ganMatKhau(s, 5, matKhau);
                    s.executeUpdate();
                }
            } else {
                TaiKhoan cu = lay(cn, muc.ma());
                if (!cu.daKhoa() && cu.laAdmin() && soAdmin <= 1 && (muc.daKhoa() || !muc.laAdmin())) {
                    throw new IllegalArgumentException("Cần giữ ít nhất một quản trị viên đang hoạt động.");
                }
                try (PreparedStatement s = cn.prepareStatement(
                        "UPDATE dbo.TaiKhoan SET TenDangNhap=?,HoTen=?,VaiTro=?,DaKhoa=? WHERE MaTaiKhoan=?")) {
                    s.setNString(1, ten);
                    s.setNString(2, hoTen);
                    s.setNString(3, muc.vaiTro().name());
                    s.setBoolean(4, muc.daKhoa());
                    s.setInt(5, muc.ma());
                    s.executeUpdate();
                }
                if (matKhau.length != 0) capNhatMatKhau(cn, muc.ma(), matKhau);
            }
            return null;
        });
    }

    public void doiMatKhau(TaiKhoan phien, char[] cu, char[] moi) throws SQLException {
        DBConnection.trongGiaoDich(cn -> {
            kiemQuyen(cn, phien, false);
            try (PreparedStatement s = cn.prepareStatement("""
                    SELECT MatKhauBam,Salt,SoVongLap FROM dbo.TaiKhoan WITH (UPDLOCK) WHERE MaTaiKhoan=?
                    """)) {
                s.setInt(1, phien.ma());
                try (ResultSet r = s.executeQuery()) {
                    if (!r.next() || !khop(cu, r)) throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
                }
            }
            capNhatMatKhau(cn, phien.ma(), moi);
            return null;
        });
    }

    private static TaiKhoan lay(Connection cn, int ma) throws SQLException {
        try (PreparedStatement s = cn.prepareStatement("SELECT " + COT + " FROM dbo.TaiKhoan WHERE MaTaiKhoan=?")) {
            s.setInt(1, ma);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next()) throw new IllegalArgumentException("Tài khoản đã thay đổi. Hãy tải lại danh sách.");
                return doc(r);
            }
        }
    }

    private static int demAdminHoatDong(Connection cn) throws SQLException {
        try (PreparedStatement s = cn.prepareStatement(
                "SELECT COUNT(*) FROM dbo.TaiKhoan WITH (UPDLOCK,HOLDLOCK) WHERE VaiTro='ADMIN' AND DaKhoa=0");
                ResultSet r = s.executeQuery()) {
            r.next();
            return r.getInt(1);
        }
    }

    private static void capNhatMatKhau(Connection cn, int ma, char[] matKhau) throws SQLException {
        try (PreparedStatement s = cn.prepareStatement(
                "UPDATE dbo.TaiKhoan SET MatKhauBam=?,Salt=?,SoVongLap=? WHERE MaTaiKhoan=?")) {
            ganMatKhau(s, 1, matKhau);
            s.setInt(4, ma);
            s.executeUpdate();
        }
    }

    private static void ganMatKhau(PreparedStatement s, int viTri, char[] matKhau) throws SQLException {
        if (matKhau.length < 8 || matKhau.length > 128) {
            throw new IllegalArgumentException("Mật khẩu cần có từ 8 đến 128 ký tự.");
        }
        byte[] salt = MatKhau.taoSalt();
        try {
            s.setBytes(viTri, MatKhau.bam(matKhau, salt, MatKhau.VONG_LAP));
            s.setBytes(viTri + 1, salt);
            s.setInt(viTri + 2, MatKhau.VONG_LAP);
        } catch (GeneralSecurityException e) {
            throw new SQLException("Không thể tạo mật khẩu băm.", e);
        }
    }

    private static boolean khop(char[] matKhau, ResultSet r) throws SQLException {
        try {
            return MatKhau.khop(matKhau, r.getBytes("Salt"), r.getInt("SoVongLap"), r.getBytes("MatKhauBam"));
        } catch (GeneralSecurityException e) {
            throw new SQLException("Không thể xác thực mật khẩu.", e);
        }
    }

    private static TaiKhoan doc(ResultSet r) throws SQLException {
        String ten = r.getNString("TenDangNhap");
        String hoTen = r.getNString("HoTen");
        return new TaiKhoan(r.getInt("MaTaiKhoan"), ten, hoTen == null ? ten : hoTen,
                TaiKhoan.VaiTro.valueOf(r.getNString("VaiTro")), r.getBoolean("DaKhoa"));
    }
}
