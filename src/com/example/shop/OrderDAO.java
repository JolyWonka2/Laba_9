package com.example.shop;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public Order createOrder(int customerId, List<OrderItem> items) throws SQLException {
        String insertOrder = "INSERT INTO orders(customer_id, order_date, status, total) VALUES(?,?,?,?)";
        String insertItem = "INSERT INTO order_items(order_id, product_id, quantity, unit_price) VALUES(?,?,?,?)";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            double total = 0.0;
            for (OrderItem it : items) total += it.getQuantity() * it.getUnitPrice();

            try (PreparedStatement psOrder = conn.prepareStatement(insertOrder)) {
                psOrder.setInt(1, customerId);
                psOrder.setString(2, LocalDateTime.now().toString());
                psOrder.setString(3, "NEW");
                psOrder.setDouble(4, total);
                psOrder.executeUpdate();

                int orderId;
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                    if (rs.next()) orderId = rs.getInt(1);
                    else throw new SQLException("Failed to retrieve order id");
                }

                try (PreparedStatement psItem = conn.prepareStatement(insertItem)) {
                    for (OrderItem it : items) {
                        psItem.setInt(1, orderId);
                        psItem.setInt(2, it.getProductId());
                        psItem.setInt(3, it.getQuantity());
                        psItem.setDouble(4, it.getUnitPrice());
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }

                conn.commit();

                Order order = new Order();
                order.setId(orderId);
                order.setCustomerId(customerId);
                order.setTotal(total);
                order.setStatus("NEW");
                order.setItems(items);
                return order;
            }
        } catch (SQLException ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException e) { e.printStackTrace(); }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public boolean updateStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            // Повертає кількість оновлених рядків (1, якщо успішно)
            return ps.executeUpdate() > 0;
        }
    }

    public Order findById(int orderId) throws SQLException {
        String sql = "SELECT id, customer_id, order_date, status, total FROM orders WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order o = new Order();
                    o.setId(rs.getInt("id"));
                    o.setCustomerId(rs.getInt("customer_id"));
                    o.setOrderDate(rs.getString("order_date"));
                    o.setStatus(rs.getString("status"));
                    o.setTotal(rs.getDouble("total"));
                    return o;
                }
                return null;
            }
        }
    }
}