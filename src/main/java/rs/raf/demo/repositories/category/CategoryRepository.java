package rs.raf.demo.repositories.category;

import rs.raf.demo.entities.Category;
import java.util.List;

public interface CategoryRepository {
    Category addCategory(Category category);
    List<Category> allCategories(int page);
    Category findCategory(Integer id);
    void deleteCategory(Integer id);
    Category updateCategory(Category category);
    boolean hasEvents(Integer categoryId);
}
