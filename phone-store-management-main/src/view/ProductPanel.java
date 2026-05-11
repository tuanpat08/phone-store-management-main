package view;

import dao.ProductDAO;
import model.Product;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

public class ProductPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtName;
    private JTextField txtBrand;
    private JTextField txtImportPrice;
    private JTextField txtSellPrice;
    private JTextField txtQuantity;
    private JTextField txtSearch;

    private DecimalFormat formatter = new DecimalFormat("#,###");

    private OrderPanel orderPanel;

    public ProductPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnClear = new JButton("Clear");

        styleButton(btnAdd, new Color(76, 175, 80));
        styleButton(btnUpdate, new Color(33, 150, 243));
        styleButton(btnDelete, new Color(244, 67, 54));
        styleButton(btnClear, new Color(100, 100, 100));

        left.add(btnAdd);
        left.add(btnUpdate);
        left.add(btnDelete);
        left.add(btnClear);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        txtSearch = new JTextField(18);

        JButton btnSearch = new JButton("Tìm");
        JButton btnReset = new JButton("Làm mới");

        right.add(new JLabel("Tìm:"));
        right.add(txtSearch);
        right.add(btnSearch);
        right.add(btnReset);

        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"ID", "Tên", "Hãng", "Giá nhập", "Giá bán", "SL"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));

        txtName = new JTextField();
        txtBrand = new JTextField();
        txtImportPrice = new JTextField();
        txtSellPrice = new JTextField();
        txtQuantity = new JTextField();

        form.add(new JLabel("Tên:"));
        form.add(txtName);

        form.add(new JLabel("Hãng:"));
        form.add(txtBrand);

        form.add(new JLabel("Giá nhập:"));
        form.add(txtImportPrice);

        form.add(new JLabel("Giá bán:"));
        form.add(txtSellPrice);

        form.add(new JLabel("Số lượng:"));
        form.add(txtQuantity);

        add(form, BorderLayout.SOUTH);

        loadData();

        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e -> clearForm());

        btnSearch.addActionListener(e -> searchProduct());

        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            loadData();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });
    }

    public void setOrderPanel(OrderPanel orderPanel) {
        this.orderPanel = orderPanel;
    }

    public void loadData() {
        model.setRowCount(0);

        List<Product> list = new ProductDAO().getAllProducts();

        fillTable(list);
    }

    private void fillTable(List<Product> list) {
        for (Product p : list) {
            model.addRow(new Object[]{
                p.getId(),
                p.getName(),
                p.getBrand(),
                formatMoney(p.getImportPrice()),
                formatMoney(p.getSellPrice()),
                p.getQuantity()
            });
        }
    }

    private void addProduct() {
        if (!validateForm()) {
            return;
        }

        try {
            String name = txtName.getText().trim();
            String brand = txtBrand.getText().trim();

            double importPrice = parseMoney(txtImportPrice.getText());
            double sellPrice = parseMoney(txtSellPrice.getText());
            int quantity = Integer.parseInt(txtQuantity.getText().trim());

            if (importPrice < 0 || sellPrice < 0 || quantity < 0) {
                JOptionPane.showMessageDialog(this, "Giá và số lượng không được âm!");
                return;
            }

            Product p = new Product(name, brand, importPrice, sellPrice, quantity);

            new ProductDAO().addProduct(p);

            JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!");

            loadData();
            clearForm();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Dữ liệu nhập không hợp lệ!");
        }
    }

    private void updateProduct() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần sửa!");
            return;
        }

        if (!validateForm()) {
            return;
        }

        try {
            int id = Integer.parseInt(model.getValueAt(row, 0).toString());

            String name = txtName.getText().trim();
            String brand = txtBrand.getText().trim();

            double importPrice = parseMoney(txtImportPrice.getText());
            double sellPrice = parseMoney(txtSellPrice.getText());
            int quantity = Integer.parseInt(txtQuantity.getText().trim());

            if (importPrice < 0 || sellPrice < 0 || quantity < 0) {
                JOptionPane.showMessageDialog(this, "Giá và số lượng không được âm!");
                return;
            }

            Product p = new Product(id, name, brand, importPrice, sellPrice, quantity);

            new ProductDAO().updateProduct(p);

            JOptionPane.showMessageDialog(this, "Sửa sản phẩm thành công!");

            loadData();
            clearForm();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Dữ liệu nhập không hợp lệ!");
        }
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn xóa sản phẩm này?",
            "Xác nhận",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String name = model.getValueAt(row, 1).toString();

        new ProductDAO().deleteProduct(id);

        if (orderPanel != null) {
            orderPanel.removeProductFromOrder(name);
        }

        JOptionPane.showMessageDialog(this, "Xóa sản phẩm thành công!");

        loadData();
        clearForm();
    }

    private void searchProduct() {
        String keyword = txtSearch.getText().trim();

        model.setRowCount(0);

        List<Product> list;

        if (keyword.isEmpty()) {
            list = new ProductDAO().getAllProducts();
        } else {
            list = new ProductDAO().searchProduct(keyword);
        }

        fillTable(list);
    }

    private void fillForm() {
        int row = table.getSelectedRow();

        if (row == -1) {
            return;
        }

        txtName.setText(model.getValueAt(row, 1).toString());
        txtBrand.setText(model.getValueAt(row, 2).toString());
        txtImportPrice.setText(model.getValueAt(row, 3).toString().replace("đ", "").replace(".", "").trim());
        txtSellPrice.setText(model.getValueAt(row, 4).toString().replace("đ", "").replace(".", "").trim());
        txtQuantity.setText(model.getValueAt(row, 5).toString());
    }

    private boolean validateForm() {
        if (txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên sản phẩm không được để trống!");
            return false;
        }

        if (txtBrand.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãng không được để trống!");
            return false;
        }

        if (txtImportPrice.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giá nhập không được để trống!");
            return false;
        }

        if (txtSellPrice.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giá bán không được để trống!");
            return false;
        }

        if (txtQuantity.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Số lượng không được để trống!");
            return false;
        }

        return true;
    }

    private void clearForm() {
        txtName.setText("");
        txtBrand.setText("");
        txtImportPrice.setText("");
        txtSellPrice.setText("");
        txtQuantity.setText("");
        table.clearSelection();
    }

    private String formatMoney(double value) {
        return formatter.format(value).replace(",", ".") + " đ";
    }

    private double parseMoney(String value) {
        return Double.parseDouble(
            value.replace("đ", "")
                 .replace(".", "")
                 .replace(",", "")
                 .trim()
        );
    }

    private void styleButton(JButton btn, Color color) {
    btn.setBackground(color);
    btn.setForeground(Color.WHITE);
    btn.setOpaque(true);
    btn.setContentAreaFilled(true);
    btn.setBorderPainted(false);
    btn.setFocusPainted(false);
    btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}