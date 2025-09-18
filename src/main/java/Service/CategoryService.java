package Service;

import Entity.CategoryEntity;
import java.util.List;

public interface CategoryService {
    List<CategoryEntity> findAll();
}
