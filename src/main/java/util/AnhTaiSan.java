package util;

import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import model.Xe;

public final class AnhTaiSan {
    private static final Path UPLOADS = Path.of(System.getProperty("drivehub.uploads",
            Path.of(System.getProperty("user.home"), ".drivehub", "uploads").toString())).toAbsolutePath().normalize();
    private static final Map<String, String> MAU = Map.of(
            "vios", "toyota-vios", "accent", "hyundai-accent", "cx-5", "mazda-cx-5", "xforce", "mitsubishi-xforce",
            "vf 5", "vinfast-vf-5", "vision", "honda-vision", "air blade", "honda-air-blade",
            "grande", "yamaha-grande", "liberty", "piaggio-liberty");
    private static final String WEB = "web/";

    private AnhTaiSan() {}

    public static String anhMau(Xe xe) {
        String ten = MAU.get(xe.ten().strip().toLowerCase(Locale.ROOT));
        if (ten != null) return "/assets/images/mau/" + ten + ".jpg";
        return xe.loai() == Xe.Loai.XE_MAY ? "/assets/images/mac-dinh-xe-may.webp" : "/assets/images/mac-dinh-o-to.webp";
    }

    public static Path tim(String ten) {
        if (ten == null) return null;
        if (ten.matches("web/[0-9a-f-]{36}\\.jpg")) {
            return UPLOADS.resolve(ten.substring(WEB.length()));
        }
        String thuMucDesktop = System.getProperty("drivehub.desktop.assets");
        if (thuMucDesktop != null && ten.matches("assets/xe/[0-9a-fA-F-]{36}\\.jpg")) {
            return Path.of(thuMucDesktop).toAbsolutePath().resolve("xe").resolve(ten.substring("assets/xe/".length()));
        }
        return null;
    }

    public static String nhap(InputStream in) throws IOException {
        BufferedImage anh;
        try (var stream = ImageIO.createImageInputStream(in)) {
            if (stream == null) throw new IllegalArgumentException("Không đọc được ảnh.");
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new IllegalArgumentException("Chọn ảnh JPEG hoặc PNG hợp lệ.");
            var reader = readers.next();
            try {
                reader.setInput(stream, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!format.equals("jpeg") && !format.equals("png")) {
                    throw new IllegalArgumentException("Chỉ hỗ trợ ảnh JPEG và PNG.");
                }
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 20_000_000) {
                    throw new IllegalArgumentException("Ảnh vượt quá 20 megapixel.");
                }
                anh = reader.read(0);
            } catch (IOException ex) {
                throw new IllegalArgumentException("Ảnh bị lỗi hoặc không đọc được.", ex);
            } finally {
                reader.dispose();
            }
        }
        double tiLe = Math.min(1d, 1440d / Math.max(anh.getWidth(), anh.getHeight()));
        var nho = new BufferedImage(Math.max(1, (int)(anh.getWidth() * tiLe)),
                Math.max(1, (int)(anh.getHeight() * tiLe)), BufferedImage.TYPE_INT_RGB);
        var g = nho.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, nho.getWidth(), nho.getHeight());
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(anh, 0, 0, nho.getWidth(), nho.getHeight(), null);
        } finally {
            g.dispose();
        }
        String ten = WEB + UUID.randomUUID() + ".jpg";
        Path path = tim(ten);
        Files.createDirectories(UPLOADS);
        try {
            if (!ImageIO.write(nho, "jpeg", path.toFile())) throw new IOException("Không thể ghi ảnh.");
            return ten;
        } catch (IOException ex) {
            try { Files.deleteIfExists(path); } catch (IOException loiDonTep) { ex.addSuppressed(loiDonTep); }
            throw ex;
        }
    }

    public static void donAnhLoi(String ten, Exception loi) {
        if (ten == null) return;
        try { Files.deleteIfExists(tim(ten)); } catch (IOException ex) { loi.addSuppressed(ex); }
    }
}

