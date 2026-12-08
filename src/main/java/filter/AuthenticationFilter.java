package filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Set;
import javax.servlet.*;
import javax.servlet.http.*;
import dao.TaiKhoanDAO;
import model.TaiKhoan;
import util.DinhDang;

public final class AuthenticationFilter implements Filter {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Set<String> ADMIN = Set.of("/accounts", "/revenue", "/revenue.csv", "/store");
    private final TaiKhoanDAO dao = new TaiKhoanDAO();

    public static void doiCsrf(HttpSession session) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        session.setAttribute("csrf", Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
    }

    @Override
    public void doFilter(ServletRequest in, ServletResponse out, FilterChain chain) throws IOException, ServletException {
        var req = (HttpServletRequest) in;
        var res = (HttpServletResponse) out;
        req.setCharacterEncoding("UTF-8");
        res.setCharacterEncoding("UTF-8");
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("Referrer-Policy", "same-origin");
        res.setHeader("X-Frame-Options", "SAMEORIGIN");
        res.setHeader("Content-Security-Policy", "default-src 'self'; style-src 'self' 'unsafe-inline'; "
                + "img-src 'self' data:; object-src 'none'; base-uri 'none'; frame-ancestors 'self'; form-action 'self'");
        res.setHeader("Cache-Control", "no-store");
        String method = req.getMethod();
        if (!method.equals("GET") && !method.equals("HEAD") && !method.equals("POST")) {
            res.setHeader("Allow", "GET, HEAD, POST");
            res.sendError(405);
            return;
        }
        String root = req.getContextPath();
        boolean login = req.getServletPath().equals("/login");
        HttpSession session = req.getSession(login);
        TaiKhoan account = null;
        if (session != null && session.getAttribute("maTaiKhoan") instanceof Integer ma) {
            try {
                account = dao.timPhien(ma);
            } catch (SQLException ex) {
                req.getServletContext().log("Không thể tra cứu phiên DriveHub", ex);
                res.sendError(503);
                return;
            }
            if (account == null) {
                session.invalidate();
                res.sendRedirect(root + "/login");
                return;
            }
        }
        if (!login && account == null) {
            res.sendRedirect(root + "/login");
            return;
        }
        if (!login && req.getPathInfo() != null && ADMIN.contains(req.getPathInfo()) && !account.laAdmin()) {
            res.sendError(403);
            return;
        }
        String token = (String) session.getAttribute("csrf");
        if (token == null) {
            doiCsrf(session);
            token = (String) session.getAttribute("csrf");
        }
        if (method.equals("POST")) {
            String gui;
            try {
                gui = req.getParameter("csrf");
            } catch (IllegalStateException | IllegalArgumentException ex) {
                res.sendError(400);
                return;
            }
            if (gui == null || !MessageDigest.isEqual(gui.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8))) {
                res.sendError(403);
                return;
            }
        }
        req.setAttribute("root", root);
        req.setAttribute("app", root + "/app");
        req.setAttribute("account", account);
        req.setAttribute("today", DinhDang.homNay());
        chain.doFilter(in, out);
    }
}
