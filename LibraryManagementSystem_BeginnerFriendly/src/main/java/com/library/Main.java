package com.library;

import com.library.dao.*;
import com.library.daoimpl.*;
import com.library.entity.*;

import java.util.Scanner;

/**
 * Main class: displays menus and reads keyboard input.
 * SQL is kept in DAOImpl classes, not in this class.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    private static final CategoryDAO categoryDAO = new CategoryDAOImpl();
    private static final BookDAO bookDAO = new BookDAOImpl();
    private static final MemberDAO memberDAO = new MemberDAOImpl();
    private static final BookIssueDAO issueDAO = new BookIssueDAOImpl();

    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("     LIBRARY MANAGEMENT SYSTEM");
        System.out.println("==================================");

        while (true) {
            System.out.println("\nMAIN MENU");
            System.out.println("1. Manage Categories");
            System.out.println("2. Manage Books");
            System.out.println("3. Manage Members");
            System.out.println("4. Issue / Return Books");
            System.out.println("0. Exit");

            int choice = readInt("Enter choice: ");

            try {
                switch (choice) {
                    case 1 -> categoryMenu();
                    case 2 -> bookMenu();
                    case 3 -> memberMenu();
                    case 4 -> issueMenu();
                    case 0 -> {
                        System.out.println("Thank you. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Please select a valid menu option.");
                }
            } catch (Exception exception) {
                System.out.println("Something went wrong: " + exception.getMessage());
            }
        }
    }

    // ---------------- CATEGORY MENU ----------------

    private static void categoryMenu() throws Exception {
        while (true) {
            System.out.println("\nCATEGORY MENU");
            System.out.println("1. Add category");
            System.out.println("2. List categories");
            System.out.println("3. Find category");
            System.out.println("4. Update category");
            System.out.println("5. Delete category");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");
            if (choice == 0) return;

            switch (choice) {
                case 1 -> {
                    String name = readText("Category name: ");
                    boolean added = categoryDAO.addCategory(new Category(name));
                    printResult(added, "Category added.");
                }
                case 2 -> categoryDAO.getAllCategories().forEach(System.out::println);
                case 3 -> {
                    int id = readInt("Category ID: ");
                    Category category = categoryDAO.getCategoryById(id);
                    System.out.println(category == null ? "Category not found." : category);
                }
                case 4 -> {
                    int id = readInt("Category ID to update: ");
                    Category existing = categoryDAO.getCategoryById(id);
                    if (existing == null) {
                        System.out.println("Category not found.");
                    } else {
                        String newName = readText("New category name: ");
                        printResult(categoryDAO.updateCategory(new Category(id, newName)), "Category updated.");
                    }
                }
                case 5 -> {
                    int id = readInt("Category ID to delete: ");
                    printResult(categoryDAO.deleteCategory(id), "Category deleted.");
                    System.out.println("A category used by books cannot be deleted.");
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // ---------------- BOOK MENU ----------------

    private static void bookMenu() throws Exception {
        while (true) {
            System.out.println("\nBOOK MENU");
            System.out.println("1. Add book");
            System.out.println("2. List books");
            System.out.println("3. Find book");
            System.out.println("4. Update book");
            System.out.println("5. Delete book");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");
            if (choice == 0) return;

            switch (choice) {
                case 1 -> addBook();
                case 2 -> bookDAO.getAllBooks().forEach(System.out::println);
                case 3 -> {
                    Book book = bookDAO.getBookById(readInt("Book ID: "));
                    System.out.println(book == null ? "Book not found." : book);
                }
                case 4 -> updateBook();
                case 5 -> {
                    int id = readInt("Book ID to delete: ");
                    printResult(bookDAO.deleteBook(id), "Book deleted.");
                    System.out.println("Books referenced by issue history cannot be deleted.");
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void addBook() throws Exception {
        String title = readText("Book title: ");
        String author = readText("Author: ");
        String isbn = readText("ISBN (or leave blank): ");
        int categoryId = readInt("Existing category ID: ");
        int copies = readInt("Number of copies: ");

        if (copies < 1) {
            System.out.println("Please enter at least one copy.");
            return;
        }

        Book book = new Book(0, title, author, blankToNull(isbn),
                categoryId, copies, copies);
        printResult(bookDAO.addBook(book), "Book added.");
    }

    private static void updateBook() throws Exception {
        int id = readInt("Book ID to update: ");
        Book oldBook = bookDAO.getBookById(id);

        if (oldBook == null) {
            System.out.println("Book not found.");
            return;
        }

        System.out.println("Current values: " + oldBook);
        String title = readText("New title: ");
        String author = readText("New author: ");
        String isbn = readText("New ISBN (blank means keep current): ");
        int categoryId = readInt("New category ID: ");
        int totalCopies = readInt("New total number of copies: ");

        int copiesOnLoan = oldBook.getTotalCopies() - oldBook.getAvailableCopies();
        if (totalCopies < copiesOnLoan) {
            System.out.println("Total copies cannot be less than copies currently borrowed: " + copiesOnLoan);
            return;
        }

        // Available copies = total copies - copies currently borrowed.
        int availableCopies = totalCopies - copiesOnLoan;

        Book updatedBook = new Book(
                id, title, author,
                isbn.isBlank() ? oldBook.getIsbn() : isbn,
                categoryId, totalCopies, availableCopies
        );

        printResult(bookDAO.updateBook(updatedBook), "Book updated.");
    }

    // ---------------- MEMBER MENU ----------------

    private static void memberMenu() throws Exception {
        while (true) {
            System.out.println("\nMEMBER MENU");
            System.out.println("1. Register member");
            System.out.println("2. List members");
            System.out.println("3. Find member");
            System.out.println("4. Update member");
            System.out.println("5. Delete member");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");
            if (choice == 0) return;

            switch (choice) {
                case 1 -> {
                    Member member = new Member(0,
                            readText("Name: "),
                            readText("Email: "),
                            readText("Phone: "));
                    printResult(memberDAO.addMember(member), "Member registered.");
                }
                case 2 -> memberDAO.getAllMembers().forEach(System.out::println);
                case 3 -> {
                    Member member = memberDAO.getMemberById(readInt("Member ID: "));
                    System.out.println(member == null ? "Member not found." : member);
                }
                case 4 -> updateMember();
                case 5 -> {
                    int id = readInt("Member ID to delete: ");
                    printResult(memberDAO.deleteMember(id), "Member deleted.");
                    System.out.println("A member referenced in borrowing history cannot be deleted.");
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void updateMember() throws Exception {
        int id = readInt("Member ID to update: ");
        Member oldMember = memberDAO.getMemberById(id);

        if (oldMember == null) {
            System.out.println("Member not found.");
            return;
        }

        String name = readText("New name: ");
        String email = readText("New email: ");
        String phone = readText("New phone: ");

        Member updatedMember = new Member(
                id,
                name.isBlank() ? oldMember.getName() : name,
                email.isBlank() ? oldMember.getEmail() : email,
                phone.isBlank() ? oldMember.getPhone() : phone
        );

        printResult(memberDAO.updateMember(updatedMember), "Member updated.");
    }

    // ---------------- ISSUE / RETURN MENU ----------------

    private static void issueMenu() throws Exception {
        while (true) {
            System.out.println("\nISSUE / RETURN MENU");
            System.out.println("1. Issue a book");
            System.out.println("2. Return a book");
            System.out.println("3. Show issue history");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");
            if (choice == 0) return;

            switch (choice) {
                case 1 -> {
                    int bookId = readInt("Book ID: ");
                    int memberId = readInt("Member ID: ");
                    int loanDays = readInt("Loan duration in days: ");
                    printResult(issueDAO.issueBook(bookId, memberId, loanDays), "Book issued.");
                }
                case 2 -> {
                    int issueId = readInt("Issue record ID: ");
                    printResult(issueDAO.returnBook(issueId), "Book returned.");
                }
                case 3 -> issueDAO.getAllIssues().forEach(System.out::println);
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // ---------------- INPUT HELPERS ----------------

    /** Keeps asking until the user enters a valid whole number. */
    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a number, for example 1.");
            }
        }
    }

    /** Reads text; empty input is allowed where the menu supports it. */
    private static String readText(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private static String blankToNull(String value) {
        return value.isBlank() ? null : value;
    }

    private static void printResult(boolean success, String successMessage) {
        if (success) {
            System.out.println(successMessage);
        } else {
            System.out.println("No record was changed. Check the ID and database constraints.");
        }
    }
}
