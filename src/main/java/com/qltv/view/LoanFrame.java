package com.qltv.view;

import com.qltv.dao.LoanDAO;
import com.qltv.dao.ReaderDAO;
import com.qltv.model.Loan;
import com.qltv.model.Reader;
import com.qltv.util.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;
import java.util.List;

public class LoanFrame extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private LoanDAO loanDAO;
    private JComboBox<ReaderItem> cbDocGia;
    private JComboBox<EmployeeItem> cbNhanVien;
    private JSpinner spNgayHenTra;

    public LoanFrame() {
        setTitle("Quản lý Mượn/Trả Sách");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        loanDAO = new LoanDAO();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // --- TOP: Create Loan ---
        JPanel pnlCreate = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlCreate.setBorder(BorderFactory.createTitledBorder("Tạo Phiếu Mượn Mới"));

        pnlCreate.add(new JLabel("Độc Giả:"));
        cbDocGia = new JComboBox<>();
        loadReaders();
        pnlCreate.add(cbDocGia);

        pnlCreate.add(new JLabel("Nhân Viên:"));
        cbNhanVien = new JComboBox<>();
        loadEmployees();
        pnlCreate.add(cbNhanVien);

        pnlCreate.add(new JLabel("Hẹn Trả:"));
        spNgayHenTra = new JSpinner(new SpinnerDateModel());
        spNgayHenTra.setEditor(new JSpinner.DateEditor(spNgayHenTra, "yyyy-MM-dd"));
        pnlCreate.add(spNgayHenTra);

        JButton btnCreate = new JButton("Tạo Phiếu");
        btnCreate.addActionListener(e -> createLoan());
        pnlCreate.add(btnCreate);

        add(pnlCreate, BorderLayout.NORTH);

        // --- CENTER: List ---
        String[] cols = {"ID", "Độc Giả", "Nhân Viên", "Ngày Mượn", "Hẹn Trả"};
        tableModel = new DefaultTableModel(cols, 0) {
             @Override
             public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        
        // Double click to open details
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openDetails();
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- BOTTOM: Actions ---
        JPanel pnlAction = new JPanel();
        JButton btnDetails = new JButton("Xem Chi Tiết / Mượn-Trả Sách");
        btnDetails.addActionListener(e -> openDetails());
        pnlAction.add(btnDetails);
        
        JButton btnRefresh = new JButton("Làm mới");
        btnRefresh.addActionListener(e -> loadData());
        pnlAction.add(btnRefresh);

        add(pnlAction, BorderLayout.SOUTH);
    }

    private void loadReaders() {
        ReaderDAO readerDAO = new ReaderDAO();
        for (Reader r : readerDAO.getAllReaders()) {
            cbDocGia.addItem(new ReaderItem(r.getDocGiaId(), r.getHoTen()));
        }
    }

    private void loadEmployees() {
        com.qltv.dao.EmployeeDAO empDAO = new com.qltv.dao.EmployeeDAO();
        for (com.qltv.model.Employee e : empDAO.getAllEmployees()) {
            cbNhanVien.addItem(new EmployeeItem(e.getNhanVienId(), e.getHoTen()));
        }
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Loan> list = loanDAO.getAllLoans();
        for (Loan l : list) {
            tableModel.addRow(new Object[]{
                l.getPhieuMuonId(), l.getTenDocGia(), l.getTenNhanVien(), l.getNgayMuon(), l.getNgayHenTra()
            });
        }
    }

    private void createLoan() {
        ReaderItem ri = (ReaderItem) cbDocGia.getSelectedItem();
        EmployeeItem ei = (EmployeeItem) cbNhanVien.getSelectedItem();
        
        if (ri == null || ei == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Độc giả và Nhân viên!");
            return;
        }

        Loan l = new Loan();
        l.setDocGiaId(ri.id);
        l.setNhanVienId(ei.id); 
        l.setNgayMuon(new java.sql.Date(new Date().getTime()));
        
        Date due = (Date) spNgayHenTra.getValue();
        l.setNgayHenTra(new java.sql.Date(due.getTime()));

        int id = loanDAO.createLoan(l);
        if (id != -1) {
            JOptionPane.showMessageDialog(this, "Tạo phiếu thành công! ID: " + id);
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Tạo thất bại! Vui lòng kiểm tra lại kết nối hoặc dữ liệu.");
        }
    }

    private void openDetails() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Chọn một phiếu để xem!");
            return;
        }
        
        int loanId = (int) table.getValueAt(row, 0);
        String readerName = (String) table.getValueAt(row, 1);
        Date due = (Date) table.getValueAt(row, 4);
        
        new LoanDetailFrame(loanId, readerName, (java.sql.Date) due).setVisible(true);
    }

    // Helper class for ComboBox
    class ReaderItem {
        int id;
        String name;
        public ReaderItem(int id, String name) { this.id = id; this.name = name; }
        public String toString() { return name + " (" + id + ")"; }
    }
    
    class EmployeeItem {
        int id;
        String name;
        public EmployeeItem(int id, String name) { this.id = id; this.name = name; }
        public String toString() { return name + " (" + id + ")"; }
    }
}
