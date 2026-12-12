package com.library.dao;

import com.library.entity.BookIssue;
import java.util.List;

public interface BookIssueDAO {
    boolean issueBook(int bookId, int memberId, int loanDays) throws Exception;
    boolean returnBook(int issueId) throws Exception;
    List<BookIssue> getAllIssues() throws Exception;
}
