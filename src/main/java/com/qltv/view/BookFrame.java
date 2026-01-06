package com.qltv.view;

import com.qltv.dao.BookDAO;
import com.qltv.model.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class BookFrame extends JFrame {
    private JTextField txtId, txtTenSach, txtTacGia, txtIsbn, txtNam, txtTim;
    private JComboBox<String> cbTheLoai, cbNXB;
    private JSpinner spSoLuong;
    private JTable table;
    private DefaultTableModel tableModel;
    private BookDAO bookDAO;

    public BookFrame() {
        setTitle("Quản lý Sách");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        bookDAO = new BookDAO();
        initComponents();
        loadData();
        loadCombos();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // --- TOP PANEL: Input Fields ---
        JPanel pnlInput = new JPanel(new GridLayout(4, 4, 10, 10)); // Grid layout for fields
        pnlInput.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        pnlInput.add(new JLabel("ID Sách (Auto):"));
        txtId = new JTextField();
        txtId.setEditable(false);
        pnlInput.add(txtId);

        pnlInput.add(new JLabel("Tên Sách:"));
        txtTenSach = new JTextField();
        pnlInput.add(txtTenSach);

        pnlInput.add(new JLabel("Tác Giả:"));
        txtTacGia = new JTextField();
        pnlInput.add(txtTacGia);

        pnlInput.add(new JLabel("Nhà Xuất Bản:"));
        cbNXB = new JComboBox<>();
        cbNXB.setEditable(true); // Allow typing new values
        pnlInput.add(cbNXB);

        pnlInput.add(new JLabel("Thể Loại:"));
        cbTheLoai = new JComboBox<>();
        cbTheLoai.setEditable(true); // Allow typing new values
        pnlInput.add(cbTheLoai);

        pnlInput.add(new JLabel("ISBN:"));
        txtIsbn = new JTextField();
        pnlInput.add(txtIsbn);

        pnlInput.add(new JLabel("Năm XB:"));
        txtNam = new JTextField();
        pnlInput.add(txtNam);

        pnlInput.add(new JLabel("Số Lượng:"));
        spSoLuong = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        pnlInput.add(spSoLuong);

        // --- MIDDLE PANEL: Buttons & Search ---
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton btnAdd = new JButton("Thêm");
        JButton btnEdit = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnClear = new JButton("Làm mới");

        btnAdd.setIcon(UIManager.getIcon("FileView.fileIcon")); // Placeholder icon
        
        pnlActions.add(btnAdd);
        pnlActions.add(btnEdit);
        pnlActions.add(btnDelete);
        pnlActions.add(btnClear);

        txtTim = new JTextField(20);
        JButton btnSearch = new JButton("Tìm kiếm");
        pnlActions.add(new JLabel("        ")); // Spacer
        pnlActions.add(txtTim);
        pnlActions.add(btnSearch);

        // Combine Input and Actions
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.add(pnlInput, BorderLayout.CENTER);
        pnlTop.add(pnlActions, BorderLayout.SOUTH);
        add(pnlTop, BorderLayout.NORTH);

        // --- BOTTOM PANEL: Table ---
        String[] columns = {"ID", "Tên Sách", "Tác Giả", "NXB", "Thể Loại", "ISBN", "Năm", "Số Lượng"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        
        // Selection Event
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(table.getValueAt(row, 0).toString());
                    txtTenSach.setText(table.getValueAt(row, 1).toString());
                    txtTacGia.setText(table.getValueAt(row, 2).toString());
                    cbNXB.setSelectedItem(table.getValueAt(row, 3).toString());
                    cbTheLoai.setSelectedItem(table.getValueAt(row, 4).toString());
                    txtIsbn.setText(table.getValueAt(row, 5).toString());
                    txtNam.setText(table.getValueAt(row, 6).toString());
                    spSoLuong.setValue(Integer.parseInt(table.getValueAt(row, 7).toString()));
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- EVENT HANDLERS ---
        btnAdd.addActionListener(e -> addBook());
        btnEdit.addActionListener(e -> updateBook());
        btnDelete.addActionListener(e -> deleteBook());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> searchBook());
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Book> list = bookDAO.getAllBooks();
        for (Book b : list) {
            tableModel.addRow(new Object[]{
                b.getSachId(), b.getTenSach(), b.getTenTacGia(), b.getTenNhaXuatBan(),
                b.getTenTheLoai(), b.getIsbn(), b.getNamXuatBan(), b.getSoLuong()
            });
        }
    }

    private void loadCombos() {
        cbTheLoai.removeAllItems();
        cbNXB.removeAllItems();
        
        for (String s : bookDAO.getAllCategories()) cbTheLoai.addItem(s);
        for (String s : bookDAO.getAllPublishers()) cbNXB.addItem(s);
    }

    private Book getModelFromForm() {
        try {
            Book b = new Book();
            if (!txtId.getText().isEmpty()) b.setSachId(Integer.parseInt(txtId.getText()));
            b.setTenSach(txtTenSach.getText());
            b.setTenTacGia(txtTacGia.getText());
            
            // Handle Type and Publisher (Combo box or Text input)
            b.setTenNhaXuatBan(cbNXB.getSelectedItem() != null ? cbNXB.getSelectedItem().toString() : "");
            b.setTenTheLoai(cbTheLoai.getSelectedItem() != null ? cbTheLoai.getSelectedItem().toString() : "");
            
            b.setIsbn(txtIsbn.getText());
            b.setNamXuatBan(Integer.parseInt(txtNam.getText()));
            b.setSoLuong((Integer) spSoLuong.getValue());
            return b;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Dữ liệu nhập không hợp lệ: " + e.getMessage());
            return null;
        }
    }

    private void addBook() {
        Book b = getModelFromForm();
        if (b != null) {
            if (bookDAO.addBook(b)) {
                JOptionPane.showMessageDialog(this, "Thêm thành công!");
                loadData();
                loadCombos(); // Refresh combos in case new NXB/Category was added
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm thất bại!");
            }
        }
    }

    private void updateBook() {
        Book b = getModelFromForm();
        if (b != null) {
            if (bookDAO.updateBook(b)) {
                JOptionPane.showMessageDialog(this, "Sửa thành công!");
                loadData();
                loadCombos();
            } else {
                JOptionPane.showMessageDialog(this, "Sửa thất bại!");
            }
        }
    }

    private void deleteBook() {
        if (!txtId.getText().isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (bookDAO.deleteBook(Integer.parseInt(txtId.getText()))) {
                    JOptionPane.showMessageDialog(this, "Xóa thành công!");
                    loadData();
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa thất bại!");
                }
            }
        }
    }

    private void searchBook() {
        String key = txtTim.getText().trim();
        if (key.isEmpty()) {
            loadData();
            return;
        }
        
        tableModel.setRowCount(0);
        List<Book> list = bookDAO.searchBooks(key);
        for (Book b : list) {
            tableModel.addRow(new Object[]{
                b.getSachId(), b.getTenSach(), b.getTenTacGia(), b.getTenNhaXuatBan(),
                b.getTenTheLoai(), b.getIsbn(), b.getNamXuatBan(), b.getSoLuong()
            });
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtTenSach.setText("");
        txtTacGia.setText("");
        txtIsbn.setText("");
        txtNam.setText("");
        spSoLuong.setValue(0);
        cbNXB.setSelectedIndex(-1);
        cbTheLoai.setSelectedIndex(-1);
    }
}
