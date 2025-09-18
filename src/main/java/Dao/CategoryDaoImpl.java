
package Dao;

import DBController.DB;
import Entity.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDaoImpl implements CategoryDao {

    private Category map(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setDescription(rs.getString("description"));
        c.setImage(rs.getString("image"));
        return c;
    }

    @Override
    public List<Category> search(String q, int page, int size) {
        List<Category> list = new ArrayList<>();
        String kw = (q == null || q.isBlank()) ? null : "%" + q.trim().toLowerCase() + "%";
        String sql = """
            SELECT id, name, description, image
            FROM categories
            WHERE (? IS NULL OR LOWER(name) LIKE ? OR LOWER(description) LIKE ?)
            ORDER BY id DESC
            LIMIT ? OFFSET ?
            """;
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ps.setInt(4, size);
            ps.setInt(5, Math.max(0, (page - 1)) * size);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (Exception ignored) {}
        return list;
    }

    @Override
    public long count(String q) {
        String kw = (q == null || q.isBlank()) ? null : "%" + q.trim().toLowerCase() + "%";
        String sql = """
            SELECT COUNT(*) FROM categories
            WHERE (? IS NULL OR LOWER(name) LIKE ? OR LOWER(description) LIKE ?)
            """;
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (Exception ignored) {}
        return 0;
    }

    @Override
    public Category findById(int id) {
        String sql = "SELECT id, name, description, image FROM categories WHERE id=?";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (Exception ignored) {}
        return null;
    }

    @Override
    public int create(Category cat) {
        String sql = "INSERT INTO categories(name, description, image) VALUES(?,?,?)";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cat.getName());
            ps.setString(2, cat.getDescription());
            ps.setString(3, cat.getImage());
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
    public void update(Category c) {
        if (c.getImage() != null) {
            // có ảnh mới -> update cả image
            String sql = "UPDATE categories SET name=?, description=?, image=? WHERE id=?";
            try (Connection cn = DB.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, c.getName());
                ps.setString(2, c.getDescription());
                ps.setString(3, c.getImage());
                ps.setInt(4, c.getId());
                ps.executeUpdate();
            } catch (Exception ignored) {}
        } else {
            // không có ảnh mới -> giữ ảnh cũ
            String sql = "UPDATE categories SET name=?, description=? WHERE id=?";
            try (Connection cn = DB.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, c.getName());
                ps.setString(2, c.getDescription());
                ps.setInt(3, c.getId());
                ps.executeUpdate();
            } catch (Exception ignored) {}
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM categories WHERE id=?";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }
}
