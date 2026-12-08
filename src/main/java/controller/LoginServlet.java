package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import dao.TaiKhoanDAO;
import filter.AuthenticationFilter;

@WebServlet("/login")
public final class LoginServlet extends HttpServlet {
    private final TaiKhoanDAO dao = new TaiKhoanDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (req.getAttribute("account") != null) {
            res.sendRedirect(req.getContextPath() + "/app/dashboard");
        } else {
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String ten = req.getParameter("username");
        String raw = req.getParameter("password");
        if (ten != null && raw != null && ten.length() <= 50 && raw.length() <= 128 && !raw.isEmpty()) {
            char[] matKhau = raw.toCharArray();
            try {
                var account = dao.dangNhap(ten.strip(), matKhau);
                if (account != null) {
                    HttpSession session = req.getSession();
                    req.changeSessionId();
                    AuthenticationFilter.doiCsrf(session);
                    session.setAttribute("maTaiKhoan", account.ma());
                    res.sendRedirect(req.getContextPath() + "/app/dashboard");
                    return;
                }
            } catch (SQLException ex) {
                getServletContext().log("Lỗi xác thực DriveHub", ex);
                res.setStatus(503);
                req.setAttribute("loginError", "Tạm thời chưa kết nối được dữ liệu. Vui lòng thử lại.");
            } finally {
                Arrays.fill(matKhau, '\0');
            }
        }
        if (req.getAttribute("loginError") == null) {
            res.setStatus(401);
            req.setAttribute("loginError", "Tên đăng nhập hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.");
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);
    }
}
