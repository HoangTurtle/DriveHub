package util;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import com.microsoft.sqlserver.jdbc.SQLServerDriver;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {
    private DBConnection() {
    }

    @FunctionalInterface
    public interface GiaoDich<T> {
        T chay(Connection ketNoi) throws SQLException;
    }

    public static <T> T trongGiaoDich(GiaoDich<T> tacVu) throws SQLException {
        try (Connection ketNoi = moKetNoi()) {
            ketNoi.setAutoCommit(false);
            try {
                T ketQua = tacVu.chay(ketNoi);
                ketNoi.commit();
                return ketQua;
            } catch (SQLException | RuntimeException loi) {
                try {
                    ketNoi.rollback();
                } catch (SQLException loiRollback) {
                    loi.addSuppressed(loiRollback);
                }
                throw loi;
            }
        }
    }

    public static Connection moKetNoi() throws SQLException {
        String tepCauHinh = System.getProperty("drivehub.db");
        Properties cauHinh = new Properties();
        try (Reader reader = tepCauHinh == null
                ? new java.io.InputStreamReader(DBConnection.class.getResourceAsStream("/db.properties"), StandardCharsets.UTF_8)
                : Files.newBufferedReader(Path.of(tepCauHinh), StandardCharsets.UTF_8)) {
            cauHinh.load(reader);
        } catch (IOException | IllegalArgumentException ex) {
            throw new SQLException("Không đọc được tệp db.properties. Hãy chạy từ thư mục project.", ex);
        }

        Properties ketNoi = new Properties();
        ketNoi.setProperty("serverName", batBuoc(cauHinh, "db.server"));
        ketNoi.setProperty("portNumber", batBuoc(cauHinh, "db.port"));
        ketNoi.setProperty("databaseName", batBuoc(cauHinh, "db.database"));
        ketNoi.setProperty("encrypt", "true");
        ketNoi.setProperty("trustServerCertificate", cauHinh.getProperty("db.trustServerCertificate", "false").strip());
        ketNoi.setProperty("loginTimeout", "5");
        ketNoi.setProperty("queryTimeout", "15");
        ketNoi.setProperty("transparentNetworkIPResolution", "false");

        switch (cauHinh.getProperty("db.authentication", "windows").strip().toLowerCase(java.util.Locale.ROOT)) {
            case "windows" -> {
                ketNoi.setProperty("integratedSecurity", "true");
                ketNoi.setProperty("authenticationScheme", "NativeAuthentication");
            }
            case "sql" -> {
                ketNoi.setProperty("user", batBuoc(cauHinh, "db.username"));
                String matKhau = cauHinh.getProperty("db.password");
                if (matKhau == null || matKhau.isEmpty()) {
                    throw new SQLException("Thiếu db.password trong cấu hình SQL Server Authentication.");
                }
                ketNoi.setProperty("password", matKhau);
            }
            default -> throw new SQLException("db.authentication phải là windows hoặc sql.");
        }
        return new SQLServerDriver().connect("jdbc:sqlserver://", ketNoi);
    }

    private static String batBuoc(Properties cauHinh, String khoa) throws SQLException {
        String giaTri = cauHinh.getProperty(khoa, "").strip();
        if (giaTri.isEmpty()) {
            throw new SQLException("Thiếu giá trị " + khoa + " trong db.properties.");
        }
        return giaTri;
    }
}
