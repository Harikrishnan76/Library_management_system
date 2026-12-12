package com.library.dao;

import com.library.entity.Book;
import java.util.List;

public interface BookDAO {
    boolean addBook(Book book) throws Exception;
    List<Book> getAllBooks() throws Exception;
    Book getBookById(int id) throws Exception;
    boolean updateBook(Book book) throws Exception;
    boolean deleteBook(int id) throws Exception;
}
