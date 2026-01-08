package com.ecommerce.dao;

import com.ecommerce.model.Order;
import com.ecommerce.model.Product;
import com.ecommerce.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * OrderDAO class - mengelola operasi CRUD untuk Order entity.
 * Implements BaseDAO interface untuk polymorphism.
 */
public class OrderDAO implements BaseDAO<Order> {
    
    public void addOrder(Order order) throws SQLException {
        String sql = "INSERT INTO orders (user_id, order_date, total_amount, status) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, order.getUserId());
            pstmt.setTimestamp(2, new Timestamp(order.getOrderDate().getTime()));
            pstmt.setDouble(3, order.getTotalAmount());
            pstmt.setString(4, order.getStatus() != null ? order.getStatus() : "pending");
            pstmt.executeUpdate();
        }
    }

    public List<Order> getOrdersByUserId(int userId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("order_date"),
                        rs.getDouble("total_amount"),
                        rs.getString("status") != null ? rs.getString("status") : "pending"
                    );
                    orders.add(order);
                }
            }
        }
        return orders;
    }

    public Order getOrderById(int id) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Order(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("order_date"),
                        rs.getDouble("total_amount"),
                        rs.getString("status") != null ? rs.getString("status") : "pending"
                    );
                }
            }
        }
        return null;
    }

    public List<Order> getAllOrders() throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String status = "pending";
                    String shippingAddress = null;
                    try {
                        String statusFromDb = rs.getString("status");
                        if (statusFromDb != null) {
                            status = statusFromDb;
                        }
                        shippingAddress = rs.getString("shipping_address");
                    } catch (SQLException e) {
                        // Column might not exist yet
                    }
                    
                    Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("order_date"),
                        rs.getDouble("total_amount"),
                        status,
                        shippingAddress
                    );
                    orders.add(order);
                }
            }
        }
        return orders;
    }

    public void updateOrderStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, orderId);
            pstmt.executeUpdate();
        }
    }

    public int addOrderWithItems(int userId, double totalAmount, List<Product> cart) throws SQLException {
        return addOrderWithItems(userId, totalAmount, cart, null, "cod");
    }

    public int addOrderWithItems(int userId, double totalAmount, List<Product> cart, String shippingAddress) throws SQLException {
        return addOrderWithItems(userId, totalAmount, cart, shippingAddress, "cod");
    }

    public int addOrderWithItems(int userId, double totalAmount, List<Product> cart, String shippingAddress, String paymentMethod) throws SQLException {
        if (userId <= 0) {
            throw new SQLException("Invalid user ID: " + userId);
        }
        if (cart == null || cart.isEmpty()) {
            throw new SQLException("Cart is empty");
        }
        
        String insertOrderSql = "INSERT INTO orders (user_id, order_date, total_amount, status, shipping_address, payment_method) VALUES (?, ?, ?, ?, ?, ?)";
        String insertItemSql = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement orderStmt = null;
        PreparedStatement itemStmt = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            orderStmt = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS);
            orderStmt.setInt(1, userId);
            orderStmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            orderStmt.setDouble(3, totalAmount);
            orderStmt.setString(4, "pending");
            orderStmt.setString(5, shippingAddress);
            orderStmt.setString(6, paymentMethod != null ? paymentMethod : "cod");
            orderStmt.executeUpdate();

            rs = orderStmt.getGeneratedKeys();
            if (!rs.next()) {
                throw new SQLException("Gagal mendapatkan ID order");
            }
            int orderId = rs.getInt(1);

            itemStmt = conn.prepareStatement(insertItemSql);
            ProductDAO productDAO = new ProductDAO();

            for (Product p : cart) {
                int productId = p.getId();
                int qty = p.getStock(); // cart quantity stored in stock field
                double price = p.getPrice();
                
                // reduce stock first
                boolean reduced = productDAO.reduceStock(productId, qty);
                if (!reduced) {
                    throw new SQLException("Stok tidak mencukupi untuk product id: " + productId);
                }
                itemStmt.setInt(1, orderId);
                itemStmt.setInt(2, productId);
                itemStmt.setInt(3, qty);
                itemStmt.setDouble(4, price);
                itemStmt.addBatch();
            }
            itemStmt.executeBatch();

            conn.commit();
            return orderId;
        } catch (SQLException ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException e) { e.printStackTrace(); }
            }
            throw ex;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) { e.printStackTrace(); }
            if (orderStmt != null) try { orderStmt.close(); } catch (SQLException e) { e.printStackTrace(); }
            if (itemStmt != null) try { itemStmt.close(); } catch (SQLException e) { e.printStackTrace(); }
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }
    
    // ===== BaseDAO Interface Implementation =====
    
    @Override
    public void create(Order order) throws SQLException {
        addOrder(order);
    }
    
    @Override
    public Order read(int id) throws SQLException {
        return getOrderById(id);
    }
    
    @Override
    public List<Order> readAll() throws SQLException {
        String sql = "SELECT * FROM orders";
        List<Order> orders = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setUserId(rs.getInt("user_id"));
                order.setOrderDate(rs.getTimestamp("order_date"));
                order.setTotalAmount(rs.getDouble("total_amount"));
                order.setStatus(rs.getString("status"));
                order.setShippingAddress(rs.getString("shipping_address"));
                orders.add(order);
            }
        }
        return orders;
    }
    
    @Override
    public void update(Order order) throws SQLException {
        String sql = "UPDATE orders SET status = ?, shipping_address = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, order.getStatus());
            pstmt.setString(2, order.getShippingAddress());
            pstmt.setInt(3, order.getId());
            pstmt.executeUpdate();
        }
    }
    
    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM orders WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
    
    @Override
    public boolean exists(int id) throws SQLException {
        Order order = getOrderById(id);
        return order != null;
    }
}
