package controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.servlet.http.HttpServletRequest;
import util.DinhDang;

final class ThamSo {
    private final HttpServletRequest req;
    ThamSo(HttpServletRequest req) { this.req = req; }

    String text(String key, int max) {
        String value = lay(key).strip();
        if (value.length() > max) throw new IllegalArgumentException("Một trường vượt độ dài cho phép (" + max + " ký tự).");
        return value;
    }

    char[] matKhau(String key) {
        String value = lay(key);
        if (value.length() > 128) throw new IllegalArgumentException("Mật khẩu tối đa 128 ký tự.");
        return value.toCharArray();
    }

    boolean check(String key) { return "1".equals(lay(key)); }

    int id(String key) {
        int ma = so(key, 0);
        if (ma <= 0) throw new IllegalArgumentException("Vui lòng chọn một bản ghi hợp lệ.");
        return ma;
    }

    int so(String key, int fallback) {
        Integer giaTri = soTuyChon(key);
        return giaTri == null ? fallback : giaTri;
    }

    Integer soTuyChon(String key) {
        String value = lay(key);
        if (value.isBlank()) return null;
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Vui lòng nhập số nguyên hợp lệ.");
        }
    }

    LocalDate ngay(String key, LocalDate fallback) {
        String value = lay(key);
        if (value.isBlank() && fallback != null) return fallback;
        try {
            LocalDate date = LocalDate.parse(value);
            if (date.getYear() < 1900 || date.getYear() > 9998) throw new DateTimeParseException("SQL date", value, 0);
            return date;
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Vui lòng chọn ngày hợp lệ.");
        }
    }

    LocalDate ngayTuyChon(String key) { return lay(key).isBlank() ? null : ngay(key, null); }

    BigDecimal tien(String key, String nhan, BigDecimal macDinh) {
        return lay(key).isBlank() && macDinh != null ? macDinh : DinhDang.docTien(lay(key), nhan, 13);
    }

    BigDecimal tienTuyChon(String key, String nhan) { return lay(key).isBlank() ? null : tien(key, nhan, null); }

    <T extends Enum<T>> T luaChon(String key, Class<T> loai, T fallback) {
        String value = lay(key);
        if (value.isEmpty()) return fallback;
        try {
            return Enum.valueOf(loai, value);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Lựa chọn không hợp lệ.");
        }
    }

    private String lay(String key) {
        String value = req.getParameter(key);
        return value == null ? "" : value;
    }
}
