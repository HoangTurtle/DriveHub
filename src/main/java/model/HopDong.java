package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record HopDong(int ma, int maXe, int maKhach, String xe, String bienSo, Xe.Loai loai,
        String khach, String cccd, String dienThoai, String diaChi, String giayPhep,
        LocalDate nhan, LocalDate duKien, LocalDate daNhan, BigDecimal donGia, BigDecimal coc,
        String ghiChu, TrangThai trangThai, LocalDateTime ngayTao, LocalDateTime ngayHuy,
        BigDecimal daHoanCoc, ThanhToan thanhToan) {

    public enum TrangThai {
        DA_DAT(0, "Đã đặt"), DANG_THUE(1, "Đang thuê"), HOAN_THANH(2, "Hoàn thành"), DA_HUY(3, "Đã hủy");

        private final int ma;
        private final String nhan;

        TrangThai(int ma, String nhan) { this.ma = ma; this.nhan = nhan; }

        public int ma() { return ma; }

        @Override
        public String toString() { return nhan; }

        public static TrangThai tuMa(int ma) {
            for (TrangThai tt : values()) {
                if (tt.ma == ma) return tt;
            }
            throw new IllegalArgumentException("Trạng thái hợp đồng không hợp lệ.");
        }
    }

    public String maHienThi() { return "HĐ-%04d".formatted(ma); }

    public long soNgayDuKien() { return ChronoUnit.DAYS.between(nhan, duKien); }

    public BigDecimal tienDuKien() { return donGia.multiply(BigDecimal.valueOf(soNgayDuKien())); }

    public record ThanhToan(LocalDate ngayTra, LocalDateTime ngayThu, ChiPhi chiPhi) {}

    public record ChiPhi(int soNgay, int ngayQuaHan, BigDecimal tienThue, BigDecimal tyLe,
            BigDecimal phiQuaHan, BigDecimal phuPhi, BigDecimal tongTien, BigDecimal coc) {
        public BigDecimal chenhLech() { return tongTien.subtract(coc); }
    }
}
