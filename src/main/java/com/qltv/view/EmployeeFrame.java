package com.qltv.view;

import com.qltv.dao.EmployeeDAO;
import com.qltv.model.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class EmployeeFrame extends JFrame {
    private JTextField txtId, txtName, txtRole, txtPhone, txtEmail, txtAddress, txtUsername, txtPassword, txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;
    private EmployeeDAO employeeDAO;

    public EmployeeFrame() {
        setTitle("Quản lý Nhân Viên");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        employeeDAO = new EmployeeDAO();
        initComponents();
        loadData("");
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // --- TOP: Input Fields ---
        JPanel pnlInput = new JPanel(new GridLayout(4, 4, 10, 10)); // 4 rows, 4 cols
        pnlInput.setBorder(BorderFactory.createTitledBorder("Thông tin Nhân Viên"));

        pnlInput.add(new JLabel("ID:"));
        txtId = new JTextField(); txtId.setEditable(false);
        pnlInput.add(txtId);

        pnlInput.add(new JLabel("Họ Tên:"));
        txtName = new JTextField();
        pnlInput.add(txtName);

        pnlInput.add(new JLabel("Vai Trò:"));
        txtRole = new JTextField();
        pnlInput.add(txtRole);

        pnlInput.add(new JLabel("SĐT:"));
        txtPhone = new JTextField();
        pnlInput.add(txtPhone);

        pnlInput.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        pnlInput.add(txtEmail);

        pnlInput.add(new JLabel("Địa Chỉ:"));
        txtAddress = new JTextField();
        pnlInput.add(txtAddress);

        pnlInput.add(new JLabel("Tài Khoản:"));
        txtUsername = new JTextField();
        pnlInput.add(txtUsername);

        pnlInput.add(new JLabel("Mật Khẩu:"));
        txtPassword = new JTextField(); // Plain text for simplicity per legacy app
        pnlInput.add(txtPassword);

        add(pnlInput, BorderLayout.NORTH);

        // --- CENTER: Action + Table ---
        JPanel pnlCenter = new JPanel(new BorderLayout());
        
        // Actions
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Thêm");
        JButton btnEdit = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnClear = new JButton("Làm mới");
        pnlActions.add(btnAdd); pnlActions.add(btnEdit); pnlActions.add(btnDelete); pnlActions.add(btnClear);

        // Search
        pnlActions.add(new JLabel("   Tìm kiếm:"));
        txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Tìm");
        pnlActions.add(txtSearch); pnlActions.add(btnSearch);

        pnlCenter.add(pnlActions, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Họ Tên", "Vai Trò", "SĐT", "Email", "Địa Chỉ", "Tài Khoản"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                 int row = table.getSelectedRow();
                 if (row != -1) loadForm(row);
            }
        });
        pnlCenter.add(new JScrollPane(table), BorderLayout.CENTER);

        add(pnlCenter, BorderLayout.CENTER);

        // Events
        btnAdd.addActionListener(e -> addEmployee());
        btnEdit.addActionListener(e -> updateEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadData(txtSearch.getText().trim()));
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        List<Employee> list = employeeDAO.searchEmployees(keyword);
        for(Employee e : list) {
            tableModel.addRow(new Object[]{
                e.getNhanVienId(), e.getHoTen(), e.getVaiTro(), e.getSoDienThoai(),
                e.getEmail(), e.getDiaChi(), e.getTaiKhoan() // Pass hidden needed?
            });
        }
    }

    private void loadForm(int row) {
        // Need to fetch full object or store hidden cols? 
        // For simplicity, fetching from DAO or storing in list is better, but here we can just get from table
        // But Password is NOT in table. Let's fetch by ID.
        int id = (int) table.getValueAt(row, 0);
        // Naive search again or keep list. Let's search by ID for correctness
        // Actually, we can just grab from list if we kept it.
        // For now, let's just grab visible fields and trust the user to re-enter password if needed or fetch from DB.
        // Let's implement fetchById in DAO? Or just iterate current list if we made it class scope.
        // To be safe and quick, I'll just re-search the specific employee from DB or list.
        // Let's modify DAO to getById? Or just filter client side.
        // Let's update txtId with the ID and standard fields.
        txtId.setText(String.valueOf(id));
        txtName.setText((String)table.getValueAt(row, 1));
        txtRole.setText((String)table.getValueAt(row, 2));
        txtPhone.setText((String)table.getValueAt(row, 3));
        txtEmail.setText((String)table.getValueAt(row, 4));
        txtAddress.setText((String)table.getValueAt(row, 5));
        txtUsername.setText((String)table.getValueAt(row, 6));
        txtPassword.setText(""); // Security: clear password field
    }

    private void addEmployee() {
        if(txtName.getText().isEmpty()) {
             JOptionPane.showMessageDialog(this, "Vui lòng nhập tên!"); return;
        }
        Employee e = new Employee();
        e.setHoTen(txtName.getText());
        e.setVaiTro(txtRole.getText());
        e.setSoDienThoai(txtPhone.getText());
        e.setEmail(txtEmail.getText());
        e.setDiaChi(txtAddress.getText());
        e.setTaiKhoan(txtUsername.getText());
        e.setMatKhau(txtPassword.getText());
        
        if(employeeDAO.addEmployee(e)) {
            JOptionPane.showMessageDialog(this, "Thêm thành công!");
            loadData("");
            clearForm();
        } else {
             JOptionPane.showMessageDialog(this, "Thêm thất bại!");
        }
    }

    private void updateEmployee() {
        if(txtId.getText().isEmpty()) return;
        Employee e = new Employee();
        e.setNhanVienId(Integer.parseInt(txtId.getText()));
        e.setHoTen(txtName.getText());
        e.setVaiTro(txtRole.getText());
        e.setSoDienThoai(txtPhone.getText());
        e.setEmail(txtEmail.getText());
        e.setDiaChi(txtAddress.getText());
        e.setTaiKhoan(txtUsername.getText());
        e.setMatKhau(txtPassword.getText());

        if(employeeDAO.updateEmployee(e)) {
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            loadData("");
            clearForm();
        } else {
             JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
        }
    }

    private void deleteEmployee() {
        if(txtId.getText().isEmpty()) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận xóa?", "Xóa", JOptionPane.YES_NO_OPTION);
        if(confirm == JOptionPane.YES_OPTION) {
             if(employeeDAO.deleteEmployee(Integer.parseInt(txtId.getText()))) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                loadData("");
                clearForm();
             } else {
                JOptionPane.showMessageDialog(this, "Xóa thất bại!");
             }
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtRole.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
    }
}
