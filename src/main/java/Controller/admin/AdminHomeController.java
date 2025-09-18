package Controller.admin;

import Dao.jpa.UserJpa;
import Dao.CategoryDao;
import Dao.CategoryDaoImpl;
import Dao.VideoDao;
import Dao.VideoDaoImpl;
import Entity.User;
import Entity.Category;
import Entity.Video;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/home")
public class AdminHomeController extends HttpServlet {
    private final UserJpa userRepo = new UserJpa();
    private final CategoryDao catRepo = new CategoryDaoImpl();
    private final VideoDao videoRepo = new VideoDaoImpl(); // <-- thêm

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        try {
            // --- USERS ---
            int page = parseIntOrDefault(req.getParameter("page"), 1);
            int size = parseIntOrDefault(req.getParameter("size"), 10);
            String q = req.getParameter("q");

            List<User> users = userRepo.search(q, page, size);
            int totalPages = userRepo.totalPages(q, size);

            req.setAttribute("users", users);
            req.setAttribute("page", page);
            req.setAttribute("size", size);
            req.setAttribute("q", q);
            req.setAttribute("totalPages", totalPages);

            // --- CATEGORIES ---
            int cpage = parseIntOrDefault(req.getParameter("cpage"), 1);
            int csize = parseIntOrDefault(req.getParameter("csize"), 10);
            String cq = req.getParameter("cq");

            List<Category> categories = catRepo.search(cq, cpage, csize);
            long ctotal = catRepo.count(cq);
            int catTotalPages = (int) Math.max(1, (ctotal + csize - 1) / csize);

            req.setAttribute("categories", categories);
            req.setAttribute("cpage", cpage);
            req.setAttribute("csize", csize);
            req.setAttribute("cq", cq);
            req.setAttribute("catTotalPages", catTotalPages);

            // --- VIDEOS (tham số riêng) ---
            String vq = req.getParameter("vq");                         // keyword video
            Integer vcat = parseIntNullable(req.getParameter("vcat"));  // filter category id
            int vpage = parseIntOrDefault(req.getParameter("vpage"), 1);
            int vsize = parseIntOrDefault(req.getParameter("vsize"), 10);

            List<Video> videos = videoRepo.search(vq, vcat, vpage, vsize);
            long vtotal = videoRepo.count(vq, vcat);
            int vTotalPages = (int) Math.max(1, (vtotal + vsize - 1) / vsize);

            req.setAttribute("videos", videos);
            req.setAttribute("vq", vq);
            req.setAttribute("vcat", vcat);
            req.setAttribute("vpage", vpage);
            req.setAttribute("vsize", vsize);
            req.setAttribute("vTotalPages", vTotalPages);

            // categories để đổ dropdown filter video
            req.setAttribute("cats4Filter", catRepo.search(null, 1, 1000));

            req.getRequestDispatcher("/views/admin/home.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Không tải được dữ liệu admin: " + e.getMessage());
            req.getRequestDispatcher("/views/admin/error.jsp").forward(req, resp);
        }
    }

    private int parseIntOrDefault(String param, int def) {
        try { return (param != null) ? Integer.parseInt(param) : def; }
        catch (NumberFormatException e) { return def; }
    }
    private Integer parseIntNullable(String s) {
        try { return (s == null || s.isBlank()) ? null : Integer.valueOf(s); }
        catch (Exception e) { return null; }
    }
}
