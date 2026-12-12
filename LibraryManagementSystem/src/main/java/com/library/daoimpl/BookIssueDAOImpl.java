package com.library.daoimpl;

import com.library.dao.BookIssueDAO;
import com.library.entity.BookIssue;
import com.library.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Issue/return uses a transaction because both the issue record and stock
 * count must change together. If a step fails, the transaction is rolled back.
 */
public class BookIssueDAOImpl implements BookIssueDAO {

    @Override
    public boolean issueBook(int bookId, int memberId, int loanDays) throws Exception {
        if (loanDays <= 0) {
            throw new IllegalArgumentException("Loan duration must be greater than zero.");
        }

        String reduceStock = "UPDATE books SET available_copies = available_copies - 1 "
                           + "WHERE id = ? AND available_copies > 0";
        String checkMember = "SELECT id FROM members WHERE id = ?";
        String insertIssue = "INSERT INTO book_issues(book_id, member_id, issue_date, due_date, status) "
                           + "VALUES (?, ?, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL ? DAY), 'ISSUED')";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                // Step 1: Reduce available stock only if a copy is available.
                try (PreparedStatement statement = connection.prepareStatement(reduceStock)) {
                    statement.setInt(1, bookId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Book does not exist or no copies are available.");
                    }
                }

                // Step 2: Confirm that the member ID exists.
                try (PreparedStatement statement = connection.prepareStatement(checkMember)) {
                    statement.setInt(1, memberId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Member ID does not exist.");
                        }
                    }
                }

                // Step 3: Create the borrowing record.
                try (PreparedStatement statement = connection.prepareStatement(insertIssue)) {
                    statement.setInt(1, bookId);
                    statement.setInt(2, memberId);
                    statement.setInt(3, loanDays);
                    statement.executeUpdate();
                }

                connection.commit();
                return true;
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    @Override
    public boolean returnBook(int issueId) throws Exception {
        String findIssue = "SELECT book_id FROM book_issues "
                         + "WHERE id = ? AND status = 'ISSUED' FOR UPDATE";
        String markReturned = "UPDATE book_issues SET status='RETURNED', return_date=CURRENT_DATE WHERE id=?";
        String increaseStock = "UPDATE books SET available_copies=available_copies+1 "
                             + "WHERE id=? AND available_copies < total_copies";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                int bookId;

                // Find an active issue and lock that record during this transaction.
                try (PreparedStatement statement = connection.prepareStatement(findIssue)) {
                    statement.setInt(1, issueId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Active issue record was not found.");
                        }
                        bookId = result.getInt("book_id");
                    }
                }

                // Mark the issue as returned.
                try (PreparedStatement statement = connection.prepareStatement(markReturned)) {
                    statement.setInt(1, issueId);
                    statement.executeUpdate();
                }

                // Put the returned copy back into available stock.
                try (PreparedStatement statement = connection.prepareStatement(increaseStock)) {
                    statement.setInt(1, bookId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Could not update the book stock.");
                    }
                }

                connection.commit();
                return true;
            } catch (Exception exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<BookIssue> getAllIssues() throws Exception {
        List<BookIssue> issues = new ArrayList<>();
        String sql = "SELECT * FROM book_issues ORDER BY id DESC";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                issues.add(new BookIssue(
                        result.getInt("id"),
                        result.getInt("book_id"),
                        result.getInt("member_id"),
                        result.getDate("issue_date"),
                        result.getDate("due_date"),
                        result.getDate("return_date"),
                        result.getString("status")
                ));
            }
        }
        return issues;
    }
}
