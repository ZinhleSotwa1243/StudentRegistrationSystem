package com.zinhle.studentregistration;

import java.sql.Connection;

public class TestDatabaseConnection {

    public static void main(String[] args) {
        try {
            Connection connection = DatabaseConnection.getConnection();

            System.out.println("SUCCESS! Connected to StudentRegistrationDB.");

            connection.close();

        } catch (Exception e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}