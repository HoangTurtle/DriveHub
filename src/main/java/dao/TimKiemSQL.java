package dao;

final class TimKiemSQL {
    private TimKiemSQL() {
    }

    // Tìm chính các ký tự người dùng gõ, kể cả khi chúng là ký tự đặc biệt của LIKE.
    static String chua(String tuKhoa) {
        return "%" + tuKhoa.replace("!", "!!").replace("%", "!%").replace("_", "!_")
                .replace("[", "![") + "%";
    }
}
