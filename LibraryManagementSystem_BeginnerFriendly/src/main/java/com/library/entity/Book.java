package com.library.entity;

/**
 * Entity class for a book.
 * availableCopies tells us how many copies can still be borrowed.
 */
public class Book {
    private int id;
    private String title;
    private String author;
    private String isbn;
    private int categoryId;
    private int totalCopies;
    private int availableCopies;

    public Book() {
    }

    public Book(int id, String title, String author, String isbn,
                int categoryId, int totalCopies, int availableCopies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.categoryId = categoryId;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    @Override
    public String toString() {
        return "Book ID: " + id
                + " | Title: " + title
                + " | Author: " + author
                + " | ISBN: " + isbn
                + " | Category ID: " + categoryId
                + " | Copies available: " + availableCopies + "/" + totalCopies;
    }
}
