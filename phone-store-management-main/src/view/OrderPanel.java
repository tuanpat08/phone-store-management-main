package view;

import dao.CustomerDAO;
import dao.OrderDAO;
import dao.ProductDAO;
import model.Customer;
import model.Order;
import model.OrderDetail;
import model.Product;

import javax.swing.Timer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class OrderPanel extends JPanel {

    private JTable productTable;
    private JTable cartTable;

    private DefaultTableModel productModel;
    private DefaultTableModel cartModel;

    private JTextField txtSearch;
    private JTextField txtProductId;
    private JTextField txtProductName;
    private JTextField txtBrand;
    private JTextField txtPrice;
    private JTextField txtQuantity;

    private JTextField txtInvoiceId;
    private JTextField txtTotalTop;
    private JTextField txtCustomer;
    private JTextField txtCustomerAddress;
    private JTextField txtCustomerPhone;
    private JTextField txtStaff;
    private JTextField txtDate;
    private JTextField txtTime;
    private Timer clockTimer;

    private JLabel lblTotalBottom;
    private JLabel lblProductImage;

    private List<OrderDetail> orderDetails = new ArrayList<>();
    private DecimalFormat formatter = new DecimalFormat("#,###");

    public OrderPanel() {
        setLayout(new BorderLayout(5, 5));
        setBackground(Color.WHITE);

        JPanel left = createLeftPanel();
        JPanel right = createRightPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        splitPane.setResizeWeight(0.46);
        splitPane.setDividerSize(4);

        add(splitPane, BorderLayout.CENTER);

        reloadProducts();
        setInvoiceInfo();
    }

    private JPanel createLeftPanel() {
        JPanel left = new JPanel(new BorderLayout(5, 5));
        left.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 0));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        txtSearch = new JTextField(28);
        JButton btnSearch = new JButton("Tìm kiếm");
        JButton btnReload = new JButton("Làm mới");

        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnReload);

        left.add(searchPanel, BorderLayout.NORTH);

        productModel = new DefaultTableModel(
            new String[]{"Mã", "Loại", "Tên", "Đơn giá", "Số lượng"}, 0
        ) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        productTable = new JTable(productModel);
        productTable.setRowHeight(32);
        productTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        left.add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel bottomProduct = new JPanel(new BorderLayout(5, 5));
        bottomProduct.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        lblProductImage = new JLabel("", SwingConstants.CENTER);
        lblProductImage.setPreferredSize(new Dimension(190, 160));
        lblProductImage.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        bottomProduct.add(lblProductImage, BorderLayout.WEST);

        JPanel info = new JPanel(new GridLayout(3, 2, 8, 6));

        txtProductId = createReadonlyField();
        txtProductName = createReadonlyField();
        txtBrand = createReadonlyField();
        txtPrice = createReadonlyField();
        txtQuantity = new JTextField("1");

        info.add(wrap("Mã sản phẩm", txtProductId));
        info.add(wrap("Loại sản phẩm", txtBrand));
        info.add(wrap("Tên sản phẩm", txtProductName));
        info.add(wrap("Đơn giá", txtPrice));
        info.add(new JLabel(""));
        info.add(wrap("Số lượng", txtQuantity));

        bottomProduct.add(info, BorderLayout.CENTER);

        JButton btnAdd = new JButton(" Thêm");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setBackground(new Color(76, 175, 80));
        btnAdd.setOpaque(true);
        btnAdd.setFocusPainted(false);

        JPanel addPanel = new JPanel(new BorderLayout());
        addPanel.add(btnAdd, BorderLayout.CENTER);

        JPanel bottomAll = new JPanel(new BorderLayout());
        bottomAll.add(bottomProduct, BorderLayout.CENTER);
        bottomAll.add(addPanel, BorderLayout.SOUTH);

        left.add(bottomAll, BorderLayout.SOUTH);

        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillSelectedProduct();
            }
        });

        btnAdd.addActionListener(e -> addToCart());
        btnReload.addActionListener(e -> reloadProducts());
        btnSearch.addActionListener(e -> searchProduct());

        return left;
    }

    private JPanel createRightPanel() {
        JPanel right = new JPanel(new BorderLayout(0, 5));
        right.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 5));

        JPanel invoicePanel = new JPanel(new GridLayout(2, 4, 8, 6));
        invoicePanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        txtInvoiceId = createReadonlyField();
        txtTotalTop = createReadonlyField();
        txtCustomer = new JTextField();
        txtCustomerAddress = new JTextField();
        txtCustomerPhone = new JTextField();
        txtStaff = createReadonlyField();
        txtDate = createReadonlyField();
        txtTime = createReadonlyField();

        invoicePanel.add(wrap("Mã hóa đơn", txtInvoiceId));
        invoicePanel.add(wrap("Nhân viên", txtStaff));
        invoicePanel.add(wrap("Khách hàng", txtCustomer));
        invoicePanel.add(wrap("SĐT", txtCustomerPhone));
        invoicePanel.add(wrap("Địa chỉ", txtCustomerAddress));
        
        invoicePanel.add(wrap("Giờ lập", txtTime));
        invoicePanel.add(wrap("Ngày lập", txtDate));
        invoicePanel.add(wrap("Tổng tiền", txtTotalTop));

        right.add(invoicePanel, BorderLayout.NORTH);

        cartModel = new DefaultTableModel(
            new String[]{"STT", "Mã", "Tên", "Số lượng", "Đơn giá", "Thành tiền"}, 0
        ) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(32);
        cartTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        cartTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        right.add(cartScroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        JButton btnDelete = new JButton("❌ Xóa");
        JButton btnEdit = new JButton("🔧 Sửa");
        JButton btnRefresh = new JButton("🔄 Làm mới");

        actionPanel.add(btnDelete);
        actionPanel.add(btnEdit);
        actionPanel.add(btnRefresh);

        JPanel paymentPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));

        JButton btnCancel = new JButton("❌ Hủy");
        JButton btnPay = new JButton("💵 Thanh toán");

        lblTotalBottom = new JLabel("Tổng: 0 đ");
        lblTotalBottom.setFont(new Font("Segoe UI", Font.BOLD, 15));

        paymentPanel.add(lblTotalBottom);
        paymentPanel.add(btnCancel);
        paymentPanel.add(btnPay);

        bottom.add(actionPanel, BorderLayout.NORTH);
        bottom.add(paymentPanel, BorderLayout.SOUTH);

        right.add(bottom, BorderLayout.SOUTH);

        btnDelete.addActionListener(e -> removeSelectedCartItem());
        btnRefresh.addActionListener(e -> resetOrder());
        btnCancel.addActionListener(e -> resetOrder());
        btnEdit.addActionListener(e -> editQuantity());
        btnPay.addActionListener(e -> checkout());

        return right;
    }

    private JPanel wrap(String title, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JTextField createReadonlyField() {
        JTextField txt = new JTextField();
        txt.setEditable(false);
        txt.setBackground(new Color(245, 245, 245));
        txt.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return txt;
    }

    private void setInvoiceInfo() {
    txtInvoiceId.setText("HD" + (new Random().nextInt(900) + 100));
    txtStaff.setText("Pham Anh Tuan");

    LocalDateTime now = LocalDateTime.now();
    txtDate.setText(now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
    txtTime.setText(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    txtTotalTop.setText("0 đ");

    startClock();
    }

    private void fillSelectedProduct() {
        int row = productTable.getSelectedRow();

        if (row == -1) return;

        txtProductId.setText(productModel.getValueAt(row, 0).toString());
        txtBrand.setText(productModel.getValueAt(row, 1).toString());
        txtProductName.setText(productModel.getValueAt(row, 2).toString());
        txtPrice.setText(productModel.getValueAt(row, 3).toString());
        txtQuantity.setText("1");
        
        loadProductImage(txtProductId.getText());
    }

    private void addToCart() {
        int row = productTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm!");
            return;
        }

        int productId = Integer.parseInt(productModel.getValueAt(row, 0).toString());
        String brand = productModel.getValueAt(row, 1).toString();
        String name = productModel.getValueAt(row, 2).toString();
        double price = parseMoney(productModel.getValueAt(row, 3).toString());
        int stock = Integer.parseInt(productModel.getValueAt(row, 4).toString());

        int quantity;

        try {
            quantity = Integer.parseInt(txtQuantity.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
            return;
        }

        if (quantity <= 0 || quantity > stock) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ hoặc vượt tồn kho!");
            return;
        }

        for (int i = 0; i < orderDetails.size(); i++) {
            OrderDetail d = orderDetails.get(i);

            if (d.getProductId() == productId) {
                int newQty = d.getQuantity() + quantity;

                if (newQty > stock) {
                    JOptionPane.showMessageDialog(this, "Tổng số lượng vượt tồn kho!");
                    return;
                }

                d.setQuantity(newQty);
                cartModel.setValueAt(newQty, i, 3);
                cartModel.setValueAt(formatMoney(newQty * price), i, 5);
                updateTotal();
                return;
            }
        }

        orderDetails.add(new OrderDetail(0, productId, quantity, price));

        cartModel.addRow(new Object[]{
            cartModel.getRowCount() + 1,
            productId,
            name,
            quantity,
            formatMoney(price),
            formatMoney(price * quantity)
        });

        updateTotal();
    }

    private void editQuantity() {
        int row = cartTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Chọn sản phẩm cần sửa!");
            return;
        }

        String input = JOptionPane.showInputDialog(this, "Nhập số lượng mới:");

        if (input == null) return;

        try {
            int qty = Integer.parseInt(input.trim());

            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0!");
                return;
            }

            OrderDetail d = orderDetails.get(row);
            d.setQuantity(qty);

            cartModel.setValueAt(qty, row, 3);
            cartModel.setValueAt(formatMoney(qty * d.getPrice()), row, 5);

            updateTotal();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
        }
    }

    private void removeSelectedCartItem() {
        int row = cartTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Chọn sản phẩm cần xóa!");
            return;
        }

        orderDetails.remove(row);
        cartModel.removeRow(row);
        refreshSTT();
        updateTotal();
    }

    private void checkout() {
        if (txtCustomer.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên khách hàng!");
            return;
        }

        if (orderDetails.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Đơn hàng chưa có sản phẩm!");
            return;
        }

        String customerName = txtCustomer.getText().trim();
        String phone = txtCustomerPhone.getText().trim();
        String address = txtCustomerAddress.getText().trim();

        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số điện thoại khách hàng!");
            return;
        }

        if (!phone.matches("\\d{9,11}")) {
            JOptionPane.showMessageDialog(this, "Số điện thoại không hợp lệ!");
            return;
        }

        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập địa chỉ khách hàng!");
            return;
        }

        CustomerDAO customerDAO = new CustomerDAO();
        int customerId = customerDAO.addCustomer(new Customer(0, customerName, phone, address));

        double total = getTotal();

        Order order = new Order(
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
            total
        );

        OrderDAO orderDAO = new OrderDAO();
        ProductDAO productDAO = new ProductDAO();

        int orderId = orderDAO.createOrder(order, customerId);

        for (OrderDetail d : orderDetails) {
            orderDAO.addOrderDetail(
                new OrderDetail(orderId, d.getProductId(), d.getQuantity(), d.getPrice())
            );
            productDAO.decreaseQuantity(d.getProductId(), d.getQuantity());
        }

        JOptionPane.showMessageDialog(this, "Thanh toán thành công!");

        resetOrder();
        reloadProducts();
    }

    public void reloadProducts() {
        productModel.setRowCount(0);

        List<Product> list = new ProductDAO().getAllProducts();

        for (Product p : list) {
            productModel.addRow(new Object[]{
                p.getId(),
                p.getBrand(),
                p.getName(),
                formatMoney(p.getSellPrice()),
                p.getQuantity()
            });
        }
    }

    private void searchProduct() {
        String keyword = txtSearch.getText().trim();

        productModel.setRowCount(0);

        List<Product> list;

        if (keyword.isEmpty()) {
            list = new ProductDAO().getAllProducts();
        } else {
            list = new ProductDAO().searchProduct(keyword);
        }

        for (Product p : list) {
            productModel.addRow(new Object[]{
                p.getId(),
                p.getBrand(),
                p.getName(),
                formatMoney(p.getSellPrice()),
                p.getQuantity()
            });
        }
    }

    public void removeProductFromOrder(String tenSP) {
        for (int i = cartModel.getRowCount() - 1; i >= 0; i--) {
            if (cartModel.getValueAt(i, 2).toString().equals(tenSP)) {
                cartModel.removeRow(i);
                orderDetails.remove(i);
            }
        }

        refreshSTT();
        updateTotal();
    }

    private void resetOrder() {
        orderDetails.clear();
        cartModel.setRowCount(0);
        txtCustomer.setText("");
        txtCustomerPhone.setText("");
        txtCustomerAddress.setText("");
        updateTotal();
        setInvoiceInfo();
    }

    public void resetAll() {
        resetOrder();
        reloadProducts();
    }

    private void refreshSTT() {
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            cartModel.setValueAt(i + 1, i, 0);
        }
    }

    private double getTotal() {
        double total = 0;

        for (OrderDetail d : orderDetails) {
            total += d.getPrice() * d.getQuantity();
        }

        return total;
    }

    private void updateTotal() {
        String total = formatMoney(getTotal());
        lblTotalBottom.setText("Tổng: " + total);
        txtTotalTop.setText(total);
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
    private void loadProductImage(String productId) {
    try {
        java.net.URL url = getClass().getResource("/product_images/" + productId + ".jpg");

        if (url == null) {
            lblProductImage.setIcon(null);
            lblProductImage.setText("Không có ảnh");
            return;
        }

        ImageIcon icon = new ImageIcon(url);

        Image img = icon.getImage().getScaledInstance(
                180,
                150,
                Image.SCALE_SMOOTH
        );

        lblProductImage.setText("");
        lblProductImage.setIcon(new ImageIcon(img));

    } catch (Exception e) {
        lblProductImage.setIcon(null);
        lblProductImage.setText("Lỗi ảnh");
        }
    }  
    
    private void startClock() {
    if (clockTimer != null) {
        clockTimer.stop();
    }

    clockTimer = new Timer(1000, e -> {
        LocalDateTime now = LocalDateTime.now();
        txtDate.setText(now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        txtTime.setText(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    });

    clockTimer.start();
    }
}