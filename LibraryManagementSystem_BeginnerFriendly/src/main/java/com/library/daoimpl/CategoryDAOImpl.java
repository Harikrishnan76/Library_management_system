package com.library.daoimpl;

import com.library.dao.CategoryDAO;
import com.library.entity.Category;
import com.library.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of CategoryDAO. */
public class CategoryDAOImpl implements CategoryDAO {

    @Override
    public boolean addCategory(Category category) throws Exception {
        String sql = "INSERT INTO categories(name) VALUES (?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.getName());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public List<Category> getAllCategories() throws Exception {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT id, name FROM categories ORDER BY id";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                categories.add(new Category(result.getInt("id"), result.getString("name")));
            }
        }
        return categories;
    }

    @Override
    public Category getCategoryById(int id) throws Exception {
        String sql = "SELECT id, name FROM categories WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Category(result.getInt("id"), result.getString("name"));
                }
            }
        }
        return null;
    }

    @Override
    public boolean updateCategory(Category category) throws Exception {
        String sql = "UPDATE categories SET name = ? WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.getName());
            statement.setInt(2, category.getId());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean deleteCategory(int id) throws Exception {
        String sql = "DELETE FROM categories WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
