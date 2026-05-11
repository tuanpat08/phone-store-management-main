package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainFrame extends JFrame {

    private JPanel contentPanel;
    private CardLayout cardLayout;

    private ProductPanel productPanel;
    private OrderPanel orderPanel;
    private HistoryPanel historyPanel;
    private CustomerPanel customerPanel;

    private JButton btnOrder;
    private JButton btnHistory;
    private JButton btnProduct;
    private JButton btnCustomer;

    private JLabel lblTitle;

    public MainFrame() {
        setTitle("Phone Store Management");
        setSize(1280, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===== HEADER ĐEN GIỐNG ẢNH MẪU =====
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 30, 30));
        header.setPreferredSize(new Dimension(0, 42));

        JLabel lblUser = new JLabel("  Pham Anh Tuan  ");
        lblUser.setForeground(Color.LIGHT_GRAY);
        lblUser.setFont(new Font("Dialog", Font.BOLD, 14));

        lblTitle = new JLabel("BÁN HÀNG", SwingConstants.CENTER);
        lblTitle.setForeground(Color.LIGHT_GRAY);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel lblRight = new JLabel("");
        lblRight.setForeground(Color.LIGHT_GRAY);
        lblRight.setFont(new Font("Dialog", Font.BOLD, 22));

        header.add(lblUser, BorderLayout.WEST);
        header.add(lblTitle, BorderLayout.CENTER);
        header.add(lblRight, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // ===== SIDEBAR =====
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(new Color(32, 32, 32));

        btnOrder = createMenuButton("Bán hàng", "sale.png");
        btnProduct = createMenuButton("Sản phẩm", "products.png");
        btnCustomer = createMenuButton("Khách hàng", "customer.png");
        btnHistory = createMenuButton("Lịch sử", "invoice.png");

        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(btnOrder);
        sidebar.add(btnProduct);
        sidebar.add(btnCustomer);
        sidebar.add(btnHistory);
        sidebar.add(Box.createVerticalGlue());

        add(sidebar, BorderLayout.WEST);

        // ===== CONTENT =====
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        orderPanel = new OrderPanel();
        productPanel = new ProductPanel();
        historyPanel = new HistoryPanel();
        customerPanel = new CustomerPanel();

        productPanel.setOrderPanel(orderPanel);

        contentPanel.add(orderPanel, "ORDER");
        contentPanel.add(productPanel, "PRODUCT");
        contentPanel.add(historyPanel, "HISTORY");
        contentPanel.add(customerPanel, "CUSTOMER");

        add(contentPanel, BorderLayout.CENTER);

        showOrder();

        btnOrder.addActionListener(e -> showOrder());
        btnProduct.addActionListener(e -> showProduct());
        btnHistory.addActionListener(e -> showHistory());
        btnCustomer.addActionListener(e -> showCustomer());


        setVisible(true);
    }

    private JButton createMenuButton(String text, String iconName) {

    JButton btn = new JButton(text);

    java.net.URL url = getClass().getResource("/icons/" + iconName);

    if (url != null) {
        ImageIcon icon = new ImageIcon(url);

        Image img = icon.getImage().getScaledInstance(
                22,
                22,
                Image.SCALE_SMOOTH
        );

        btn.setIcon(new ImageIcon(img));
    } else {
        System.out.println("Không tìm thấy icon: " + iconName);
    }

    btn.setMaximumSize(new Dimension(230, 52));
    btn.setPreferredSize(new Dimension(230, 52));
    btn.setMinimumSize(new Dimension(230, 52));

    btn.setHorizontalAlignment(SwingConstants.LEFT);
    btn.setIconTextGap(12);

    btn.setFocusPainted(false);
    btn.setContentAreaFilled(true);
    btn.setOpaque(true);
    btn.setBorderPainted(false);

    btn.setBackground(new Color(32, 32, 32));
    btn.setForeground(Color.WHITE);

    btn.setFont(new Font("Segoe UI", Font.BOLD, 14));

    btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(
                    0,
                    0,
                    1,
                    0,
                    new Color(65, 65, 65)
            ),
            BorderFactory.createEmptyBorder(0, 18, 0, 0)
    ));

    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

    btn.addMouseListener(new MouseAdapter() {
        public void mouseEntered(MouseEvent e) {
            if (!btn.getBackground().equals(new Color(20, 20, 20))) {
                btn.setBackground(new Color(45, 45, 45));
            }
        }

        public void mouseExited(MouseEvent e) {
            if (!btn.getBackground().equals(new Color(20, 20, 20))) {
                btn.setBackground(new Color(32, 32, 32));
            }
        }
    });

    return btn;
}

    private void setActiveButton(JButton activeBtn) {
    JButton[] buttons = {btnOrder, btnProduct, btnHistory, btnCustomer};

    for (JButton btn : buttons) {
        btn.setBackground(new Color(32, 32, 32));
        btn.setForeground(Color.WHITE);
    }

    activeBtn.setBackground(new Color(20, 20, 20));
    activeBtn.setForeground(Color.WHITE);
    }

    private void showOrder() {
        lblTitle.setText("BÁN HÀNG");
        cardLayout.show(contentPanel, "ORDER");
        setActiveButton(btnOrder);
        orderPanel.reloadProducts();
    }

    private void showProduct() {
        lblTitle.setText("SẢN PHẨM");
        cardLayout.show(contentPanel, "PRODUCT");
        setActiveButton(btnProduct);
        productPanel.loadData();
    }

    private void showHistory() {
        lblTitle.setText("HÓA ĐƠN");
        cardLayout.show(contentPanel, "HISTORY");
        setActiveButton(btnHistory);
        historyPanel.loadData();
    }

    private void showCustomer() {
        lblTitle.setText("KHÁCH HÀNG");
        cardLayout.show(contentPanel, "CUSTOMER");
        setActiveButton(btnCustomer);
        customerPanel.loadData();
    }

    private void comingSoon() {
        JOptionPane.showMessageDialog(this, "Chức năng này có thể bổ sung sau!");
    }
}