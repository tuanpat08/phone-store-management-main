package view;

import dao.CustomerDAO;
import model.Customer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtName;
    private JTextField txtPhone;
    private JTextField txtAddress;
    private JTextField txtSearch;

    private CustomerDAO dao = new CustomerDAO();

    public CustomerPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout());

        JLabel title = new JLabel("DANH SÁCH KHÁCH HÀNG");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        txtSearch = new JTextField(18);
        JButton btnSearch = new JButton("Tìm");
        JButton btnReload = new JButton("Làm mới");

        searchPanel.add(new JLabel("Tìm SĐT/Tên:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnReload);

        top.add(title, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Tên", "SĐT", "Địa chỉ"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtName = new JTextField(20);
        txtPhone = new JTextField(20);
        txtAddress = new JTextField(30);

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Tên:"), gbc);

        gbc.gridx = 1;
        form.add(txtName, gbc);

        gbc.gridx = 2;
        form.add(new JLabel("SĐT:"), gbc);

        gbc.gridx = 3;
        form.add(txtPhone, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Địa chỉ:"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 3;
        form.add(txtAddress, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));

        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnClear = new JButton("Clear");

        styleButton(btnAdd, new Color(76, 175, 80));
        styleButton(btnUpdate, new Color(33, 150, 243));
        styleButton(btnDelete, new Color(244, 67, 54));
        styleButton(btnClear, new Color(100, 100, 100));

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        form.add(btnPanel, gbc);

        add(form, BorderLayout.SOUTH);

        loadData();

        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnClear.addActionListener(e -> clearForm());

        btnReload.addActionListener(e -> {
            txtSearch.setText("");
            loadData();
        });

        btnSearch.addActionListener(e -> searchCustomer());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });
    }

    public void loadData() {
        model.setRowCount(0);

        List<Customer> list = dao.getAll();

        for (Customer c : list) {
            model.addRow(new Object[]{
                c.getId(),
                safe(c.getName()),
                safe(c.getPhone()),
                safe(c.getAddress())
            });
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();

        if (row == -1) {
            return;
        }

        txtName.setText(getSafeValue(row, 1));
        txtPhone.setText(getSafeValue(row, 2));
        txtAddress.setText(getSafeValue(row, 3));
    }

    private String getSafeValue(int row, int col) {
        Object value = model.getValueAt(row, col);
        return value == null ? "" : value.toString();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void addCustomer() {
        if (!validateForm()) {
            return;
        }

        Customer c = new Customer(
            0,
            txtName.getText().trim(),
            txtPhone.getText().trim(),
            txtAddress.getText().trim()
        );

        dao.insert(c);

        JOptionPane.showMessageDialog(this, "Thêm khách hàng thành công!");

        clearForm();
        loadData();
    }

    private void updateCustomer() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng cần sửa!");
            return;
        }

        if (!validateForm()) {
            return;
        }

        int id = Integer.parseInt(getSafeValue(row, 0));

        Customer c = new Customer(
            id,
            txtName.getText().trim(),
            txtPhone.getText().trim(),
            txtAddress.getText().trim()
        );

        dao.update(c);

        JOptionPane.showMessageDialog(this, "Sửa khách hàng thành công!");

        clearForm();
        loadData();
    }

    private void deleteCustomer() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn xóa khách hàng này?",
            "Xác nhận",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int id = Integer.parseInt(getSafeValue(row, 0));

        dao.delete(id);

        JOptionPane.showMessageDialog(this, "Xóa khách hàng thành công!");

        clearForm();
        loadData();
    }

    private void searchCustomer() {
        String keyword = txtSearch.getText().trim().toLowerCase();

        model.setRowCount(0);

        List<Customer> list = dao.getAll();

        for (Customer c : list) {
            String name = safe(c.getName());
            String phone = safe(c.getPhone());
            String address = safe(c.getAddress());

            if (name.toLowerCase().contains(keyword)
                    || phone.toLowerCase().contains(keyword)
                    || address.toLowerCase().contains(keyword)) {

                model.addRow(new Object[]{
                    c.getId(),
                    name,
                    phone,
                    address
                });
            }
        }
    }

    private boolean validateForm() {
        if (txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên khách hàng không được để trống!");
            return false;
        }

        if (txtPhone.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Số điện thoại không được để trống!");
            return false;
        }

        return true;
    }

    private void clearForm() {
        txtName.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        table.clearSelection();
    }

    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}