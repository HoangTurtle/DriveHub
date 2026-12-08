package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BaoCao(List<Dong> chiTiet) {
    public record Dong(int maHopDong, LocalDate ngay, String khach, String xe, String bienSo, Xe.Loai loai,
            BigDecimal tienThue, BigDecimal phiQuaHan, BigDecimal phuPhi, BigDecimal tong) {
        public String maHienThi() { return "HĐ-%04d".formatted(maHopDong); }
    }

    public BigDecimal tong() {
        return chiTiet.stream().map(Dong::tong).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
