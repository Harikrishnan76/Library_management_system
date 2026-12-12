package com.library.daoimpl;

import com.library.dao.BookDAO;
import com.library.entity.Book;
import com.library.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation of book CRUD operations. */
public class BookDAOImpl implements BookDAO {

    private Book convertRowToBook(ResultSet result) throws SQLException {
        return new Book(
                result.getInt("id"),
                result.getString("title"),
                result.getString("author"),
                result.getString("isbn"),
                result.getInt("category_id"),
                result.getInt("total_copies"),
                result.getInt("available_copies")
        );
    }

    @Override
    public boolean addBook(Book book) throws Exception {
        String sql = "INSERT INTO books(title, author, isbn, category_id, total_copies, available_copies) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setString(3, book.getIsbn());
            statement.setInt(4, book.getCategoryId());
            statement.setInt(5, book.getTotalCopies());
            statement.setInt(6, book.getTotalCopies());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public List<Book> getAllBooks() throws Exception {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY id";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                books.add(convertRowToBook(result));
            }
        }
        return books;
    }

    @Override
    public Book getBookById(int id) throws Exception {
        String sql = "SELECT * FROM books WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return convertRowToBook(result);
                }
            }
        }
        return null;
    }

    @Override
    public boolean updateBook(Book book) throws Exception {
        // Never reduce total stock below the number currently on loan.
        String sql = "UPDATE books SET title=?, author=?, isbn=?, category_id=?, "
                   + "total_copies=?, available_copies=? WHERE id=?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setString(3, book.getIsbn());
            statement.setInt(4, book.getCategoryId());
            statement.setInt(5, book.getTotalCopies());
            statement.setInt(6, book.getAvailableCopies());
            statement.setInt(7, book.getId());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean deleteBook(int id) throws Exception {
        String sql = "DELETE FROM books WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
