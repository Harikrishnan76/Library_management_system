package com.library.entity;

import java.sql.Date;

/** Represents a book borrowing record. */
public class BookIssue {
    private int id;
    private int bookId;
    private int memberId;
    private Date issueDate;
    private Date dueDate;
    private Date returnDate;
    private String status;

    public BookIssue(int id, int bookId, int memberId, Date issueDate,
                     Date dueDate, Date returnDate, String status) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public Date getIssueDate() { return issueDate; }
    public Date getDueDate() { return dueDate; }
    public Date getReturnDate() { return returnDate; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        return "Issue ID: " + id + " | Book ID: " + bookId
                + " | Member ID: " + memberId + " | Issued: " + issueDate
                + " | Due: " + dueDate + " | Returned: " + returnDate
                + " | Status: " + status;
    }
}
