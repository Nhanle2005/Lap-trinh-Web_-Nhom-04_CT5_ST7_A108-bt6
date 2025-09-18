package Controller.admin;

import Dao.jpa.UserJpa;
import Entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@WebServlet("/admin/users")
public class UserAdminController extends HttpServlet {
    private final UserJpa repo = new UserJpa();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String action = param(req, "action");

        // ======= EDIT (show form) =======
        if ("edit".equalsIgnoreCase(action)) {
            Integer id = parseInt(param(req, "id"), null);
            User item = (id == null) ? new User() : repo.find(id);
            if (item == null) {
                resp.sendRedirect(req.getContextPath() + "/admin/users?error=User%20kh%C3%B4ng%20t%E1%BB%93n%20t%E1%BA%A1i");
                return;
            }

            // Tránh lỗi phân trang trong JSP
            req.setAttribute("data", Collections.emptyList());
            req.setAttribute("page", 1);
            req.setAttribute("size", 10);
            req.setAttribute("total", 0L);

            req.setAttribute("item", item);
            req.getRequestDispatcher("/views/admin/user.jsp").forward(req, resp);
            return;
        }

        // ======= LIST =======
        String q = param(req, "q");
        int page = parseInt(param(req, "page"), 1);
        int size = parseInt(param(req, "size"), 10);

        List<User> data = repo.search(q, page, size);
        long total = repo.count(q);

        req.setAttribute("data", data);
        req.setAttribute("q", q);
        req.setAttribute("page", page);
        req.setAttribute("size", size);
        req.setAttribute("total", total);

        req.getRequestDispatcher("/views/admin/user.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = param(req, "action");

        try {
            // ======= CREATE =======
            if ("create".equalsIgnoreCase(action)) {
                User u = new User();
                u.setUsername(param(req, "username").trim());
                u.setPassword(param(req, "password")); // TODO: hash nếu cần
                u.setEmail(param(req, "email").trim());
                u.setFullName(param(req, "fullName"));
                u.setPhone(param(req, "phone"));
                u.setRoleId(parseInt(param(req, "roleId"), 1));
                repo.create(u);
                resp.sendRedirect(req.getContextPath() + "/admin/users?success=T%E1%BA%A1o%20th%C3%A0nh%20c%C3%B4ng");
                return;
            }

            // ======= UPDATE =======
            if ("update".equalsIgnoreCase(action)) {
                Integer id = parseInt(param(req, "id"), null);
                User u = (id == null) ? null : repo.find(id);
                if (u == null) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=User%20kh%C3%B4ng%20t%E1%BB%93n%20t%E1%BA%A1i");
                    return;
                }
                u.setUsername(param(req, "username").trim());
                String pwd = param(req, "password");
                if (pwd != null && !pwd.isBlank()) u.setPassword(pwd);
                u.setEmail(param(req, "email").trim());
                u.setFullName(param(req, "fullName"));
                u.setPhone(param(req, "phone"));
                u.setRoleId(parseInt(param(req, "roleId"), 1));
                repo.update(u);
                resp.sendRedirect(req.getContextPath() + "/admin/users?success=C%E1%BA%ADp%20nh%E1%BA%ADt%20th%C3%A0nh%20c%C3%B4ng");
                return;
            }

            // ======= DELETE (POST) =======
            if ("delete".equalsIgnoreCase(action)) {
                Integer id = parseInt(param(req, "id"), null);
                if (id != null) repo.delete(id);
                resp.sendRedirect(req.getContextPath() + "/admin/users?success=Xo%C3%A1%20th%C3%A0nh%20c%C3%B4ng");
                return;
            }

            // Không khớp action -> quay về list
            resp.sendRedirect(req.getContextPath() + "/admin/users");

        } catch (Exception e) {
            // đẩy lỗi ra list để xem nhanh
            resp.sendRedirect(req.getContextPath() + "/admin/users?error=" + encode(e.getMessage()));
        }
    }

    // ===== Helpers =====
    private String param(HttpServletRequest req, String name) {
        return req.getParameter(name);
    }

    private Integer parseInt(String s, Integer def) {
        try { return (s == null) ? def : Integer.valueOf(s); }
        catch (Exception e) { return def; }
    }

    private int parseInt(String s, int def) {
        try { return (s == null) ? def : Integer.parseInt(s); }
        catch (Exception e) { return def; }
    }

    private String encode(String s) {
        try {
            return java.net.URLEncoder.encode(String.valueOf(s), java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception ignore) {
            return "Error";
        }
    }
}
