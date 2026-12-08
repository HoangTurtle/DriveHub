package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import dao.BaoCaoDAO;
import dao.TongQuanDAO.Diem;
import model.BaoCao;
import model.TaiKhoan;

public final class ThongKeService {
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private final BaoCaoDAO dao = new BaoCaoDAO();

    public record ThongKe(BaoCao baoCao, BigDecimal trungBinh, List<Diem> chuoi,
                          List<Diem> loai, List<Diem> xe) {}

    public ThongKe lay(TaiKhoan phien, LocalDate tu, LocalDate den, String nhom) throws java.sql.SQLException {
        BaoCao baoCao = dao.doanhThu(phien, tu, den);
        Map<LocalDate, BigDecimal> ky = new TreeMap<>();
        Map<String, BigDecimal> loai = new LinkedHashMap<>();
        loai.put("Ô tô", BigDecimal.ZERO);
        loai.put("Xe máy", BigDecimal.ZERO);
        Map<String, Long> xe = new HashMap<>();
        for (var dong : baoCao.chiTiet()) {
            var ngay = switch (nhom) {
                case "year" -> dong.ngay().withDayOfYear(1);
                case "month" -> dong.ngay().withDayOfMonth(1);
                default -> dong.ngay();
            };
            ky.merge(ngay, dong.tong(), BigDecimal::add);
            loai.merge(dong.loai().toString(), dong.tong(), BigDecimal::add);
            xe.merge(dong.xe() + " · " + dong.bienSo(), 1L, Long::sum);
        }
        BigDecimal trungBinh = baoCao.chiTiet().isEmpty() ? BigDecimal.ZERO : baoCao.tong()
                .divide(BigDecimal.valueOf(baoCao.chiTiet().size()), 2, RoundingMode.HALF_UP);
        return new ThongKe(baoCao, trungBinh, ky.entrySet().stream()
                .map(e -> new Diem(switch (nhom) {
                    case "year" -> Integer.toString(e.getKey().getYear());
                    case "month" -> e.getKey().getMonthValue() + "/" + e.getKey().getYear();
                    default -> NGAY.format(e.getKey());
                }, e.getValue())).toList(),
                loai.entrySet().stream().map(e -> new Diem(e.getKey(), e.getValue())).toList(),
                xe.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey())).limit(6).map(e -> new Diem(e.getKey(), e.getValue())).toList());
    }
}

