package com.ecommerce.servlet;

import com.ecommerce.dao.OrderDAO;
import com.ecommerce.dao.ProductDAO;
import com.ecommerce.dao.UserDAO;
import com.ecommerce.model.Order;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/dashboard")
public class AdminServlet extends HttpServlet {
    private ProductDAO productDAO = new ProductDAO();
    private OrderDAO orderDAO = new OrderDAO();
    private UserDAO userDAO = new UserDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Product> products = productDAO.getAllProducts();
            List<Order> orders = orderDAO.getAllOrders();
            
            // Debug logging
            System.out.println("=== AdminServlet Debug ===");
            System.out.println("Total orders: " + (orders != null ? orders.size() : "null"));
            if (orders != null) {
                for (Order o : orders) {
                    System.out.println("Order ID: " + o.getId() + ", UserID: " + o.getUserId() + ", Status: " + o.getStatus());
                }
            }
            
            // Map userId ke user info untuk ditampilkan di orders
            Map<Integer, User> userMap = new HashMap<>();
            if (orders != null) {
                for (Order order : orders) {
                    if (!userMap.containsKey(order.getUserId())) {
                        User user = userDAO.getUserById(order.getUserId());
                        System.out.println("User ID " + order.getUserId() + ": " + (user != null ? user.getName() : "NOT FOUND"));
                        if (user != null) {
                            userMap.put(order.getUserId(), user);
                        }
                    }
                }
            }
            
            System.out.println("UserMap size: " + userMap.size());
            System.out.println("========================");
            
            request.setAttribute("products", products);
            request.setAttribute("orders", orders);
            request.setAttribute("userMap", userMap);
            request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("SQL Exception in AdminServlet: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("add".equals(action)) {
                Product product = new Product();
                product.setName(request.getParameter("name"));
                product.setDescription(request.getParameter("description"));
                product.setPrice(Double.parseDouble(request.getParameter("price")));
                product.setStock(Integer.parseInt(request.getParameter("stock")));
                product.setImageUrl("auto"); // gambar auto-generated
                
                productDAO.addProduct(product);
            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                productDAO.deleteProduct(id);
            } else if ("process-order".equals(action)) {
                int orderId = Integer.parseInt(request.getParameter("order_id"));
                String status = request.getParameter("status");
                orderDAO.updateOrderStatus(orderId, status);
            }
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error");
        }
    }
}
