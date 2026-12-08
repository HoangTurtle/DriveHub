package model;

public record TaiKhoan(int ma, String tenDangNhap, String hoTen, VaiTro vaiTro, boolean daKhoa) {
    public enum VaiTro {
        ADMIN("Quản trị viên"), NHAN_VIEN("Nhân viên");

        private final String nhan;

        VaiTro(String nhan) { this.nhan = nhan; }

        @Override
        public String toString() { return nhan; }
    }

    public boolean laAdmin() { return vaiTro == VaiTro.ADMIN; }
}
