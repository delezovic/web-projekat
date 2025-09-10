package rs.raf.demo.services;

import rs.raf.demo.entities.Category;
import rs.raf.demo.repositories.category.CategoryRepository;

import javax.inject.Inject;
import java.util.List;

public class CategoryService {

    @Inject
    private CategoryRepository categoryRepository;
    public Category addCategory(Category category) { return categoryRepository.addCategory(category); }
    public List<Category> allCategories(int page) { return categoryRepository.allCategories(page); }
    public Category findCategory(Integer id) { return categoryRepository.findCategory(id); }
    public void deleteCategory(Integer id) { categoryRepository.deleteCategory(id); }
    public Category updateCategory(Category category) { return categoryRepository.updateCategory(category); }
    public boolean hasEvents(Integer categoryId) { return categoryRepository.hasEvents(categoryId); }
}