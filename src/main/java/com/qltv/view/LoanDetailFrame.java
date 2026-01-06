package com.qltv.view;

import com.qltv.dao.BookDAO;
import com.qltv.dao.LoanDAO;
import com.qltv.model.Book;
import com.qltv.model.LoanDetail;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.Date;
import java.util.List;

public class LoanDetailFrame extends JFrame {
    private int loanId;
    private String readerName;
    private java.sql.Date dueDate;
    
    private JTable table;
    private DefaultTableModel tableModel;
    private LoanDAO loanDAO;
    private JTextField txtSearchBook;

    public LoanDetailFrame(int loanId, String readerName, java.sql.Date dueDate) {
        this.loanId = loanId;
        this.readerName = readerName;
        this.dueDate = dueDate;
        this.loanDAO = new LoanDAO();

        setTitle("Chi Tiết Phiếu Mượn #" + loanId + " - " + readerName);
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadDetails();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Header
        JLabel lblInfo = new JLabel("Độc giả: " + readerName + " | Hẹn trả: " + dueDate);
        lblInfo.setFont(new Font("Arial", Font.BOLD, 14));
        lblInfo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(lblInfo, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID CT", "ID Sách", "Tên Sách", "Trạng Thái", "Ngày Trả", "Phạt"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Actions
        JPanel pnlBottom = new JPanel(new GridLayout(2, 1));
        
        // 1. Add Book Panel
        JPanel pnlAdd = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlAdd.setBorder(BorderFactory.createTitledBorder("Mượn Sách (Thêm Sách vào Phiếu)"));
        txtSearchBook = new JTextField(15);
        JButton btnSearch = new JButton("Tìm Sách");
        JComboBox<BookItem> cbBooks = new JComboBox<>();
        JButton btnAdd = new JButton("Thêm Sách");

        // Logic search book
        btnSearch.addActionListener(e -> {
            cbBooks.removeAllItems();
            String keyword = txtSearchBook.getText().trim();
            if (keyword.isEmpty()) {
                 JOptionPane.showMessageDialog(this, "Vui lòng nhập từ khóa để tìm!");
                 return;
            }
            
            BookDAO bd = new BookDAO();
            List<Book> foundBooks = bd.searchBooks(keyword);
            
            if (foundBooks.isEmpty()) {
                 JOptionPane.showMessageDialog(this, "Không tìm thấy sách nào khớp với từ khóa: " + keyword);
            } else {
                for(Book b : foundBooks) {
                    cbBooks.addItem(new BookItem(b.getSachId(), b.getTenSach()));
                }
                cbBooks.showPopup(); // Auto open dropdown
                JOptionPane.showMessageDialog(this, "Tìm thấy " + foundBooks.size() + " sách. Vui lòng chọn từ danh sách bên cạnh.");
            }
        });

        btnAdd.addActionListener(e -> {
            BookItem bi = (BookItem) cbBooks.getSelectedItem();
            if (bi != null) {
               String result = loanDAO.addBookToLoan(loanId, bi.id);
               if ("SUCCESS".equals(result)) {
                   JOptionPane.showMessageDialog(this, "Đã thêm sách!");
                   loadDetails();
               } else {
                   JOptionPane.showMessageDialog(this, result);
               }
            }
        });

        pnlAdd.add(new JLabel("Tên/Mã Sách:"));
        pnlAdd.add(txtSearchBook);
        pnlAdd.add(btnSearch);
        pnlAdd.add(cbBooks);
        pnlAdd.add(btnAdd);

        // 2. Return Book Panel
        JPanel pnlReturn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlReturn.setBorder(BorderFactory.createTitledBorder("Trả Sách (Chọn dòng ở trên)"));
        JButton btnReturn = new JButton("TRẢ SÁCH NÀY");
        btnReturn.setBackground(Color.ORANGE);
        
        btnReturn.addActionListener(e -> returnBook());
        pnlReturn.add(btnReturn);

        pnlBottom.add(pnlAdd);
        pnlBottom.add(pnlReturn);
        
        add(pnlBottom, BorderLayout.SOUTH);
    }

    private void loadDetails() {
        tableModel.setRowCount(0);
        List<LoanDetail> list = loanDAO.getLoanDetails(loanId);
        for (LoanDetail ld : list) {
            tableModel.addRow(new Object[]{
                ld.getCtPhieuMuonId(), ld.getSachId(), ld.getTenSach(),
                ld.getTinhTrang(), ld.getNgayTra(), ld.getTienPhat()
            });
        }
    }

    private void returnBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sách để trả!");
            return;
        }

        String status = (String) table.getValueAt(row, 3);
        if (!"Đang mượn".equals(status)) {
            JOptionPane.showMessageDialog(this, "Sách này đã trả rồi!");
            return;
        }

        int ctId = (int) table.getValueAt(row, 0);
        int bookId = (int) table.getValueAt(row, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận trả sách?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Date today = new Date();
            String res = loanDAO.returnBook(ctId, bookId, new java.sql.Date(today.getTime()), dueDate);
            if ("SUCCESS".equals(res)) {
                JOptionPane.showMessageDialog(this, "Trả sách thành công!");
                loadDetails();
            } else {
                JOptionPane.showMessageDialog(this, res);
            }
        }
    }

    class BookItem {
        int id; String name;
        public BookItem(int id, String name) { this.id = id; this.name = name; }
        public String toString() { return name + " (" + id + ")"; }
    }
}
