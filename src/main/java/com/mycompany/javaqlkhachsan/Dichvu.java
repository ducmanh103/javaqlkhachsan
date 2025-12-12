/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.javaqlkhachsan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author thithai
 */
public class Dichvu extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Dichvu.class.getName());

    public Dichvu() {
        initComponents();
        Khoi_tao_table();
        Insert_DTB();
        jButton1.addActionListener(evt -> jButton1ActionPerformed(evt));
        jButton2.addActionListener(evt -> jButton2ActionPerformed(evt));
        jButton3.addActionListener(evt -> jButton3ActionPerformed(evt));
        jButton4.addActionListener(evt -> jButton4ActionPerformed(evt));
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseClicked(java.awt.event.MouseEvent evt) {
                Table_click();
            }
        });

    }
    private DefaultTableModel model;
    private void Khoi_tao_table(){
        model = new DefaultTableModel();
        model.addColumn("Mã DV");
        model.addColumn("Tên DV");
        model.addColumn("Đơn Vị Tính");
        model.addColumn("Đơn giá");
        jTable1.setModel(model);
    }
    
    
    
    private void Insert_DTB(){
        try {
            model.setRowCount(0);
            Connection sql = DBConnect.getConnection();
            
            if(sql == null){
            System.out.print("Lỗi Kết Nối DATABASE");
            return;
            }
            
            String tmp = "Select * from dichvu";
            Statement quest = sql.createStatement();
            ResultSet answer = quest.executeQuery(tmp);
            while(answer.next()){
                Object[] row = new Object[4];
                
                row[0] = answer.getString("madv");
                row[1] = answer.getString("tendv");
                row[2] = answer.getString("donvitinh");
                row[3] = answer.getString("dongia");
                
                model.addRow(row);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
}
    
    
    private void Table_click(){
        int row = jTable1.getSelectedRow();
        
        if(row == -1){
            return;
        }
        
        jTextPane1.setText( jTable1.getValueAt(row, 0).toString());
        jTextPane2.setText( jTable1.getValueAt(row, 1).toString());
        jTextPane4.setText( jTable1.getValueAt(row, 2).toString());
        jTextPane3.setText( jTable1.getValueAt(row, 3).toString());
        
        }
        
 private void jButton1ActionPerformed(java.awt.event.ActionEvent evt){
        String madv = jTextPane1.getText().trim();
        String tendv = jTextPane2.getText().trim();
        String dvi = jTextPane4.getText().trim();
        String gia = jTextPane3.getText().trim();
        
        if(madv.isEmpty() || tendv.isEmpty() || dvi.isEmpty() || gia.isEmpty()){
        JOptionPane.showMessageDialog(this,"Vui Lòng nhập đủ danh mục !");
        return;
        }
        
        int gia1 = 0;
        try {
            gia1 = Integer.parseInt(gia);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Giá phải là số");
        return;
        }
        
        try {
         Connection sql = DBConnect.getConnection();
            
            if(sql == null){
            System.out.print("Lỗi Kết Nối DATABASE");
            return;
            }
          String tmp = "INSERT INTO dichvu(madv,tendv,donvitinh,dongia) VALUES (?,?,?,?)";
          PreparedStatement ps = sql.prepareStatement(tmp);
          
          ps.setString(1, madv);
          ps.setString(2, tendv);
          ps.setString(3, dvi);
          ps.setInt(4, gia1);
          
          ps.executeUpdate();
          JOptionPane.showMessageDialog(this, "Thêm thành công!");
          Insert_DTB();
          sql.close();
        }catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
        
    }
 
 private void jButton2ActionPerformed(java.awt.event.ActionEvent evt){
     String madv = jTextPane1.getText().trim();
     String tendv = jTextPane2.getText().trim();
     String dvi = jTextPane4.getText().trim();
     String gia = jTextPane3.getText().trim();
        
     if(madv.isEmpty()){
        JOptionPane.showMessageDialog(this,"Vui Lòng chọn dịch vụ cần sửa !");
        return;
     }
     
     int gia1 = 0;
        try {
            gia1 = Integer.parseInt(gia);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Giá phải là số");
        return;
        }
        
        
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn muốn cập nhật Mã dv: " + madv + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try {
         Connection sql = DBConnect.getConnection();
            
            if(sql == null){
            System.out.print("Lỗi Kết Nối DATABASE");
            return;
            }
          String tmp = "UPDATE dichvu SET  tendv=?, donvitinh=?, dongia=? WHERE madv=?";
          PreparedStatement ps = sql.prepareStatement(tmp);
          
          ps.setString(4, madv);
          ps.setString(1, tendv);
          ps.setString(2, dvi);
          ps.setInt(3, gia1);
          
          ps.executeUpdate();
          JOptionPane.showMessageDialog(this, "Sửa Thành Công!");
          Insert_DTB();
          sql.close();
        }catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
 }
 
 
 
 private void jButton3ActionPerformed(java.awt.event.ActionEvent evt){
     String madv = jTextPane1.getText().trim();
     
     if(madv.isEmpty()){
        JOptionPane.showMessageDialog(this,"Vui Lòng chọn dịch vụ cần xóa !");
        return;
     }

        
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn muốn xóa Mã dv: " + madv + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try {
         Connection sql = DBConnect.getConnection();
            
            if(sql == null){
            System.out.print("Lỗi Kết Nối DATABASE");
            return;
            }
          String tmp = "DELETE From dichvu WHERE madv=?";
          PreparedStatement ps = sql.prepareStatement(tmp);
          
          ps.setString(1, madv);
         
          
          ps.executeUpdate();
          JOptionPane.showMessageDialog(this, "Xóa Thành Công!");
          Insert_DTB();
          sql.close();
        }catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
 }
 
 private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {                                         
     String timKiem = JOptionPane.showInputDialog(this, "Nhập Tên hoặc Mã KH để tìm:");
     if (timKiem == null || timKiem.trim().isEmpty()) {
            Insert_DTB();
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn muốn tìm kiếm : " + timKiem + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try {
             model.setRowCount(0);
         Connection sql = DBConnect.getConnection();
            
            if(sql == null){
            System.out.print("Lỗi Kết Nối DATABASE");
            return;
            }
          String tmp = "Select * from dichvu where madv = ? OR tendv = ?";
          PreparedStatement ps = sql.prepareStatement(tmp);
          
          ps.setString(1, timKiem);
         ps.setString(2,timKiem);
          
          ResultSet answer = ps.executeQuery();
            while(answer.next()){
                Object[] row = new Object[4];
                
                row[0] = answer.getString("madv");
                row[1] = answer.getString("tendv");
                row[2] = answer.getString("donvitinh");
                row[3] = answer.getString("dongia");
                
                model.addRow(row);
            }
          
        }catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }                                       
 
 
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        jScrollPane5 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTextPane3 = new javax.swing.JTextPane();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTextPane4 = new javax.swing.JTextPane();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextPane1 = new javax.swing.JTextPane();
        jButton3 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTextPane2 = new javax.swing.JTextPane();
        jButton4 = new javax.swing.JButton();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();
        jMenu3 = new javax.swing.JMenu();
        jMenu4 = new javax.swing.JMenu();
        jMenu5 = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane5.setViewportView(jTable1);

        jScrollPane3.setViewportView(jTextPane3);

        jScrollPane4.setViewportView(jTextPane4);

        jButton1.setText("Thêm");

        jButton2.setText("Sửa");

        jLabel1.setText("Mã dịch vụ");

        jLabel2.setText("Tên Dịch vụ");

        jLabel4.setText("Đơn vị tính");

        jLabel6.setText("Đơn giá");
        jLabel6.setToolTipText("");

        jScrollPane1.setViewportView(jTextPane1);

        jButton3.setText("Xóa");

        jScrollPane2.setViewportView(jTextPane2);

        jButton4.setText("Tìm kiếm");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jMenu1.setText("Phòng");
        jMenu1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu1MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu1);

        jMenu2.setText("Dịch vụ");
        jMenu2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu2MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu2);

        jMenu3.setText("Khách Hàng");
        jMenu3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu3MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu3);

        jMenu4.setText("Đặt Phòng");
        jMenu4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu4MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu4);

        jMenu5.setText("Thanh Toán");
        jMenu5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jMenu5MouseClicked(evt);
            }
        });
        jMenuBar1.add(jMenu5);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(66, 66, 66)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(9, 9, 9)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jScrollPane3)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(58, 58, 58)
                        .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(37, 37, 37)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton4))))
                .addContainerGap(174, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(48, 48, 48)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(jLabel4)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jLabel2)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel6))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(50, 50, 50)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addGap(38, 38, 38)
                        .addComponent(jButton2)
                        .addGap(38, 38, 38)
                        .addComponent(jButton3)
                        .addGap(39, 39, 39)
                        .addComponent(jButton4))
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap(94, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>                        

    private void jMenu3MouseClicked(java.awt.event.MouseEvent evt) {                                    
        // TODO add your handling code here:
         KhachHang mainForm = new KhachHang();
                    mainForm.setLocationRelativeTo(null); // Đặt form giữa màn hình (Tùy chọn)
                    mainForm.setVisible(true);
                     this.dispose();
    }                                   

    private void jMenu1MouseClicked(java.awt.event.MouseEvent evt) {                                    
        // TODO add your handling code here:
        Phong mainForm = new Phong();
                    mainForm.setLocationRelativeTo(null); // Đặt form giữa màn hình (Tùy chọn)
                    mainForm.setVisible(true);
                     this.dispose();
    }                                   

    private void jMenu2MouseClicked(java.awt.event.MouseEvent evt) {                                    
        // TODO add your handling code here:
         Dichvu mainForm = new Dichvu();
                    mainForm.setLocationRelativeTo(null); // Đặt form giữa màn hình (Tùy chọn)
                    mainForm.setVisible(true);
                     this.dispose();
    }                                   

    private void jMenu4MouseClicked(java.awt.event.MouseEvent evt) {                                    
        // TODO add your handling code here:
        DatPhong mainForm = new DatPhong();
                    mainForm.setLocationRelativeTo(null); // Đặt form giữa màn hình (Tùy chọn)
                    mainForm.setVisible(true);
                     this.dispose();
    }                                   

    private void jMenu5MouseClicked(java.awt.event.MouseEvent evt) {                                    
        // TODO add your handling code here:
        HoaDon mainForm = new HoaDon();
                    mainForm.setLocationRelativeTo(null); // Đặt form giữa màn hình (Tùy chọn)
                    mainForm.setVisible(true);
                     this.dispose();
    }                                   

     

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Dichvu().setVisible(true));
    }

    // Variables declaration - do not modify                     
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextPane jTextPane1;
    private javax.swing.JTextPane jTextPane2;
    private javax.swing.JTextPane jTextPane3;
    private javax.swing.JTextPane jTextPane4;
    // End of variables declaration                   
}
