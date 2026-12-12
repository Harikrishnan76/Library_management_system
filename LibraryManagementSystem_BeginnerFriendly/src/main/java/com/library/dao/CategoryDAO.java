package com.library.dao;

import com.library.entity.Category;
import java.util.List;

/** DAO interface declares operations; it does not contain SQL code. */
public interface CategoryDAO {
    boolean addCategory(Category category) throws Exception;
    List<Category> getAllCategories() throws Exception;
    Category getCategoryById(int id) throws Exception;
    boolean updateCategory(Category category) throws Exception;
    boolean deleteCategory(int id) throws Exception;
}
