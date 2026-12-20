
package com.zinhle.studentregistration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    public static Connection getConnection() throws SQLException {

        String host = System.getenv().getOrDefault(
                "MYSQLHOST", "localhost");

        String port = System.getenv().getOrDefault(
                "MYSQLPORT", "3306");

        String database = System.getenv().getOrDefault(
                "MYSQLDATABASE", "StudentRegistrationDB");

        String user = System.getenv().getOrDefault(
                "MYSQLUSER", "root");

        String password = System.getenv("MYSQLPASSWORD");

        if (password == null || password.isBlank()) {
            throw new SQLException(
                    "Database password environment variable is missing.");
        }

        String url = "jdbc:mysql://" + host + ":" + port
                + "/" + database;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC Driver not found!", e);
        }

        return DriverManager.getConnection(url, user, password);
    }
}
