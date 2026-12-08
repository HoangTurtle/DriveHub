package model;

import java.math.BigDecimal;

public record Xe(int ma, String ten, String bienSo, Loai loai, String hang,
        BigDecimal giaThueNgay, TrangThai trangThai, Integer nam, String mau, Integer soCho, String ghiChu, String anh) {

    public Xe(int ma, String ten, String bienSo, Loai loai, String hang, BigDecimal gia, TrangThai trangThai) {
        this(ma, ten, bienSo, loai, hang, gia, trangThai, null, "", null, "", "");
    }

    public enum Loai {
        O_TO("Ô tô"), XE_MAY("Xe máy");

        private final String nhan;

        Loai(String nhan) {
            this.nhan = nhan;
        }

        @Override
        public String toString() {
            return nhan;
        }

        public static Loai tuNhan(String nhan) {
            for (Loai loai : values()) {
                if (loai.nhan.equals(nhan.strip())) {
                    return loai;
                }
            }
            throw new IllegalArgumentException("Loại xe không hợp lệ.");
        }
    }

    public enum TrangThai {
        SAN_SANG("Sẵn sàng"), DANG_THUE("Đang thuê"), BAO_DUONG("Đang bảo dưỡng"), NGUNG("Ngừng hoạt động");

        private final String nhan;

        TrangThai(String nhan) {
            this.nhan = nhan;
        }

        @Override
        public String toString() {
            return nhan;
        }

        public static TrangThai tuNhan(String nhan) {
            for (TrangThai trangThai : values()) {
                if (trangThai.nhan.equals(nhan.strip())) {
                    return trangThai;
                }
            }
            throw new IllegalArgumentException("Trạng thái xe không hợp lệ.");
        }
    }
}
