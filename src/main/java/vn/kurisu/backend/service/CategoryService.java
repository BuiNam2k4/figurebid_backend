package vn.kurisu.backend.service;

import java.util.List;
import vn.kurisu.backend.dto.CategoryRequest;
import vn.kurisu.backend.dto.CategoryResponse;

public interface CategoryService {

    CategoryResponse createCategory(CategoryRequest request);

    CategoryResponse getCategoryById(Long id);

    List<CategoryResponse> listAllCategories();

    CategoryResponse updateCategory(Long id, CategoryRequest request);

    void deleteCategory(Long id);
}
