// src/main/java/Dao/VideoDaoImpl.java
package Dao;

import DBController.DB;
import Entity.Video;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VideoDaoImpl implements VideoDao {

    private Video map(ResultSet rs) throws SQLException {
        Video v = new Video();
        v.setId(rs.getInt("id"));
        v.setTitle(rs.getString("title"));
        v.setDescription(rs.getString("description"));
        v.setVideoPath(rs.getString("video_path"));
        v.setThumbnail(rs.getString("thumbnail"));
        Object cat = rs.getObject("category_id");
        v.setCategoryId(cat == null ? null : rs.getInt("category_id"));
        Timestamp cAt = rs.getTimestamp("created_at");
        Timestamp uAt = rs.getTimestamp("updated_at");
        if (cAt != null) v.setCreatedAt(cAt.toLocalDateTime());
        if (uAt != null) v.setUpdatedAt(uAt.toLocalDateTime());
        return v;
    }

    @Override
    public List<Video> search(String q, Integer categoryId, int page, int size) {
        List<Video> list = new ArrayList<>();
        String kw = (q == null || q.isBlank()) ? null : "%" + q.trim().toLowerCase() + "%";
        String sql = """
            SELECT id,title,description,video_path,thumbnail,category_id,created_at,updated_at
            FROM videos
            WHERE (? IS NULL OR LOWER(title) LIKE ? OR LOWER(description) LIKE ?)
              AND (? IS NULL OR category_id = ?)
            ORDER BY id DESC
            LIMIT ? OFFSET ?
            """;
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            if (categoryId == null || categoryId <= 0) {
                ps.setNull(4, Types.INTEGER);
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(4, categoryId);
                ps.setInt(5, categoryId);
            }
            ps.setInt(6, size);
            ps.setInt(7, Math.max(0, (page - 1)) * size);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (Exception ignored) {}
        return list;
    }

    @Override
    public long count(String q, Integer categoryId) {
        String kw = (q == null || q.isBlank()) ? null : "%" + q.trim().toLowerCase() + "%";
        String sql = """
            SELECT COUNT(*) FROM videos
            WHERE (? IS NULL OR LOWER(title) LIKE ? OR LOWER(description) LIKE ?)
              AND (? IS NULL OR category_id = ?)
            """;
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            if (categoryId == null || categoryId <= 0) {
                ps.setNull(4, Types.INTEGER);
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(4, categoryId);
                ps.setInt(5, categoryId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (Exception ignored) {}
        return 0;
    }

    @Override
    public Video findById(int id) {
        String sql = "SELECT id,title,description,video_path,thumbnail,category_id,created_at,updated_at FROM videos WHERE id=?";
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (Exception ignored) {}
        return null;
    }

    @Override
    public int create(Video v) {
        String sql = "INSERT INTO videos(title,description,video_path,thumbnail,category_id) VALUES (?,?,?,?,?)";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getTitle());
            ps.setString(2, v.getDescription());
            ps.setString(3, v.getVideoPath());
            ps.setString(4, v.getThumbnail());
            if (v.getCategoryId() == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, v.getCategoryId());
            int r = ps.executeUpdate();
            if (r > 0) {
                try (ResultSet k = ps.getGeneratedKeys()) {
                    if (k.next()) return k.getInt(1);
                }
            }
        } catch (Exception ignored) {}
        return -1;
    }

    @Override
    public void update(Video v) {
        // nếu có file mới -> cập nhật tương ứng; nếu null -> giữ nguyên file cũ
        boolean hasVideo = v.getVideoPath() != null;
        boolean hasThumb = v.getThumbnail() != null;

        String sql;
        if (hasVideo && hasThumb)
            sql = "UPDATE videos SET title=?,description=?,video_path=?,thumbnail=?,category_id=? WHERE id=?";
        else if (hasVideo)
            sql = "UPDATE videos SET title=?,description=?,video_path=?,category_id=? WHERE id=?";
        else if (hasThumb)
            sql = "UPDATE videos SET title=?,description=?,thumbnail=?,category_id=? WHERE id=?";
        else
            sql = "UPDATE videos SET title=?,description=?,category_id=? WHERE id=?";

        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, v.getTitle());
            ps.setString(i++, v.getDescription());
            if (hasVideo) ps.setString(i++, v.getVideoPath());
            if (hasThumb) ps.setString(i++, v.getThumbnail());
            if (v.getCategoryId() == null) ps.setNull(i++, Types.INTEGER); else ps.setInt(i++, v.getCategoryId());
            ps.setInt(i, v.getId());
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM videos WHERE id=?";
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }
}
