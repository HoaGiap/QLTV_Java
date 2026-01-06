package com.qltv.view;

import com.qltv.dao.ReaderDAO;
import com.qltv.model.Reader;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ReaderFrame extends JFrame {
    private JTextField txtId, txtHoTen, txtDiaChi, txtSdt, txtEmail, txtTim;
    private JSpinner spNgayDK;
    private JTable table;
    private DefaultTableModel tableModel;
    private ReaderDAO readerDAO;

    public ReaderFrame() {
        setTitle("Quản lý Độc Giả");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        readerDAO = new ReaderDAO();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // --- TOP PANEL: Input Fields ---
        JPanel pnlInput = new JPanel(new GridLayout(3, 4, 10, 10));
        pnlInput.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        pnlInput.add(new JLabel("ID Độc Giả:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        pnlInput.add(txtId);

        pnlInput.add(new JLabel("Họ và Tên:"));
        txtHoTen = new JTextField();
        pnlInput.add(txtHoTen);

        pnlInput.add(new JLabel("Địa Chỉ:"));
        txtDiaChi = new JTextField();
        pnlInput.add(txtDiaChi);

        pnlInput.add(new JLabel("Số Điện Thoại:"));
        txtSdt = new JTextField();
        pnlInput.add(txtSdt);

        pnlInput.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        pnlInput.add(txtEmail);

        pnlInput.add(new JLabel("Ngày Đăng Ký:"));
        spNgayDK = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spNgayDK, "yyyy-MM-dd");
        spNgayDK.setEditor(dateEditor);
        spNgayDK.setValue(new Date()); // Default to today
        pnlInput.add(spNgayDK);

        // --- MIDDLE PANEL: Buttons & Search ---
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnAdd = new JButton("Thêm");
        JButton btnEdit = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnClear = new JButton("Làm mới");
        
        pnlActions.add(btnAdd);
        pnlActions.add(btnEdit);
        pnlActions.add(btnDelete);
        pnlActions.add(btnClear);

        txtTim = new JTextField(20);
        JButton btnSearch = new JButton("Tìm kiếm");
        pnlActions.add(new JLabel("        "));
        pnlActions.add(txtTim);
        pnlActions.add(btnSearch);

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.add(pnlInput, BorderLayout.CENTER);
        pnlTop.add(pnlActions, BorderLayout.SOUTH);
        add(pnlTop, BorderLayout.NORTH);

        // --- BOTTOM PANEL: Table ---
        String[] columns = {"ID", "Họ Tên", "Địa Chỉ", "SĐT", "Email", "Ngày ĐK"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(table.getValueAt(row, 0).toString());
                    txtHoTen.setText(table.getValueAt(row, 1).toString());
                    txtDiaChi.setText(table.getValueAt(row, 2).toString());
                    txtSdt.setText(table.getValueAt(row, 3).toString());
                    txtEmail.setText(table.getValueAt(row, 4).toString());
                    try {
                        // Parse date string back to Date object for Spinner
                        Date date = java.sql.Date.valueOf(table.getValueAt(row, 5).toString());
                        spNgayDK.setValue(date);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- EVENT HANDLERS ---
        btnAdd.addActionListener(e -> addReader());
        btnEdit.addActionListener(e -> updateReader());
        btnDelete.addActionListener(e -> deleteReader());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> searchReader());
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Reader> list = readerDAO.getAllReaders();
        for (Reader r : list) {
            tableModel.addRow(new Object[]{
                r.getDocGiaId(), r.getHoTen(), r.getDiaChi(), r.getSoDienThoai(), r.getEmail(), r.getNgayDangKy()
            });
        }
    }

    private Reader getModelFromForm() {
        if (txtHoTen.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập họ tên!");
            return null;
        }
        Reader r = new Reader();
        if (!txtId.getText().isEmpty()) r.setDocGiaId(Integer.parseInt(txtId.getText()));
        r.setHoTen(txtHoTen.getText());
        r.setDiaChi(txtDiaChi.getText());
        r.setSoDienThoai(txtSdt.getText());
        r.setEmail(txtEmail.getText());
        
        // Convert util.Date from Spinner to sql.Date
        Date utilDate = (Date) spNgayDK.getValue();
        r.setNgayDangKy(new java.sql.Date(utilDate.getTime()));
        
        return r;
    }

    private void addReader() {
        Reader r = getModelFromForm();
        if (r != null) {
            if (readerDAO.addReader(r)) {
                JOptionPane.showMessageDialog(this, "Thêm thành công!");
                loadData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm thất bại!");
            }
        }
    }

    private void updateReader() {
        Reader r = getModelFromForm();
        if (r != null) {
            if (readerDAO.updateReader(r)) {
                JOptionPane.showMessageDialog(this, "Sửa thành công!");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Sửa thất bại!");
            }
        }
    }

    private void deleteReader() {
        if (!txtId.getText().isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (readerDAO.deleteReader(Integer.parseInt(txtId.getText()))) {
                    JOptionPane.showMessageDialog(this, "Xóa thành công!");
                    loadData();
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa thất bại!");
                }
            }
        }
    }

    private void searchReader() {
        String key = txtTim.getText().trim();
        if (key.isEmpty()) {
            loadData();
            return;
        }
        tableModel.setRowCount(0);
        List<Reader> list = readerDAO.searchReaders(key);
        for (Reader r : list) {
            tableModel.addRow(new Object[]{
                r.getDocGiaId(), r.getHoTen(), r.getDiaChi(), r.getSoDienThoai(), r.getEmail(), r.getNgayDangKy()
            });
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtHoTen.setText("");
        txtDiaChi.setText("");
        txtSdt.setText("");
        txtEmail.setText("");
        spNgayDK.setValue(new Date());
    }
}
