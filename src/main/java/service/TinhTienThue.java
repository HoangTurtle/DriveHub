package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import model.HopDong;
import util.DinhDang;

public final class TinhTienThue {
    public static final BigDecimal TIEN_TOI_DA = new BigDecimal("9999999999999.99");

    private TinhTienThue() {}

    public static long kiemTraLich(LocalDate nhan, LocalDate tra) {
        if (nhan.isBefore(DinhDang.homNay())) {
            throw new IllegalArgumentException("Ngày nhận phải từ hôm nay trở đi.");
        }
        long ngay = ChronoUnit.DAYS.between(nhan, tra);
        if (ngay < 1) throw new IllegalArgumentException("Ngày trả dự kiến phải sau ngày nhận.");
        return ngay;
    }

    public static HopDong.ChiPhi tinh(HopDong h, LocalDate tra, BigDecimal phuPhi, BigDecimal tyLe) {
        if (h.trangThai() != HopDong.TrangThai.DANG_THUE || h.daNhan() == null) {
            throw new IllegalArgumentException("Hợp đồng này không còn ở trạng thái đang thuê.");
        }
        if (tra.isBefore(h.daNhan()) || tra.isAfter(DinhDang.homNay())) {
            throw new IllegalArgumentException("Ngày trả phải từ ngày bàn giao đến hôm nay.");
        }
        if (phuPhi.signum() < 0 || phuPhi.scale() > 2 || phuPhi.precision() - phuPhi.scale() > 13) {
            throw new IllegalArgumentException("Phụ phí phải không âm và có tối đa 13 chữ số phần nguyên.");
        }
        int soNgay = (int) Math.max(1, ChronoUnit.DAYS.between(h.daNhan(), tra));
        int quaHan = (int) Math.max(0, ChronoUnit.DAYS.between(h.duKien(), tra));
        BigDecimal tienThue = h.donGia().multiply(BigDecimal.valueOf(soNgay));
        BigDecimal phiTre = h.donGia().multiply(BigDecimal.valueOf(quaHan)).multiply(tyLe)
                .movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
        BigDecimal tong = tienThue.add(phiTre).add(phuPhi);
        if (tong.compareTo(TIEN_TOI_DA) > 0) {
            throw new IllegalArgumentException("Tổng chi phí vượt mức cho phép.");
        }
        return new HopDong.ChiPhi(soNgay, quaHan, tienThue, tyLe, phiTre, phuPhi, tong, h.coc());
    }
}
