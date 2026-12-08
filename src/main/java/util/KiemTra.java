package util;

public final class KiemTra {
    private KiemTra() {
    }

    public static String chuoi(String giaTri, String tenTruong, int doDaiToiDa) {
        String sach = giaTri.strip();
        if (sach.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập " + tenTruong + ".");
        }
        if (sach.length() > doDaiToiDa) {
            throw new IllegalArgumentException("Vui lòng nhập " + tenTruong + " tối đa " + doDaiToiDa + " ký tự.");
        }
        return sach;
    }
}
