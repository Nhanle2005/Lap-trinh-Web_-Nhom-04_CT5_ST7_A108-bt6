
package Controller.admin;

import Dao.CategoryDao;
import Dao.CategoryDaoImpl;
import Entity.Category;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;
import java.util.List;

@WebServlet("/admin/categories")
@MultipartConfig(
        fileSizeThreshold = 64 * 1024,
        maxFileSize = 5L * 1024 * 1024,
        maxRequestSize = 10L * 1024 * 1024
)
public class CategoryAdminController extends HttpServlet {
    private final CategoryDao repo = new CategoryDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if ("edit".equals(action)) {
            String sid = req.getParameter("id");
            if (sid != null && !sid.isBlank()) {
                int id = parseInt(sid, -1);
                if (id > 0) req.setAttribute("item", repo.findById(id));
            }
            showList(req, resp);
            return;
        }

        if ("delete".equals(action)) {
            int id = parseInt(req.getParameter("id"), -1);
            if (id <= 0) {
                resp.sendRedirect(req.getContextPath()+"/admin/categories?error=Thiếu+id");
                return;
            }
            // xóa ảnh cũ (nếu có)
            Category old = repo.findById(id);
            if (old != null && old.getImage() != null && !old.getImage().isBlank()) {
                String uploadDir = getServletContext().getRealPath("/uploads/categories");
                Files.createDirectories(Paths.get(uploadDir));
                Files.deleteIfExists(Paths.get(uploadDir, old.getImage()));
            }

            repo.delete(id);
            resp.sendRedirect(req.getContextPath()+"/admin/categories?success=Xoá+thành+công");
            return;
        }

        showList(req, resp);
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String q = req.getParameter("q");
        int page = parseInt(req.getParameter("page"), 1);
        int size = parseInt(req.getParameter("size"), 10);

        List<Category> data = repo.search(q, page, size);
        long total = repo.count(q);

        req.setAttribute("data", data);
        req.setAttribute("q", q);
        req.setAttribute("page", page);
        req.setAttribute("size", size);
        req.setAttribute("total", total);

        req.getRequestDispatcher("/views/admin/category.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        if (action == null || action.isBlank()) action = "create";

        String name = req.getParameter("name");
        String description = req.getParameter("description");

        // xử lý ảnh
        Part imgPart = req.getPart("image");
        String imageFile = null;
        if (imgPart != null && imgPart.getSize() > 0) {
            String ct = (imgPart.getContentType() == null ? "" : imgPart.getContentType().toLowerCase(Locale.ROOT));
            if (!ct.startsWith("image/")) {
                resp.sendRedirect(req.getContextPath()+"/admin/categories?error=File+ảnh+không+hợp+lệ");
                return;
            }
            String submitted = Paths.get(imgPart.getSubmittedFileName()).getFileName().toString();
            String ext = "";
            int dot = submitted.lastIndexOf('.');
            if (dot >= 0) ext = submitted.substring(dot).toLowerCase(Locale.ROOT);
            imageFile = UUID.randomUUID() + ext;

            String uploadDir = getServletContext().getRealPath("/uploads/categories");
            Files.createDirectories(Paths.get(uploadDir));
            imgPart.write(Paths.get(uploadDir, imageFile).toString());
        }

        if ("create".equals(action)) {
            Category c = new Category();
            c.setName(name);
            c.setDescription(description);
            c.setImage(imageFile);
            repo.create(c);
            resp.sendRedirect(req.getContextPath()+"/admin/categories?success=Tạo+mới+thành+công");
            return;
        }

        if ("update".equals(action)) {
            int id = parseInt(req.getParameter("id"), -1);
            if (id <= 0) {
                resp.sendRedirect(req.getContextPath()+"/admin/categories?error=Thiếu+id");
                return;
            }

            Category old = repo.findById(id);

            Category c = new Category();
            c.setId(id);
            c.setName(name);
            c.setDescription(description);

            if (imageFile != null) {
                // xóa ảnh cũ
                if (old != null && old.getImage() != null && !old.getImage().isBlank()) {
                    String uploadDir = getServletContext().getRealPath("/uploads/categories");
                    Files.createDirectories(Paths.get(uploadDir));
                    Files.deleteIfExists(Paths.get(uploadDir, old.getImage()));
                }
                c.setImage(imageFile);
            } else {
                // giữ nguyên ảnh cũ
                c.setImage(old != null ? old.getImage() : null);
            }

            repo.update(c);
            resp.sendRedirect(req.getContextPath()+"/admin/categories?success=Cập+nhật+thành+công");
            return;
        }

        resp.sendRedirect(req.getContextPath()+"/admin/categories?error=Action+không+hợp+lệ");
    }

    private int parseInt(String s, int d) {
        try { return Integer.parseInt(s); } catch (Exception e) { return d; }
    }
}
