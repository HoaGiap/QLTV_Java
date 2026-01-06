package com.qltv.view;

import com.qltv.util.DatabaseConnection;
import com.qltv.util.Session;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginFrame extends JFrame {

    private JTextField txtTaiKhoan;
    private JPasswordField txtMatKhau;
    private JCheckBox chkHienMatKhau;

    public LoginFrame() {
        setTitle("Đăng Nhập Hệ Thống");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initConfig();
    }

    private void initConfig() {
        JPanel panel = new JPanel();
        panel.setLayout(null); // Absolute positioning for simplicity matching WinForms logic
        
        JLabel lblUser = new JLabel("Tài khoản:");
        lblUser.setBounds(30, 30, 80, 25);
        panel.add(lblUser);

        txtTaiKhoan = new JTextField();
        txtTaiKhoan.setBounds(120, 30, 200, 25);
        panel.add(txtTaiKhoan);

        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setBounds(30, 70, 80, 25);
        panel.add(lblPass);

        txtMatKhau = new JPasswordField();
        txtMatKhau.setBounds(120, 70, 200, 25);
        panel.add(txtMatKhau);

        chkHienMatKhau = new JCheckBox("Hiện mật khẩu");
        chkHienMatKhau.setBounds(120, 100, 150, 25);
        chkHienMatKhau.addActionListener(e -> {
            if (chkHienMatKhau.isSelected()) {
                txtMatKhau.setEchoChar((char) 0);
            } else {
                txtMatKhau.setEchoChar('*');
            }
        });
        panel.add(chkHienMatKhau);

        JButton btnLogin = new JButton("Đăng nhập");
        btnLogin.setBounds(50, 150, 120, 30);
        btnLogin.addActionListener(this::handleLogin);
        panel.add(btnLogin);

        JButton btnExit = new JButton("Thoát");
        btnExit.setBounds(200, 150, 120, 30);
        btnExit.addActionListener(e -> System.exit(0));
        panel.add(btnExit);

        add(panel);
    }

    private void handleLogin(ActionEvent e) {
        String taiKhoan = txtTaiKhoan.getText().trim();
        String matKhau = new String(txtMatKhau.getPassword());

        if (taiKhoan.isEmpty() || matKhau.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin đăng nhập!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT MATKHAU, VAITRO FROM NHANVIEN WHERE TAIKHOAN = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, taiKhoan);
            
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String storedPass = rs.getString("MATKHAU");
                String vaiTro = rs.getString("VAITRO");

                if (storedPass.equals(matKhau)) { // Plaintext password check matching C#
                    Session.vaiTroNhanVien = vaiTro;
                    JOptionPane.showMessageDialog(this, "Đăng nhập thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    
                    this.dispose();
                    new MainFrame().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Mật khẩu không đúng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Tài khoản không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi kết nối cơ sở dữ liệu:\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}
