package db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    // TODO: change user/password as per your local MySQL setup
    private static final String URL = "jdbc:mysql://localhost:3306/cams";
    private static final String USER = "root";
    private static final String PASSWORD = "Avkd@2006";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
