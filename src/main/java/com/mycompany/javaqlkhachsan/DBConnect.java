package com.mycompany.javaqlkhachsan;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnect {
    
    // --- THÔNG SỐ KẾT NỐI ---
    private static final String SERVER_AND_PORT = "localhost:1433"; 
    private static final String DB_NAME = "qlkhachsan"; 
    private static final String DRIVER_CLASS = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    private static final String URL_WIN_AUTH = 
    "jdbc:sqlserver://" + SERVER_AND_PORT + ";databaseName=" + DB_NAME + ";integratedSecurity=true;trustServerCertificate=true";
    //
    public static Connection getConnection() {
        Connection conn = null;
        try {
            // 1. Load Driver
            Class.forName(DRIVER_CLASS);
            
            // 2. Thiết lập kết nối (Chỉ truyền URL_WIN_AUTH, không truyền user/pass)
            conn = DriverManager.getConnection(URL_WIN_AUTH); 

        
            
        } catch (ClassNotFoundException e) {
     
            // e.printStackTrace(); 
        } catch (SQLException e) {
           
        }
        return conn;
    }
}