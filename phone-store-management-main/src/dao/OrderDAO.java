package dao;

import model.Order;
import model.OrderDetail;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public int createOrder(Order order, int customerId) {
        String sql = "INSERT INTO orders(date, total, customer_id) VALUES (?, ?, ?)";

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            ps.setString(1, order.getDate());
            ps.setDouble(2, order.getTotal());
            ps.setInt(3, customerId);

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1;
    }

    public void addOrderDetail(OrderDetail detail) {
        String sql = "INSERT INTO order_detail(order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, detail.getOrderId());
            ps.setInt(2, detail.getProductId());
            ps.setInt(3, detail.getQuantity());
            ps.setDouble(4, detail.getPrice());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();

        String sql = """
                SELECT 
                    o.id,
                    o.date,
                    o.total,
                    c.name,
                    c.phone
                FROM orders o
                LEFT JOIN customer c ON o.customer_id = c.id
                ORDER BY o.id DESC
                """;

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setDate(rs.getString("date"));
                o.setTotal(rs.getDouble("total"));
                o.setCustomerName(rs.getString("name"));
                o.setPhone(rs.getString("phone"));

                list.add(o);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<OrderDetail> getOrderDetails(int orderId) {
        List<OrderDetail> list = new ArrayList<>();

        String sql = "SELECT * FROM order_detail WHERE order_id = ?";

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, orderId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new OrderDetail(
                    rs.getInt("order_id"),
                    rs.getInt("product_id"),
                    rs.getInt("quantity"),
                    rs.getDouble("price")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void deleteOrderById(int orderId) {
        String sqlDetail = "DELETE FROM order_detail WHERE order_id = ?";
        String sqlOrder = "DELETE FROM orders WHERE id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (
                PreparedStatement ps1 = conn.prepareStatement(sqlDetail);
                PreparedStatement ps2 = conn.prepareStatement(sqlOrder)
            ) {
                ps1.setInt(1, orderId);
                ps1.executeUpdate();

                ps2.setInt(1, orderId);
                ps2.executeUpdate();

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteAllOrders() {
        String sqlDetail = "DELETE FROM order_detail";
        String sqlOrder = "DELETE FROM orders";

        try (
            Connection conn = DBConnection.getConnection();
            Statement st = conn.createStatement()
        ) {
            st.executeUpdate(sqlDetail);
            st.executeUpdate(sqlOrder);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}