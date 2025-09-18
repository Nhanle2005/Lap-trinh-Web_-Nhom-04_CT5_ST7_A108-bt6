
package Dao;

import Entity.Category;
import java.util.List;

public interface CategoryDao {
    List<Category> search(String q, int page, int size);
    long count(String q);
    Category findById(int id);
    int create(Category cat);
    void update(Category cat);
    void delete(int id);
}
