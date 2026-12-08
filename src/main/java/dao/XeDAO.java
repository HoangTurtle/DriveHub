package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.ThongKeXe;
import model.Xe;
import util.DBConnection;

public class XeDAO {
    static final String COT = "MaXe,TenXe,BienSo,LoaiXe,HangXe,GiaThueNgay,TrangThai,NamSanXuat,MauSac,SoCho,GhiChu,Anh";

    public List<Xe> timKiem(String tuKhoa) throws SQLException {
        String sql = """
                SELECT %s
                FROM dbo.Xe
                WHERE CONVERT(NVARCHAR(12), MaXe) LIKE ? ESCAPE '!'
                   OR TenXe LIKE ? ESCAPE '!' OR BienSo LIKE ? ESCAPE '!'
                   OR BienSoChuan LIKE ? ESCAPE '!' OR LoaiXe COLLATE DATABASE_DEFAULT LIKE ? ESCAPE '!'
                   OR HangXe LIKE ? ESCAPE '!' OR TrangThai COLLATE DATABASE_DEFAULT LIKE ? ESCAPE '!'
                ORDER BY MaXe
                """.formatted(COT);
        List<Xe> danhSach = new ArrayList<>();
        try (Connection ketNoi = DBConnection.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            String mau = TimKiemSQL.chua(tuKhoa);
            for (int i = 1; i <= 7; i++) {
                lenh.setNString(i, mau);
            }
            try (ResultSet duLieu = lenh.executeQuery()) {
                while (duLieu.next()) {
                    danhSach.add(doc(duLieu));
                }
            }
        }
        return danhSach;
    }

    public Xe lay(int ma) throws SQLException {
        try (Connection cn = DBConnection.moKetNoi();
             PreparedStatement s = cn.prepareStatement("SELECT " + COT + " FROM dbo.Xe WHERE MaXe=?")) {
            s.setInt(1, ma);
            try (ResultSet r = s.executeQuery()) {
                if (r.next()) return doc(r);
                throw new IllegalArgumentException("Không tìm thấy phương tiện.");
            }
        }
    }

    public int them(Xe xe) throws SQLException {
        if (xe.trangThai() == Xe.TrangThai.DANG_THUE) {
            throw new IllegalArgumentException("Trạng thái Đang thuê được cập nhật khi bàn giao xe.");
        }
        String sql = """
                INSERT dbo.Xe (TenXe,BienSo,LoaiXe,HangXe,GiaThueNgay,TrangThai,NamSanXuat,MauSac,SoCho,GhiChu,Anh)
                VALUES (?,?,?,?,?,?,?,?,?,?,?)
                """;
        try (Connection cn = DBConnection.moKetNoi()) {
            return ghi(cn, xe, sql, false);
        }
    }

    public int sua(Xe xe) throws SQLException {
        return DBConnection.trongGiaoDich(cn -> {
            Xe cu = khoaXe(cn, xe.ma());
            if (cu.trangThai() != xe.trangThai() &&
                    (xe.trangThai() == Xe.TrangThai.DANG_THUE || dangCoHopDongThue(cn, xe.ma()))) {
                throw new IllegalArgumentException("Dùng chức năng bàn giao hoặc trả xe để đổi trạng thái thuê.");
            }
            if (cu.trangThai() != xe.trangThai() && xe.trangThai() == Xe.TrangThai.NGUNG) {
                try (PreparedStatement s = cn.prepareStatement(
                        "SELECT 1 FROM dbo.HopDong WHERE MaXe=? AND TrangThai=0")) {
                    s.setInt(1, xe.ma());
                    try (ResultSet r = s.executeQuery()) {
                        if (r.next()) throw new IllegalArgumentException("Hãy xử lý các hợp đồng đã đặt trước khi ngừng hoạt động xe.");
                    }
                }
            }
            String sql = """
                    UPDATE dbo.Xe SET TenXe=?,BienSo=?,LoaiXe=?,HangXe=?,GiaThueNgay=?,TrangThai=?,
                        NamSanXuat=?,MauSac=?,SoCho=?,GhiChu=?,Anh=COALESCE(?,Anh) WHERE MaXe=?
                    """;
            return ghi(cn, xe, sql, true);
        });
    }

    private int ghi(Connection ketNoi, Xe xe, String sql, boolean capNhat) throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setNString(1, xe.ten());
            lenh.setNString(2, xe.bienSo());
            lenh.setNString(3, xe.loai().toString());
            lenh.setNString(4, xe.hang());
            lenh.setBigDecimal(5, xe.giaThueNgay());
            lenh.setNString(6, xe.trangThai().toString());
            lenh.setObject(7, xe.nam(), Types.SMALLINT);
            lenh.setNString(8, xe.mau());
            lenh.setObject(9, xe.soCho(), Types.TINYINT);
            lenh.setNString(10, xe.ghiChu());
            lenh.setNString(11, xe.anh());
            if (capNhat) {
                lenh.setInt(12, xe.ma());
            }
            return lenh.executeUpdate();
        }
    }

    public int xoa(Xe xe) throws SQLException {
        try (Connection cn = DBConnection.moKetNoi();
                PreparedStatement lenh = cn.prepareStatement("DELETE FROM dbo.Xe WHERE MaXe=?")) {
            lenh.setInt(1, xe.ma());
            try {
                return lenh.executeUpdate();
            } catch (SQLException e) {
                if (e.getErrorCode() == 547) {
                    throw new IllegalArgumentException("Xe có lịch sử hợp đồng. Có thể chuyển xe sang Ngừng hoạt động.");
                }
                throw e;
            }
        }
    }

    public List<Xe> conTrong(LocalDate nhan, LocalDate tra) throws SQLException {
        String sql = """
                SELECT %s FROM dbo.Xe x
                WHERE x.TrangThai IN (N'Sẵn sàng', N'Đang thuê')
                  AND (x.TrangThai = N'Sẵn sàng' OR EXISTS (
                      SELECT 1 FROM dbo.HopDong h WHERE h.MaXe=x.MaXe AND h.TrangThai=1))
                  AND NOT EXISTS (SELECT 1 FROM dbo.HopDong h WHERE h.MaXe=x.MaXe AND h.TrangThai IN (0,1)
                      AND ? < h.NgayTraDuKien AND ? > h.NgayNhan)
                ORDER BY x.LoaiXe,x.TenXe
                """.formatted(COT);
        try (Connection cn = DBConnection.moKetNoi(); PreparedStatement s = cn.prepareStatement(sql)) {
            s.setObject(1, nhan);
            s.setObject(2, tra);
            List<Xe> xe = new ArrayList<>();
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) xe.add(doc(r));
            }
            return xe;
        }
    }

    static Xe khoaXe(Connection cn, int maXe) throws SQLException {
        String sql = "SELECT " + COT + " FROM dbo.Xe WITH (UPDLOCK,HOLDLOCK) WHERE MaXe=?";
        try (PreparedStatement s = cn.prepareStatement(sql)) {
            s.setInt(1, maXe);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next()) throw new IllegalArgumentException("Xe đã thay đổi hoặc không còn tồn tại.");
                return doc(r);
            }
        }
    }

    static boolean dangCoHopDongThue(Connection cn, int maXe) throws SQLException {
        try (PreparedStatement s = cn.prepareStatement("SELECT 1 FROM dbo.HopDong WHERE MaXe=? AND TrangThai=1")) {
            s.setInt(1, maXe);
            try (ResultSet r = s.executeQuery()) { return r.next(); }
        }
    }

    static void chuyenTrangThai(Connection cn, int maXe, Xe.TrangThai trangThai) throws SQLException {
        try (PreparedStatement s = cn.prepareStatement("UPDATE dbo.Xe SET TrangThai=? WHERE MaXe=?")) {
            s.setNString(1, trangThai.toString());
            s.setInt(2, maXe);
            s.executeUpdate();
        }
    }

    private static Xe doc(ResultSet r) throws SQLException {
        return new Xe(r.getInt("MaXe"), r.getNString("TenXe"), r.getNString("BienSo"),
                Xe.Loai.tuNhan(r.getNString("LoaiXe")), r.getNString("HangXe"), r.getBigDecimal("GiaThueNgay"),
                Xe.TrangThai.tuNhan(r.getNString("TrangThai")), r.getObject("NamSanXuat", Integer.class),
                java.util.Objects.toString(r.getNString("MauSac"), ""), r.getObject("SoCho", Integer.class),
                java.util.Objects.toString(r.getNString("GhiChu"), ""), java.util.Objects.toString(r.getNString("Anh"), ""));
    }

    public ThongKeXe thongKe() throws SQLException {
        String sql = """
                SELECT COUNT(*) AS Tong,
                       COUNT(CASE WHEN TrangThai = ? THEN 1 END) AS SanSang,
                       COUNT(CASE WHEN TrangThai = ? THEN 1 END) AS DangThue,
                       COUNT(CASE WHEN TrangThai = ? THEN 1 END) AS BaoDuong
                FROM dbo.Xe
                """;
        try (Connection ketNoi = DBConnection.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setNString(1, Xe.TrangThai.SAN_SANG.toString());
            lenh.setNString(2, Xe.TrangThai.DANG_THUE.toString());
            lenh.setNString(3, Xe.TrangThai.BAO_DUONG.toString());
            try (ResultSet duLieu = lenh.executeQuery()) {
                duLieu.next();
                return new ThongKeXe(duLieu.getInt("Tong"), duLieu.getInt("SanSang"),
                        duLieu.getInt("DangThue"), duLieu.getInt("BaoDuong"));
            }
        }
    }
}
