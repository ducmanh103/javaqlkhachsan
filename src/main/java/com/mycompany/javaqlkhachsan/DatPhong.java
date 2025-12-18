/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.javaqlkhachsan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.logging.Level;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author LAPTOP
 */
public class DatPhong extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DatPhong.class.getName());

    /**
     * Creates new form Booking
     */
    public DatPhong() {
        initComponents();
        setLocationRelativeTo(null);
        jTable2.setDefaultEditor(Object.class, null);
        // Đặt tiêu đề cột cho 2 bảng
        setupTables();
        // Load dữ liệu lần đầu
        loadPhongTrongToTable();   // jTable2: phòng trống
        loadDatPhongToTable();     // jTable1: danh sách đặt phòng
    }

       // ================== HỖ TRỢ DB ==================

    // Kiểm tra mã hóa đơn đã tồn tại chưa
    private boolean isMaHdExists(String mahd) {
        String sql = "SELECT COUNT(*) FROM datphong WHERE mahd = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mahd);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this,
                    "Lỗi kiểm tra mã hóa đơn:\n" + ex.getMessage());
        }
        return false;
    }

    // Lấy giá phòng theo mã phòng
    private Integer getGiaPhong(String maph) {
        String sql = "SELECT giaph FROM phong WHERE maph = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maph);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("giaph");
                }
            }
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this,
                    "Lỗi lấy giá phòng:\n" + ex.getMessage());
        }
        return null;
    }

    // Kiểm tra phòng có bị trùng thời gian với hợp đồng khác không
    // ignoreMaHd: dùng cho khi SỬA để bỏ qua chính hóa đơn đó (truyền null khi THÊM mới)
    private boolean isPhongTrungThoiGian(String maph,
                                         java.util.Date ngayBd,
                                         java.util.Date ngayKt,
                                         String ignoreMaHd) {
        String sql =
                "SELECT COUNT(*) "
              + "FROM datphong d "
              + "JOIN ctdatphong c ON d.mahd = c.mahd "
              + "WHERE c.maph = ? "
              + "AND NOT (d.ngayketthuc <= ? OR d.ngaybatdau >= ?)";

        if (ignoreMaHd != null && !ignoreMaHd.isEmpty()) {
            sql += " AND d.mahd <> ?";
        }

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maph);
            ps.setDate(2, new Date(ngayBd.getTime()));
            ps.setDate(3, new Date(ngayKt.getTime()));

            if (ignoreMaHd != null && !ignoreMaHd.isEmpty()) {
                ps.setString(4, ignoreMaHd);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count > 0;
                }
            }
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this,
                    "Lỗi kiểm tra trùng thời gian phòng:\n" + ex.getMessage());
        }
        return false;
    }

    // Tính số ngày thuê = (ngayKetThuc - ngayBatDau)
    private int tinhSoNgay(java.util.Date bd, java.util.Date kt) {
        long diffMs = kt.getTime() - bd.getTime();
        long diffDays = diffMs / (1000L * 60 * 60 * 24);
        return (int) diffDays;
    }

    // ================== LOAD DỮ LIỆU LÊN BẢNG ==================

    private void setupTables() {
        // jTable1: danh sách đặt phòng
        jTable1.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "Mã HĐ", "Mã KH", "Mã phòng",
                    "Ngày bắt đầu", "Ngày kết thúc",
                    "Số ngày thuê", "Thành tiền"
                }
        ));

        // jTable2: danh sách phòng trống
        jTable2.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "Mã phòng", "Loại phòng",
                    "Diện tích", "Tình trạng", "Giá phòng"
                }
        ));
    }

    // Load các phòng đang "còn" vào jTable2 cho khách chọn
    private void loadPhongTrongToTable() {
        DefaultTableModel model = (DefaultTableModel) jTable2.getModel();
        model.setRowCount(0);

        String sql = "SELECT maph, loaiph, dientich, tinhtrang, giaph "
                   + "FROM phong WHERE tinhtrang = N'còn'";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = new Object[]{
                        rs.getString("maph"),
                        rs.getString("loaiph"),
                        rs.getFloat("dientich"),
                        rs.getString("tinhtrang"),
                        rs.getInt("giaph")
                };
                model.addRow(row);
            }
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this,
                    "Lỗi load phòng trống:\n" + ex.getMessage());
        }
    }

    // Load danh sách đặt phòng vào jTable1
    private void loadDatPhongToTable() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);

        String sql =
                "SELECT d.mahd, d.makh, c.maph, "
              + "d.ngaybatdau, d.ngayketthuc, "
              + "c.songaythue, c.thanhtoan "
              + "FROM datphong d "
              + "JOIN ctdatphong c ON d.mahd = c.mahd";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = new Object[]{
                        rs.getString("mahd"),
                        rs.getString("makh"),
                        rs.getString("maph"),
                        rs.getDate("ngaybatdau"),
                        rs.getDate("ngayketthuc"),
                        rs.getInt("songaythue"),
                        rs.getInt("thanhtoan")
                };
                model.addRow(row);
            }
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this,
                    "Lỗi load đặt phòng:\n" + ex.getMessage());
        }
    }

    // ================== THÊM / SỬA / XÓA ==================

    // THÊM
    private void themDatPhong() {
        String mahd = jTextPane3.getText().trim(); // Mã hóa đơn
        String makh = jTextPane1.getText().trim(); // Mã khách hàng
        String maph = jTextPane2.getText().trim(); // Mã phòng
        java.util.Date ngayBd = jDateChooser1.getDate();
        java.util.Date ngayKt = jDateChooser2.getDate();

        if (mahd.isEmpty() || makh.isEmpty() || maph.isEmpty()
                || ngayBd == null || ngayKt == null) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        if (!ngayKt.after(ngayBd)) {
            JOptionPane.showMessageDialog(this,
                    "Ngày kết thúc phải sau ngày bắt đầu!");
            return;
        }

        // Không cho trùng mã hóa đơn
        if (isMaHdExists(mahd)) {
            JOptionPane.showMessageDialog(this,
                    "Mã hóa đơn đã tồn tại, không được dùng chung!");
            return;
        }

        // Kiểm tra phòng trùng thời gian
        if (isPhongTrungThoiGian(maph, ngayBd, ngayKt, null)) {
            JOptionPane.showMessageDialog(this,
                    "Phòng này đã có người đặt trong khoảng thời gian này!");
            return;
        }

        Integer giaPhong = getGiaPhong(maph);
        if (giaPhong == null) {
            JOptionPane.showMessageDialog(this,
                    "Không tìm thấy giá phòng cho mã phòng: " + maph);
            return;
        }

        int soNgay = tinhSoNgay(ngayBd, ngayKt);
        if (soNgay <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Số ngày thuê phải > 0!");
            return;
        }

        int thanhTien = soNgay * giaPhong;

        String sqlInsertDatPhong =
                "INSERT INTO datphong (mahd, makh, ngaybatdau, ngayketthuc) "
              + "VALUES (?, ?, ?, ?)";
        String sqlInsertCtDatPhong =
                "INSERT INTO ctdatphong (mahd, maph, songaythue, thanhtoan) "
              + "VALUES (?, ?, ?, ?)";
        String sqlUpdatePhong =
                "UPDATE phong SET tinhtrang = N'hết' WHERE maph = ?";

        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(sqlInsertDatPhong);
                 PreparedStatement ps2 = conn.prepareStatement(sqlInsertCtDatPhong);
                 PreparedStatement ps3 = conn.prepareStatement(sqlUpdatePhong)) {

                // datphong
                ps1.setString(1, mahd);
                ps1.setString(2, makh);
                ps1.setDate(3, new Date(ngayBd.getTime()));
                ps1.setDate(4, new Date(ngayKt.getTime()));
                ps1.executeUpdate();

                // ctdatphong
                ps2.setString(1, mahd);
                ps2.setString(2, maph);
                ps2.setInt(3, soNgay);
                ps2.setInt(4, thanhTien);
                ps2.executeUpdate();

                // cập nhật phòng -> hết
                ps3.setString(1, maph);
                ps3.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this,
                        "Thêm đặt phòng thành công!");

                loadPhongTrongToTable();
                loadDatPhongToTable();
            } catch (SQLException ex) {
                conn.rollback();
                logger.log(Level.SEVERE, null, ex);
                JOptionPane.showMessageDialog(this,
                        "Lỗi khi thêm đặt phòng:\n" + ex.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            logger.log(Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this,
                    "Lỗi kết nối CSDL khi thêm:\n" + ex.getMessage());
        }
    }

    // SỬA
    private void suaDatPhong() {
        String mahd = jTextPane3.getText().trim();
        String makh = jTextPane1.getText().trim();
        String maph = jTextPane2.getText().trim();
        java.util.Date ngayBd = jDateChooser1.getDate();
        java.util.Date ngayKt = jDateChooser2.getDate();

        if (mahd.isEmpty() || makh.isEmpty() || maph.isEmpty()
                || ngayBd == null || ngayKt == null) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        if (!ngayKt.after(ngayBd)) {
            JOptionPane.showMessageDialog(this,
                    "Ngày kết thúc phải sau ngày bắt đầu!");
            return;
        }

        // Lấy mã phòng cũ
        String oldMaph = null;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT maph FROM ctdatphong WHERE mahd = ?")) {

            ps.setString(1, mahd);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    oldMaph = rs.getString(1);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi lấy phòng cũ:\n" + ex.getMessage());
            return;
        }

        if (oldMaph == null) {
            JOptionPane.showMessageDialog(this,
                    "Không tìm thấy chi tiết đặt phòng cho mã HĐ này!");
            return;
        }

        // Nếu đổi sang phòng khác -> kiểm tra trùng thời gian phòng mới
        if (!maph.equals(oldMaph)) {
            if (isPhongTrungThoiGian(maph, ngayBd, ngayKt, mahd)) {
                JOptionPane.showMessageDialog(this,
                        "Phòng mới đã có người đặt trong thời gian này!");
                return;
            }
        }

        Integer giaPhong = getGiaPhong(maph);
        if (giaPhong == null) {
            JOptionPane.showMessageDialog(this,
                    "Không tìm thấy giá phòng!");
            return;
        }

        int soNgay = tinhSoNgay(ngayBd, ngayKt);
        if (soNgay <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Số ngày phải > 0!");
            return;
        }

        int thanhTien = soNgay * giaPhong;

        String sqlHD =
                "UPDATE datphong SET makh = ?, ngaybatdau = ?, ngayketthuc = ? "
              + "WHERE mahd = ?";
        String sqlCT =
                "UPDATE ctdatphong SET maph = ?, songaythue = ?, thanhtoan = ? "
              + "WHERE mahd = ?";

        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);

            // cập nhật datphong
            try (PreparedStatement ps = conn.prepareStatement(sqlHD)) {
                ps.setString(1, makh);
                ps.setDate(2, new Date(ngayBd.getTime()));
                ps.setDate(3, new Date(ngayKt.getTime()));
                ps.setString(4, mahd);
                ps.executeUpdate();
            }

            // cập nhật chi tiết
            try (PreparedStatement ps = conn.prepareStatement(sqlCT)) {
                ps.setString(1, maph);
                ps.setInt(2, soNgay);
                ps.setInt(3, thanhTien);
                ps.setString(4, mahd);
                ps.executeUpdate();
            }

            // xử lý trạng thái phòng nếu đổi phòng
            if (!maph.equals(oldMaph)) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE phong SET tinhtrang = N'còn' WHERE maph = ?")) {
                    ps.setString(1, oldMaph);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE phong SET tinhtrang = N'hết' WHERE maph = ?")) {
                    ps.setString(1, maph);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "Sửa thông tin đặt phòng thành công!");

            loadPhongTrongToTable();
            loadDatPhongToTable();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi sửa đặt phòng:\n" + ex.getMessage());
        }
    }

    // XÓA
    private void xoaDatPhong() {
        String mahd = jTextPane3.getText().trim();
        if (mahd.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập Mã hóa đơn cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa hóa đơn " + mahd + " không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Lấy mã phòng từ chi tiết
        String maph = null;
        String sqlGetRoom = "SELECT maph FROM ctdatphong WHERE mahd = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlGetRoom)) {

            ps.setString(1, mahd);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    maph = rs.getString(1);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi lấy mã phòng:\n" + ex.getMessage());
            return;
        }

        String sqlDeleteCt = "DELETE FROM ctdatphong WHERE mahd = ?";
        String sqlDeleteHd = "DELETE FROM datphong WHERE mahd = ?";
        String sqlUpdatePhong =
                "UPDATE phong SET tinhtrang = N'còn' WHERE maph = ?";

        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);

            // Xóa chi tiết
            try (PreparedStatement ps1 = conn.prepareStatement(sqlDeleteCt)) {
                ps1.setString(1, mahd);
                ps1.executeUpdate();
            }

            // Xóa hóa đơn
            try (PreparedStatement ps2 = conn.prepareStatement(sqlDeleteHd)) {
                ps2.setString(1, mahd);
                ps2.executeUpdate();
            }

            // cập nhật phòng -> còn
            if (maph != null) {
                try (PreparedStatement ps3 = conn.prepareStatement(sqlUpdatePhong)) {
                    ps3.setString(1, maph);
                    ps3.executeUpdate();
                }
            }

            conn.commit();
            JOptionPane.showMessageDialog(this,
                    "Xóa đặt phòng thành công!");

            loadPhongTrongToTable();
            loadDatPhongToTable();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi xóa đặt phòng:\n" + ex.getMessage());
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

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTextPane1 = new javax.swing.JTextPane();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTextPane2 = new javax.swing.JTextPane();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTextPane3 = new javax.swing.JTextPane();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        jDateChooser2 = new com.toedter.calendar.JDateChooser();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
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
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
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
        jTable2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable2MouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(jTable2);

        jLabel1.setText("Mã Khách Hàng");

        jLabel2.setText("Mã Phòng");

        jLabel3.setText("Ngày bắt đầu");

        jLabel4.setText("Ngày kết thúc");

        jLabel5.setText("Mã hóa đơn");

        jScrollPane3.setViewportView(jTextPane1);

        jScrollPane4.setViewportView(jTextPane2);

        jScrollPane5.setViewportView(jTextPane3);

        jButton1.setText("Thêm");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Sửa");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("Xóa");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setText("Hóa đơn");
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

        jMenu2.setText("Dịch Vụ");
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
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 355, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 40, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jButton1)
                        .addGap(18, 18, 18)
                        .addComponent(jButton2)
                        .addGap(18, 18, 18)
                        .addComponent(jButton3)
                        .addGap(18, 18, 18)
                        .addComponent(jButton4)
                        .addContainerGap())
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 364, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(35, 35, 35))
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(jDateChooser2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(jDateChooser1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGap(125, 125, 125)))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(22, 22, 22)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(22, 22, 22)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(22, 22, 22)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addComponent(jDateChooser2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(22, 22, 22)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4))
                .addContainerGap(32, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
                                     
   
    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        HoaDon hd = new HoaDon();
        hd.setVisible(true);
        hd.setLocationRelativeTo(null);
        this.dispose(); // đóng form DatPhong
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        suaDatPhong();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        themDatPhong();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        xoaDatPhong();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jMenu1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu1MouseClicked
        Phong mainForm = new Phong();
        mainForm.setLocationRelativeTo(null);
        mainForm.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jMenu1MouseClicked

    private void jMenu2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu2MouseClicked
       Dichvu mainForm = new Dichvu();
        mainForm.setLocationRelativeTo(null);
        mainForm.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jMenu2MouseClicked

    private void jMenu3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu3MouseClicked
        KhachHang mainForm = new KhachHang();
        mainForm.setLocationRelativeTo(null);
        mainForm.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jMenu3MouseClicked

    private void jMenu4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu4MouseClicked
        DatPhong mainForm = new DatPhong();
        mainForm.setLocationRelativeTo(null);
        mainForm.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jMenu4MouseClicked

    private void jMenu5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jMenu5MouseClicked
        HoaDon mainForm = new HoaDon();
        mainForm.setLocationRelativeTo(null);
        mainForm.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jMenu5MouseClicked

    private void jTable2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable2MouseClicked
        int row = jTable2.getSelectedRow();
        if (row >= 0) {
            String maph = jTable2.getValueAt(row, 0).toString();
            jTextPane2.setText(maph);
        } 
    }//GEN-LAST:event_jTable2MouseClicked

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTable1MouseClicked
        int row = jTable1.getSelectedRow();
        if (row >= 0) {
            String mahd = jTable1.getValueAt(row, 0).toString();
            String makh = jTable1.getValueAt(row, 1).toString();
            String maph = jTable1.getValueAt(row, 2).toString();
            java.util.Date ngayBd = (java.util.Date) jTable1.getValueAt(row, 3);
            java.util.Date ngayKt = (java.util.Date) jTable1.getValueAt(row, 4);

            jTextPane3.setText(mahd);
            jTextPane1.setText(makh);
            jTextPane2.setText(maph);
            jDateChooser1.setDate(ngayBd);
            jDateChooser2.setDate(ngayKt);
        }
    }//GEN-LAST:event_jTable1MouseClicked
    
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
        java.awt.EventQueue.invokeLater(() -> new DatPhong().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private com.toedter.calendar.JDateChooser jDateChooser2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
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
    private javax.swing.JTable jTable2;
    private javax.swing.JTextPane jTextPane1;
    private javax.swing.JTextPane jTextPane2;
    private javax.swing.JTextPane jTextPane3;
    // End of variables declaration//GEN-END:variables
}
