package Controller;

import Dao.UserDao;
import Dao.UserDaoImpl;
import Entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@WebServlet("/profile")
@MultipartConfig( // tuỳ chọn: giới hạn size
        fileSizeThreshold = 1024 * 64,        // 64KB
        maxFileSize       = 1024L * 1024 * 5, // 5MB/file
        maxRequestSize    = 1024L * 1024 * 10 // 10MB/request
)
public class ProfileController extends HttpServlet {
    private final UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        Integer uid = (Integer) req.getSession().getAttribute("AUTH_USER_ID");
        if (uid == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        req.setAttribute("user", userDao.findById(uid));
        req.getRequestDispatcher("/views/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        Integer uid = (Integer) req.getSession().getAttribute("AUTH_USER_ID");
        if (uid == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String fullName = req.getParameter("fullName");
        String phone    = req.getParameter("phone");

        // ===== Xử lý upload ảnh (nếu có) =====
        Part part = req.getPart("image");
        String newImageFileName = null;

        if (part != null && part.getSize() > 0) {
            // Kiểm tra content-type cơ bản
            String contentType = part.getContentType() == null ? "" : part.getContentType().toLowerCase(Locale.ROOT);
            if (!(contentType.startsWith("image/"))) {
                req.setAttribute("error", "File ảnh không hợp lệ");
                doGet(req, resp);
                return;
            }

            // Tạo tên file duy nhất
            String submitted = Paths.get(part.getSubmittedFileName()).getFileName().toString();
            String ext = "";
            int dot = submitted.lastIndexOf('.');
            if (dot >= 0) ext = submitted.substring(dot).toLowerCase(Locale.ROOT);
            newImageFileName = "u" + uid + "_" + UUID.randomUUID() + ext;

            // Thư mục lưu
            String uploadDir = getServletContext().getRealPath("/uploads");
            Files.createDirectories(Paths.get(uploadDir));

            // Ghi file
            Path dest = Paths.get(uploadDir, newImageFileName);
            try {
                part.write(dest.toString());
            } catch (IOException e) {
                req.setAttribute("error", "Không lưu được file ảnh");
                doGet(req, resp);
                return;
            }

            // Xoá ảnh cũ (nếu có)
            User old = userDao.findById(uid);
            if (old != null && old.getImage() != null && !old.getImage().isBlank()) {
                try {
                    Files.deleteIfExists(Paths.get(uploadDir, old.getImage()));
                } catch (Exception ignore) {}
            }
        }

        // ===== Cập nhật DB =====
        // Hãy sửa UserDao.updateProfile để nhận image (có thể null nếu không đổi)
        userDao.updateProfile(uid, fullName, phone, newImageFileName);

        // Cập nhật lại session AUTH_USER
        User fresh = userDao.findById(uid);
        req.getSession().setAttribute("AUTH_USER", fresh);

        resp.sendRedirect(req.getContextPath() + "/profile?success=1");
    }
}
