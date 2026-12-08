package util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class DinhDang {
    private static final Locale VI = Locale.forLanguageTag("vi-VN");
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private DinhDang() {}

    public static LocalDate homNay() { return LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")); }
    public static String ngay(LocalDate d) { return d == null ? "—" : NGAY.format(d); }

    public static LocalDate docNgay(String text) {
        try {
            LocalDate ngay = LocalDate.parse(text.strip(), NGAY);
            if (ngay.getYear() < 1900 || ngay.getYear() > 9999) {
                throw new IllegalArgumentException("Năm phải nằm trong khoảng 1900–9999.");
            }
            return ngay;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ngày không hợp lệ. Dùng định dạng ngày/tháng/năm, ví dụ 08/12/2026.");
        }
    }

    public static String tien(BigDecimal n) { return NumberFormat.getNumberInstance(VI).format(n) + " ₫"; }

    public static String gon(BigDecimal n) {
        var dinhDang = NumberFormat.getNumberInstance(VI);
        dinhDang.setMaximumFractionDigits(1);
        if (n.abs().compareTo(BigDecimal.valueOf(1_000_000_000)) >= 0) return dinhDang.format(n.movePointLeft(9)) + " tỷ";
        if (n.abs().compareTo(BigDecimal.valueOf(1_000_000)) >= 0) return dinhDang.format(n.movePointLeft(6)) + " tr";
        if (n.abs().compareTo(BigDecimal.valueOf(1_000)) >= 0) return dinhDang.format(n.movePointLeft(3)) + " nghìn";
        return dinhDang.format(n);
    }

    public static String nhapTien(BigDecimal n) { return n.stripTrailingZeros().toPlainString().replace('.', ','); }

    public static BigDecimal docTien(String text, String nhan, int chuSo) {
        String giaTri = text.strip();
        if (!giaTri.matches("[0-9]{1," + chuSo + "}([.,][0-9]{1,2})?")) {
            throw new IllegalArgumentException(nhan + " cần là số không âm, tối đa " + chuSo
                    + " chữ số phần nguyên và 2 chữ số thập phân.");
        }
        return new BigDecimal(giaTri.replace(',', '.'));
    }
}
