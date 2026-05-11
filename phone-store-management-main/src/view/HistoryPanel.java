package view;

import dao.OrderDAO;
import model.Order;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class HistoryPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JButton btnDelete;
    private JButton btnReload;

    private DecimalFormat formatter = new DecimalFormat("#,###");

    // Lưu danh sách order để xóa được theo ID nhưng không cần hiển thị ID
    private List<Order> orderList = new ArrayList<>();

    public HistoryPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout());

        JLabel title = new JLabel("LỊCH SỬ ĐƠN HÀNG");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        btnReload = new JButton("Làm mới");
        btnDelete = new JButton("Xóa đơn");
        btnDelete.setEnabled(false);

        styleButton(btnReload, new Color(33, 150, 243));
        styleButton(btnDelete, new Color(244, 67, 54));

        btnPanel.add(btnReload);
        btnPanel.add(btnDelete);

        top.add(title, BorderLayout.WEST);
        top.add(btnPanel, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Tên KH", "SĐT", "Ngày", "Tổng tiền"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();

        table.getSelectionModel().addListSelectionListener(e -> {
            btnDelete.setEnabled(table.getSelectedRow() != -1);
        });

        btnReload.addActionListener(e -> loadData());

        btnDelete.addActionListener(e -> deleteOrder());
    }

    public void loadData() {
        model.setRowCount(0);

        orderList = new OrderDAO().getAllOrders();

        for (Order o : orderList) {
            model.addRow(new Object[]{
                    safe(o.getCustomerName()),
                    safe(o.getPhone()),
                    safe(o.getDate()),
                    formatMoney(o.getTotal())
            });
        }

        btnDelete.setEnabled(false);
    }

    private void deleteOrder() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đơn hàng cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa đơn hàng này?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int orderId = orderList.get(row).getId();

        new OrderDAO().deleteOrderById(orderId);

        JOptionPane.showMessageDialog(this, "Xóa đơn hàng thành công!");

        loadData();
    }

    private String formatMoney(double money) {
        return formatter.format(money).replace(",", ".") + " đ";
    }

    private String safe(String value) {
        return value == null ? "" : value;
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