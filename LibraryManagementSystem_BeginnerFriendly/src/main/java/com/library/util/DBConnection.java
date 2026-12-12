package com.library.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * This class contains the code needed to connect Java to MySQL.
 * Other classes call DBConnection.getConnection() when they need the database.
 */
public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC";

    // Change these values to match the MySQL account you created.
    private static final String USERNAME = "library_user";
    private static final String PASSWORD = "change_me";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
