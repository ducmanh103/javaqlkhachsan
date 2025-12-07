/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.javaqlkhachsan;

import java.sql.Connection;
import javax.swing.JOptionPane;
/**
 *
 * @author hualv
 */
public class Javaqlkhachsan {

    public static void main(String[] args) {
        // 1. Kiểm tra kết nối CSDL khi khởi động
        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) {
                // Nếu kết nối thất bại (DBConnect.getConnection() trả về null)
                JOptionPane.showMessageDialog(null, "Không thể kết nối đến Cơ sở dữ liệu. Ứng dụng sẽ thoát.", "Lỗi Khởi động", JOptionPane.ERROR_MESSAGE);
                return; // Thoát ứng dụng
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Lỗi xảy ra trong quá trình kiểm tra CSDL: " + e.getMessage(), "Lỗi Khởi động", JOptionPane.ERROR_MESSAGE);
            return; // Thoát ứng dụng
        }
        
        // 2. Nếu kết nối CSDL thành công, khởi chạy Form Đăng nhập
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                DangNhap loginForm = new DangNhap();
                loginForm.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE); 
                loginForm.setLocationRelativeTo(null);
                loginForm.setVisible(true);
            }
        });
    }
}
