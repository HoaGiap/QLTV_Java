package com.qltv.view;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Quản Lý Thư Viện - Trang Chủ");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        
        initConfig();
    }

    private void initConfig() {
        // Menu Bar
        JMenuBar menuBar = new JMenuBar();
        
        JMenu menuSystem = new JMenu("Hệ thống");
        JMenuItem itemLogout = new JMenuItem("Đăng xuất");
        itemLogout.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });
        JMenuItem itemExit = new JMenuItem("Thoát");
        itemExit.addActionListener(e -> System.exit(0));
        menuSystem.add(itemLogout);
        menuSystem.add(itemExit);

        JMenu menuManage = new JMenu("Quản lý");
        JMenuItem itemBooks = new JMenuItem("Quản lý Sách");
        itemBooks.addActionListener(e -> new BookFrame().setVisible(true));
        JMenuItem itemReads = new JMenuItem("Quản lý Độc giả");
        itemReads.addActionListener(e -> new ReaderFrame().setVisible(true));
        
        JMenuItem itemLoans = new JMenuItem("Quản lý Mượn/Trả");
        itemLoans.addActionListener(e -> new LoanFrame().setVisible(true));

        JMenuItem itemReport = new JMenuItem("Báo cáo thống kê");
        itemReport.addActionListener(e -> new ReportFrame().setVisible(true));

        JMenuItem itemEmp = new JMenuItem("Quản lý Nhân Viên");
        itemEmp.addActionListener(e -> new EmployeeFrame().setVisible(true));

        menuManage.add(itemBooks);
        menuManage.add(itemReads);
        menuManage.add(itemLoans);
        menuManage.add(itemEmp);
        menuManage.add(itemReport);

        menuBar.add(menuSystem);
        menuBar.add(menuManage);

        setJMenuBar(menuBar);

        // Main Content
        JLabel welcomeLabel = new JLabel("Chào mừng đến với hệ thống Quản Lý Thư Viện", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        add(welcomeLabel, BorderLayout.CENTER);
    }
}
