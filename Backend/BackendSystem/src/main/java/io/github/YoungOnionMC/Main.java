package io.github.YoungOnionMC;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    static final String POSTGRES_URL = "jdbc:postgresql://localhost:5432/postgres";
    static final String USER = "postgres";
    static final String PASSWORD = "my_27_postGRES!";

    public void setupTables(Connection conn) throws SQLException {
        var stmt = conn.prepareStatement("CREATE TABLE IF NOT EXISTS ");

    }

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(POSTGRES_URL, USER, PASSWORD)) {
            if (conn != null) {
                System.out.println("Connected to PostgreSQL database");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}