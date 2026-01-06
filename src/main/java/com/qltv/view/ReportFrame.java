package com.qltv.view;

import com.qltv.dao.ReaderDAO;
import com.qltv.dao.ReportDAO;
import com.qltv.model.Reader;
import com.qltv.model.ReportData;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Calendar;
import java.util.List;

public class ReportFrame extends JFrame {
    private JRadioButton radBorrowed, radOverdue, radReturned, radHistory;
    private JCheckBox chkTime, chkReader;
    private JComboBox<Integer> cbDay, cbMonth, cbYear;
    private JComboBox<ReaderItem> cbReader;
    private JTable table;
    private DefaultTableModel tableModel;
    private ReportDAO reportDAO;
    private JLabel lblStatus;

    public ReportFrame() {
        setTitle("Báo Cáo Thống Kê");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        reportDAO = new ReportDAO();
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // --- LEFT PANEL: Controls ---
        JPanel pnlLeft = new JPanel();
        pnlLeft.setLayout(new BoxLayout(pnlLeft, BoxLayout.Y_AXIS));
        pnlLeft.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnlLeft.setPreferredSize(new Dimension(250, 0));

        // Group 1: Report Type
        JPanel pnlType = new JPanel(new GridLayout(4, 1, 5, 5));
        pnlType.setBorder(BorderFactory.createTitledBorder("Loại Báo Cáo"));
        ButtonGroup bg = new ButtonGroup();
        radBorrowed = new JRadioButton("Sách Đang Mượn");
        radOverdue = new JRadioButton("Sách Trễ Hạn");
        radReturned = new JRadioButton("Sách Đã Trả");
        radHistory = new JRadioButton("Lịch Sử Mượn Trả");
        
        radBorrowed.setSelected(true); // Default

        bg.add(radBorrowed); bg.add(radOverdue); bg.add(radReturned); bg.add(radHistory);
        pnlType.add(radBorrowed); pnlType.add(radOverdue); pnlType.add(radReturned); pnlType.add(radHistory);
        pnlLeft.add(pnlType);
        pnlLeft.add(Box.createVerticalStrut(20));

        // Group 2: Time Filter
        JPanel pnlTime = new JPanel(new GridLayout(4, 2, 5, 5));
        pnlTime.setBorder(BorderFactory.createTitledBorder("Thời Gian"));
        chkTime = new JCheckBox("Lọc theo thời gian");
        
        cbDay = new JComboBox<>(); cbDay.addItem(null);
        for(int i=1; i<=31; i++) cbDay.addItem(i);
        
        cbMonth = new JComboBox<>(); cbMonth.addItem(null);
        for(int i=1; i<=12; i++) cbMonth.addItem(i);
        
        cbYear = new JComboBox<>(); cbYear.addItem(null);
        int year = Calendar.getInstance().get(Calendar.YEAR);
        for(int i=year; i>=2000; i--) cbYear.addItem(i);

        pnlTime.add(chkTime); pnlTime.add(new JLabel("")); // Spacer
        pnlTime.add(new JLabel("Ngày:")); pnlTime.add(cbDay);
        pnlTime.add(new JLabel("Tháng:")); pnlTime.add(cbMonth);
        pnlTime.add(new JLabel("Năm:")); pnlTime.add(cbYear);
        pnlLeft.add(pnlTime);
        pnlLeft.add(Box.createVerticalStrut(20));

        // Group 3: Reader Filter
        JPanel pnlReader = new JPanel(new GridLayout(2, 1, 5, 5));
        pnlReader.setBorder(BorderFactory.createTitledBorder("Độc Giả"));
        chkReader = new JCheckBox("Lọc theo độc giả");
        cbReader = new JComboBox<>();
        loadReaders();
        pnlReader.add(chkReader);
        pnlReader.add(cbReader);
        pnlLeft.add(pnlReader);
        
        pnlLeft.add(Box.createVerticalGlue());
        
        // Button Generate
        JButton btnGenerate = new JButton("THỐNG KÊ");
        btnGenerate.setFont(new Font("Arial", Font.BOLD, 14));
        btnGenerate.setBackground(Color.BLUE);
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnGenerate.addActionListener(e -> generateReport());
        pnlLeft.add(btnGenerate);

        add(pnlLeft, BorderLayout.WEST);

        // --- CENTER: Table ---
        tableModel = new DefaultTableModel();
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        lblStatus = new JLabel("Sẵn sàng");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        add(lblStatus, BorderLayout.SOUTH);
    }
    
    private void loadReaders() {
        ReaderDAO dao = new ReaderDAO();
        for(Reader r : dao.getAllReaders()) {
            cbReader.addItem(new ReaderItem(r.getDocGiaId(), r.getHoTen()));
        }
    }

    private void generateReport() {
        Integer d = chkTime.isSelected() ? (Integer) cbDay.getSelectedItem() : null;
        Integer m = chkTime.isSelected() ? (Integer) cbMonth.getSelectedItem() : null;
        Integer y = chkTime.isSelected() ? (Integer) cbYear.getSelectedItem() : null;
        
        Integer rId = null;
        if (chkReader.isSelected()) {
            ReaderItem item = (ReaderItem) cbReader.getSelectedItem();
            if (item != null) rId = item.id;
        }

        List<ReportData> list;
        tableModel.setColumnCount(0);
        tableModel.setRowCount(0);

        if (radBorrowed.isSelected()) {
            setColumns("ID Phiếu", "Độc Giả", "Sách", "Ngày Mượn", "Hẹn Trả");
            list = reportDAO.getBorrowedBooks(d, m, y, rId);
            for(ReportData r : list) {
                tableModel.addRow(new Object[]{r.getPhieuMuonId(), r.getTenDocGia(), r.getTenSach(), r.getNgayMuon(), r.getNgayHenTra()});
            }
        } else if (radOverdue.isSelected()) {
            setColumns("ID Phiếu", "Độc Giả", "Sách", "Ngày Mượn", "Hẹn Trả");
            list = reportDAO.getOverdueBooks(d, m, y, rId);
             for(ReportData r : list) {
                tableModel.addRow(new Object[]{r.getPhieuMuonId(), r.getTenDocGia(), r.getTenSach(), r.getNgayMuon(), r.getNgayHenTra()});
            }
        } else if (radReturned.isSelected()) {
            setColumns("ID Trả", "Độc Giả", "Sách", "Ngày Trả", "Trạng Thái", "Phạt");
            list = reportDAO.getReturnedBooks(d, m, y, rId);
             for(ReportData r : list) {
                tableModel.addRow(new Object[]{r.getPhieuTraId(), r.getTenDocGia(), r.getTenSach(), r.getNgayTra(), r.getTrangThai(), r.getTienPhat()});
            }
        } else {
             setColumns("ID Phiếu", "Độc Giả", "Sách", "Ngày Mượn", "Hẹn Trả", "Ngày Trả", "Trạng Thái");
             list = reportDAO.getLoanHistory(d, m, y, rId);
             for(ReportData r : list) {
                tableModel.addRow(new Object[]{r.getPhieuMuonId(), r.getTenDocGia(), r.getTenSach(), r.getNgayMuon(), r.getNgayHenTra(), r.getNgayTra(), r.getTrangThai()});
            }
        }
        
        lblStatus.setText("Tìm thấy " + list.size() + " kết quả.");
    }

    private void setColumns(String... cols) {
        for(String c : cols) tableModel.addColumn(c);
    }
    
    class ReaderItem {
        int id; String name;
        public ReaderItem(int id, String name) { this.id = id; this.name = name; }
        public String toString() { return name; }
    }
}
