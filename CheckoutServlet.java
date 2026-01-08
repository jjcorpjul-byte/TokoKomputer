package com.ecommerce.servlet;

import com.ecommerce.dao.OrderDAO;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private OrderDAO orderDAO = new OrderDAO();

    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        List<Product> cart = (List<Product>) session.getAttribute("cart");

        if (user == null || user.getId() <= 0) {
            response.sendRedirect("login.jsp");
            return;
        }

        if (cart == null || cart.isEmpty()) {
            response.sendRedirect("cart.jsp");
            return;
        }

        // Get payment method and shipping data from session
        String paymentMethod = request.getParameter("paymentMethod");
        if (paymentMethod == null) {
            paymentMethod = (String) session.getAttribute("paymentMethod");
        }
        
        String recipientName = (String) session.getAttribute("recipientName");
        String phone = (String) session.getAttribute("phone");
        String shippingAddress = (String) session.getAttribute("shippingAddress");
        String city = (String) session.getAttribute("city");
        String postalCode = (String) session.getAttribute("postalCode");
        String province = (String) session.getAttribute("province");
        String shippingNotes = (String) session.getAttribute("shippingNotes");

        try {
            double total = calculateTotal(cart);
            
            // Build full address string with shipping details
            String fullAddress = recipientName + " | " + phone + " | " + 
                                shippingAddress + ", " + city + " " + postalCode + 
                                ", " + province + (shippingNotes != null && !shippingNotes.trim().isEmpty() ? 
                                " | Catatan: " + shippingNotes : "");
            
            int orderId = orderDAO.addOrderWithItems(user.getId(), total, cart, fullAddress, paymentMethod);
            session.removeAttribute("cart");
            session.removeAttribute("recipientName");
            session.removeAttribute("phone");
            session.removeAttribute("shippingAddress");
            session.removeAttribute("city");
            session.removeAttribute("postalCode");
            session.removeAttribute("province");
            session.removeAttribute("shippingNotes");
            
            request.setAttribute("orderId", orderId);
            request.setAttribute("total", total);
            request.setAttribute("recipientName", recipientName);
            request.setAttribute("shippingAddress", shippingAddress);
            
            request.getRequestDispatcher("checkout-success.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error saat checkout: " + e.getMessage());
        }
    }

    private double calculateTotal(List<Product> cart) {
        double total = 0;
        for (Product item : cart) {
            total += item.getPrice() * item.getStock();
        }
        return total;
    }
}
