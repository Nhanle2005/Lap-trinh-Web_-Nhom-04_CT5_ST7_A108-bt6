package Controller.admin;

import Dao.CategoryDao;
import Dao.CategoryDaoImpl;
import Dao.VideoDao;
import Dao.VideoDaoImpl;
import Entity.Category;
import Entity.Video;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@WebServlet("/admin/videos")
@MultipartConfig(
        fileSizeThreshold = 64 * 1024,
        maxFileSize = 200L * 1024 * 1024,     // 200MB
        maxRequestSize = 220L * 1024 * 1024
)
public class VideoAdminController extends HttpServlet {
    private final VideoDao videoRepo = new VideoDaoImpl();
    private final CategoryDao catRepo = new CategoryDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // categories để đổ dropdown
        req.setAttribute("categories", catRepo.search(null, 1, 1000)); // lấy nhiều cho dropdown

        String action = req.getParameter("action");

        if ("edit".equals(action)) {
            int id = parseInt(req.getParameter("id"), -1);
            if (id > 0) req.setAttribute("item", videoRepo.findById(id));
            showList(req, resp);
            return;
        }

        if ("delete".equals(action)) {
            int id = parseInt(req.getParameter("id"), -1);
            if (id > 0) {
                // xoá file vật lý
                Video old = videoRepo.findById(id);
                if (old != null) {
                    if (old.getVideoPath() != null && !old.getVideoPath().isBlank()) {
                        String vdir = getServletContext().getRealPath("/uploads/videos");
                        Files.createDirectories(Paths.get(vdir));
                        Files.deleteIfExists(Paths.get(vdir, old.getVideoPath()));
                    }
                    if (old.getThumbnail() != null && !old.getThumbnail().isBlank()) {
                        String tdir = getServletContext().getRealPath("/uploads/video-thumbs");
                        Files.createDirectories(Paths.get(tdir));
                        Files.deleteIfExists(Paths.get(tdir, old.getThumbnail()));
                    }
                }
                videoRepo.delete(id);
            }
            resp.sendRedirect(req.getContextPath()+"/admin/videos?success=Xoá+thành+công");
            return;
        }

        showList(req, resp);
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String q = req.getParameter("q");
        Integer catId = parseIntObj(req.getParameter("categoryId"));
        int page = parseInt(req.getParameter("page"), 1);
        int size = parseInt(req.getParameter("size"), 10);

        List<Video> data = videoRepo.search(q, catId, page, size);
        long total = videoRepo.count(q, catId);

        req.setAttribute("data", data);
        req.setAttribute("q", q);
        req.setAttribute("categoryId", catId);
        req.setAttribute("page", page);
        req.setAttribute("size", size);
        req.setAttribute("total", total);

        req.getRequestDispatcher("/views/admin/video.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        if (action == null || action.isBlank()) action = "create";

        String title = req.getParameter("title");
        String description = req.getParameter("description");
        Integer categoryId = parseIntObj(req.getParameter("categoryId"));

        // xử lý file
        String videoFile = null;
        String thumbFile = null;

        Part videoPart = req.getPart("video");
        if (videoPart != null && videoPart.getSize() > 0) {
            String ct = (videoPart.getContentType() == null ? "" : videoPart.getContentType().toLowerCase(Locale.ROOT));
            if (!ct.startsWith("video/")) {
                resp.sendRedirect(req.getContextPath()+"/admin/videos?error=File+video+không+hợp+lệ");
                return;
            }
            String sub = Paths.get(videoPart.getSubmittedFileName()).getFileName().toString();
            String ext = "";
            int dot = sub.lastIndexOf('.');
            if (dot >= 0) ext = sub.substring(dot).toLowerCase(Locale.ROOT);
            videoFile = UUID.randomUUID()+ext;

            String dir = getServletContext().getRealPath("/uploads/videos");
            Files.createDirectories(Paths.get(dir));
            videoPart.write(Paths.get(dir, videoFile).toString());
        }

        Part thumbPart = req.getPart("thumbnail");
        if (thumbPart != null && thumbPart.getSize() > 0) {
            String ct = (thumbPart.getContentType() == null ? "" : thumbPart.getContentType().toLowerCase(Locale.ROOT));
            if (!ct.startsWith("image/")) {
                resp.sendRedirect(req.getContextPath()+"/admin/videos?error=File+ảnh+không+hợp+lệ");
                return;
            }
            String sub = Paths.get(thumbPart.getSubmittedFileName()).getFileName().toString();
            String ext = "";
            int dot = sub.lastIndexOf('.');
            if (dot >= 0) ext = sub.substring(dot).toLowerCase(Locale.ROOT);
            thumbFile = UUID.randomUUID()+ext;

            String dir = getServletContext().getRealPath("/uploads/video-thumbs");
            Files.createDirectories(Paths.get(dir));
            thumbPart.write(Paths.get(dir, thumbFile).toString());
        }

        if ("create".equals(action)) {
            Video v = new Video();
            v.setTitle(title);
            v.setDescription(description);
            v.setCategoryId(categoryId);
            v.setVideoPath(videoFile);
            v.setThumbnail(thumbFile);
            videoRepo.create(v);
            resp.sendRedirect(req.getContextPath()+"/admin/videos?success=Tạo+mới+thành+công");
            return;
        }

        if ("update".equals(action)) {
            int id = parseInt(req.getParameter("id"), -1);
            if (id <= 0) {
                resp.sendRedirect(req.getContextPath()+"/admin/videos?error=Thiếu+id");
                return;
            }

            Video old = videoRepo.findById(id);

            Video v = new Video();
            v.setId(id);
            v.setTitle(title);
            v.setDescription(description);
            v.setCategoryId(categoryId);

            if (videoFile != null) {
                if (old != null && old.getVideoPath() != null && !old.getVideoPath().isBlank()) {
                    String vdir = getServletContext().getRealPath("/uploads/videos");
                    Files.createDirectories(Paths.get(vdir));
                    Files.deleteIfExists(Paths.get(vdir, old.getVideoPath()));
                }
                v.setVideoPath(videoFile);
            } else {
                v.setVideoPath(null); // giữ nguyên cũ (DAO hiểu null = không update)
            }

            if (thumbFile != null) {
                if (old != null && old.getThumbnail() != null && !old.getThumbnail().isBlank()) {
                    String tdir = getServletContext().getRealPath("/uploads/video-thumbs");
                    Files.createDirectories(Paths.get(tdir));
                    Files.deleteIfExists(Paths.get(tdir, old.getThumbnail()));
                }
                v.setThumbnail(thumbFile);
            } else {
                v.setThumbnail(null);
            }

            videoRepo.update(v);
            resp.sendRedirect(req.getContextPath()+"/admin/videos?success=Cập+nhật+thành+công");
            return;
        }

        resp.sendRedirect(req.getContextPath()+"/admin/videos?error=Action+không+hợp+lệ");
    }

    private int parseInt(String s, int d) { try { return Integer.parseInt(s); } catch (Exception e) { return d; } }
    private Integer parseIntObj(String s) { try { return (s==null||s.isBlank())? null : Integer.valueOf(s); } catch (Exception e) { return null; } }
}
