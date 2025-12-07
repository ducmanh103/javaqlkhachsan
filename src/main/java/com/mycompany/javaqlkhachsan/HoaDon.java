/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.javaqlkhachsan;



import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author hualv
 */
public class HoaDon extends javax.swing.JFrame {
    DefaultTableModel modelDichVu;
    DefaultTableModel modelChiTiet;
    DefaultTableModel modelThongTin;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(HoaDon.class.getName());

    /**
     * Creates new form HoaDon
     */
 public HoaDon() {
        initComponents();
        
        // 1. Cấu hình các bảng
        String[] tieuDeDV = {"Mã DV", "Tên Dịch Vụ", "Đơn Giá"};
        modelDichVu = new DefaultTableModel(tieuDeDV, 0);
        jTable2.setModel(modelDichVu);
        
        String[] tieuDeCT = {"Mã HD", "Mã Phòng", "Tên DV", "Số Lượng", "Thành Tiền"};
        modelChiTiet = new DefaultTableModel(tieuDeCT, 0);
        jTable1.setModel(modelChiTiet);
        
        // Cấu hình bảng 3 (Thông tin hợp đồng)
        // Lưu ý: Bạn cần kéo jTable3 vào form Design trước nhé
        modelThongTin = new DefaultTableModel(new String[]{"Mã HĐ", "Mã Phòng", "Ngày BĐ", "Ngày KT"}, 0);
        jTable3.setModel(modelThongTin);

        // 2. Load dữ liệu ban đầu
        loadBangDichVu(); // Bảng dịch vụ có sẵn (jTable2) - Cái này cố định, load 1 lần là đủ
        loadMaHoaDon();   // Load combobox

        // 3. Xử lý load dữ liệu cho item đầu tiên (nếu có)
        if (jComboBox1.getItemCount() > 0) {
            String firstHD = jComboBox1.getItemAt(0).toString();
            loadPhongTheoMaHD(firstHD);
            loadBangChiTiet(firstHD);    // <--- Load bảng chi tiết theo HĐ đầu tiên
            loadThongTinHopDong(firstHD); // <--- Load bảng thông tin theo HĐ đầu tiên
        }

        // 4. BẮT SỰ KIỆN KHI CHỌN COMBOBOX
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                if (jComboBox1.getSelectedItem() != null) {
                    String maHD = jComboBox1.getSelectedItem().toString();
                    
                    // Gọi 3 hàm load lại dữ liệu
                    loadPhongTheoMaHD(maHD);      // Load lại ComboBox Phòng
                    loadBangChiTiet(maHD);        // Load lại bảng chi tiết dịch vụ (Table 1)
                    loadThongTinHopDong(maHD);    // Load lại bảng thông tin ngày tháng (Table 3)
                }
            }
        });

        // 5. Sự kiện click bảng dịch vụ (Giữ nguyên)
        jTable2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = jTable2.getSelectedRow();
                if (row >= 0) {
                    String maDV = jTable2.getValueAt(row, 0).toString();
                    jTextPane4.setText(maDV);
                }
            }
        });
    }
    // --- Thêm hàm này vào trong class HoaDon ---
    // 1. Hàm chỉ load danh sách Mã Hóa Đơn (Chạy 1 lần lúc mở)
    private void loadMaHoaDon() {
        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) return;
            String sqlHD = "SELECT DISTINCT mahd FROM ctdatphong";
            PreparedStatement psHD = conn.prepareStatement(sqlHD);
            ResultSet rsHD = psHD.executeQuery();
            
            jComboBox1.removeAllItems(); 
            while(rsHD.next()){
                jComboBox1.addItem(rsHD.getString("mahd"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
private void loadThongTinHopDong(String maHD) {
    // Tiêu đề không thay đổi
    String[] tieuDe = {"Mã HĐ", "Mã Phòng", "Ngày Bắt Đầu",  "Số Ngày Thuê", "Tổng Tiền"};
    modelThongTin = new DefaultTableModel(tieuDe, 0);
    jTable3.setModel(modelThongTin); 
    
    try (Connection conn = DBConnect.getConnection()) {
        if (conn == null) return;

        // Cập nhật câu lệnh SQL để cộng thêm 1 vào DATEDIFF
        String sql = "SELECT dp.mahd, ct.maph, dp.ngaybatdau,  " +
                     // Tính Số Ngày Thuê: DATEDIFF + 1
                     "(DATEDIFF(DAY, dp.ngaybatdau, dp.ngayketthuc) + 1) AS songaythue, " +
                     // Tính Tổng Tiền: (DATEDIFF + 1) * giaph
                     "((DATEDIFF(DAY, dp.ngaybatdau, dp.ngayketthuc) + 1) * p.giaph) AS tongtien " +
                     "FROM datphong dp " +
                     "JOIN ctdatphong ct ON dp.mahd = ct.mahd " +
                     "JOIN phong p ON ct.maph = p.maph " +  
                     "WHERE dp.mahd = ?";
                     
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, maHD);
        ResultSet rs = ps.executeQuery();
        
        modelThongTin.setRowCount(0); 
        while (rs.next()) {
            Vector v = new Vector();
            v.add(rs.getString("mahd"));
            v.add(rs.getString("maph"));
            v.add(rs.getString("ngaybatdau"));
//            v.add(rs.getString("ngayketthuc"));
            
            // Lấy dữ liệu 2 cột đã được tính toán
            v.add(rs.getInt("songaythue")); 
            
            long tongTien = rs.getLong("tongtien");
            v.add(String.format("%d", tongTien));
            
            modelThongTin.addRow(v);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}
    // 2. Hàm load Phòng dựa theo Mã Hóa Đơn (Sẽ được gọi mỗi khi chọn Hóa đơn)
    private void loadPhongTheoMaHD(String maHD) {
        jComboBox2.removeAllItems(); // Xóa sạch phòng cũ
        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) return;
            
            // Chỉ lấy maph thuộc về mahd được truyền vào
            String sqlPh = "SELECT maph FROM ctdatphong WHERE mahd = ?";
            PreparedStatement psPh = conn.prepareStatement(sqlPh);
            psPh.setString(1, maHD);
            ResultSet rsPh = psPh.executeQuery();
            
            while(rsPh.next()){
                jComboBox2.addItem(rsPh.getString("maph"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadBangDichVu() {
        try (Connection conn = DBConnect.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Không thể kết nối CSDL!");
                return;
            }
            String sql = "SELECT madv, tendv, dongia FROM dichvu";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            modelDichVu.setRowCount(0); // Xóa dữ liệu cũ
            while (rs.next()) {
                Vector v = new Vector();
                v.add(rs.getString("madv"));
                v.add(rs.getString("tendv"));
                v.add(rs.getInt("dongia"));
                modelDichVu.addRow(v);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- HÀM 2: Load Bảng Chi Tiết Dịch Vụ (jTable1) ---
    // Cần Join bảng ctdichvu và dichvu để lấy tên và đơn giá
    // Sửa hàm này có thêm tham số String maHD
private void loadBangChiTiet(String maHD) {
    try (Connection conn = DBConnect.getConnection()) {
        if (conn == null) return;
        
        // Thêm điều kiện WHERE ct.mahd = ?
        String sql = "SELECT ct.mahd, ct.maph, dv.tendv, ct.soluong, dv.dongia, ct.thanhtien " +
                     "FROM ctdichvu ct " +
                     "JOIN dichvu dv ON ct.madv = dv.madv " +
                     "WHERE ct.mahd = ?"; // <--- QUAN TRỌNG
                     
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, maHD); // Truyền mã hóa đơn vào
        ResultSet rs = ps.executeQuery();
        
        modelChiTiet.setRowCount(0);
        while (rs.next()) {
            Vector v = new Vector();
            v.add(rs.getString("mahd"));
            v.add(rs.getString("maph"));
            v.add(rs.getString("tendv"));
            v.add(rs.getInt("soluong"));
            v.add(rs.getInt("dongia"));
            v.add(rs.getInt("thanhtien"));
            modelChiTiet.addRow(v);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton3 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jScrollPane6 = new javax.swing.JScrollPane();
        jTextPane4 = new javax.swing.JTextPane();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane7 = new javax.swing.JScrollPane();
        jTextPane5 = new javax.swing.JTextPane();
        jLabel3 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jComboBox2 = new javax.swing.JComboBox<>();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();
        jMenu3 = new javax.swing.JMenu();
        jMenu4 = new javax.swing.JMenu();
        jMenu5 = new javax.swing.JMenu();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jButton3.setText("Thanh Toán");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel2.setText("Mã Phòng");

        jLabel5.setText("Mã hóa đơn");

        jButton1.setText("Thêm");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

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
        jScrollPane1.setViewportView(jTable1);

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(jTable2);

        jScrollPane6.setViewportView(jTextPane4);

        jLabel6.setText("Mã dịch vụ");

        jScrollPane7.setViewportView(jTextPane5);

        jLabel3.setText("Số lượng");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane3.setViewportView(jTable3);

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
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton1)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jComboBox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(109, 109, 109)
                                .addComponent(jButton3))))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 415, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 339, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 233, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(43, 43, 43)
                                        .addComponent(jLabel2))
                                    .addComponent(jLabel5))
                                .addGap(24, 24, 24)
                                .addComponent(jLabel6)
                                .addGap(24, 24, 24)
                                .addComponent(jLabel3))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(33, 33, 33)
                                        .addComponent(jButton3)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(36, 36, 36)
                        .addComponent(jButton1)))
                .addGap(23, 23, 23)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jMenu3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu3MouseClicked
        // TODO add your handling code here:
        KhachHang mainForm = new KhachHang();
        mainForm.setLocationRelativeTo(null); // Đặt form giữa màn hình (Tùy chọn)
        mainForm.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jMenu3MouseClicked

    private void jMenu2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu2MouseClicked
        // TODO add your handling code here:
        Dichvu mainForm = new Dichvu();
                    mainForm.setLocationRelativeTo(null); // Đặt form giữa màn hình (Tùy chọn)
                    mainForm.setVisible(true);
                     this.dispose();
    }//GEN-LAST:event_jMenu2MouseClicked

    private void jMenu1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu1MouseClicked
        // TODO add your handling code here:
        Phong mainForm = new Phong();
                    mainForm.setLocationRelativeTo(null); // Đặt form giữa màn hình (Tùy chọn)
                    mainForm.setVisible(true);
                     this.dispose();
    }//GEN-LAST:event_jMenu1MouseClicked

    private void jMenu4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu4MouseClicked
        // TODO add your handling code here:
        DatPhong mainForm = new DatPhong();
                    mainForm.setLocationRelativeTo(null); // Đặt form giữa màn hình (Tùy chọn)
                    mainForm.setVisible(true);
                     this.dispose();
    }//GEN-LAST:event_jMenu4MouseClicked

    private void jMenu5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu5MouseClicked
        // TODO add your handling code here:
        HoaDon mainForm = new HoaDon();
                    mainForm.setLocationRelativeTo(null); // Đặt form giữa màn hình (Tùy chọn)
                    mainForm.setVisible(true);
                     this.dispose();
    }//GEN-LAST:event_jMenu5MouseClicked

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        if (jComboBox1.getSelectedItem() == null || jComboBox2.getSelectedItem() == null) {
             JOptionPane.showMessageDialog(this, "Chưa có dữ liệu Hợp đồng hoặc Phòng!");
             return;
        }
        
        String maHD = jComboBox1.getSelectedItem().toString(); // Lấy từ ComboBox Mã HD
        String maPh = jComboBox2.getSelectedItem().toString(); // Lấy từ ComboBox Mã Phòng
        String maDV = jTextPane4.getText().trim();             // Lấy từ ô text
        String slStr = jTextPane5.getText().trim();            // Lấy từ ô text số lượng

        // 2. Kiểm tra nhập liệu rỗng
        if (maDV.isEmpty() || slStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dịch vụ và nhập số lượng!");
            return;
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            int soLuong = Integer.parseInt(slStr); // Parse số lượng
            if (soLuong <= 0) {
                 JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0");
                 return;
            }

            conn = DBConnect.getConnection();
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL!");
                return;
            }

            // 3. Lấy đơn giá hiện tại của dịch vụ
            String sqlGia = "SELECT dongia FROM dichvu WHERE madv = ?";
            ps = conn.prepareStatement(sqlGia);
            ps.setString(1, maDV);
            rs = ps.executeQuery();

            int donGia = 0;
            if (rs.next()) {
                donGia = rs.getInt("dongia");
            } else {
                JOptionPane.showMessageDialog(this, "Mã dịch vụ không tồn tại!");
                return;
            }
            rs.close(); ps.close(); // Đóng tạm để dùng ps mới

            // 4. Tính thành tiền
            long thanhTien = (long) soLuong * donGia;

            // 5. Insert vào bảng ctdichvu
            // Lưu ý: Cấu trúc bảng ctdichvu trong SQL của bạn là: mahd, madv, maph, ... 
            // Tuy nhiên khóa ngoại (FK) tham chiếu đến ctdatphong(mahd, maph)
            
            String sqlInsert = "INSERT INTO ctdichvu(mahd, madv, maph, soluong, thanhtien) VALUES (?, ?, ?, ?, ?)";
            
            ps = conn.prepareStatement(sqlInsert);
            ps.setString(1, maHD);
            ps.setString(2, maDV);
            ps.setString(3, maPh);
            ps.setInt(4, soLuong);
            ps.setLong(5, thanhTien);

            int kq = ps.executeUpdate();
            if (kq > 0) {
                JOptionPane.showMessageDialog(this, "Thêm dịch vụ thành công!");
    loadBangChiTiet(maHD); // <--- Nhớ truyền maHD vào đây
    jTextPane5.setText("");
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên!");
        } catch (Exception e) {
            e.printStackTrace();
            // Xử lý các lỗi ràng buộc SQL thường gặp
            if (e.getMessage().contains("FOREIGN KEY")) {
                JOptionPane.showMessageDialog(this, "Lỗi: Mã Hợp Đồng và Mã Phòng này không khớp với nhau trong Chi Tiết Đặt Phòng!\n(Phòng này không thuộc hợp đồng này)");
            } else if (e.getMessage().contains("PRIMARY KEY")) {
                JOptionPane.showMessageDialog(this, "Lỗi: Dịch vụ này đã được thêm cho phòng này rồi!");
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi SQL: " + e.getMessage());
            }
        } finally {
            // Đóng kết nối
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (Exception ex) {}
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        JOptionPane.showMessageDialog(this, "Thanh toán thành công");
    }//GEN-LAST:event_jButton3ActionPerformed
    
    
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
        java.awt.EventQueue.invokeLater(() -> new HoaDon().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton3;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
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
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTextPane jTextPane4;
    private javax.swing.JTextPane jTextPane5;
    // End of variables declaration//GEN-END:variables
}
