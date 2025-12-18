package com.mycompany.javaqlkhachsan;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnect {

    // --- THÔNG SỐ KẾT NỐI ---
    private static final String SERVER_NAME = "manhmeo\\SQLEXPRESS"; 
    private static final String DB_NAME = "qlkhachsan";
    private static final String DRIVER_CLASS = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

    private static final String URL_WIN_AUTH =
        "jdbc:sqlserver://" + SERVER_NAME +
        ";databaseName=" + DB_NAME +
        ";integratedSecurity=true;" +
        "trustServerCertificate=true";

    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Load JDBC Driver
            Class.forName(DRIVER_CLASS);

            // Kết nối SQL Server (Windows Authentication)
            conn = DriverManager.getConnection(URL_WIN_AUTH);

            System.out.println("✅ Kết nối SQL Server thành công!");

        } catch (ClassNotFoundException e) {
            System.out.println("❌ Không tìm thấy JDBC Driver");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("❌ Lỗi kết nối SQL Server");
            e.printStackTrace();
        }
        return conn;
    }
}
