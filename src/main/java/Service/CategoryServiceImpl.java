package Service;

import DBController.DB;
import Entity.CategoryEntity;

import java.sql.Connection;     
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CategoryServiceImpl implements CategoryService {

    @Override
    public List<CategoryEntity> findAll() {
        List<CategoryEntity> list = new ArrayList<>();
        String sql = "SELECT id, name, image FROM categories ORDER BY id DESC";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                CategoryEntity cat = new CategoryEntity();
                cat.setId(rs.getInt("id"));
                cat.setName(rs.getString("name"));
                cat.setImage(rs.getString("image")); 
                list.add(cat);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
