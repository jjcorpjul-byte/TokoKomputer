package com.ecommerce.servlet;

import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/payment-select")
public class CheckoutFormServlet extends HttpServlet {

    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        List<Product> cart = (List<Product>) session.getAttribute("cart");

        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        if (cart == null || cart.isEmpty()) {
            response.sendRedirect("cart.jsp");
            return;
        }

        // Get shipping data from form
        String recipientName = request.getParameter("recipientName");
        String phone = request.getParameter("phone");
        String shippingAddress = request.getParameter("shippingAddress");
        String city = request.getParameter("city");
        String postalCode = request.getParameter("postalCode");
        String province = request.getParameter("province");
        String shippingNotes = request.getParameter("shippingNotes");

        // Validate required fields
        if (recipientName == null || recipientName.trim().isEmpty() ||
            phone == null || phone.trim().isEmpty() ||
            shippingAddress == null || shippingAddress.trim().isEmpty() ||
            city == null || city.trim().isEmpty() ||
            postalCode == null || postalCode.trim().isEmpty() ||
            province == null || province.trim().isEmpty()) {
            response.sendRedirect("checkout-form.jsp?error=Lengkapi semua data pengiriman");
            return;
        }

        // Calculate total
        double subtotal = calculateTotal(cart);
        double total = subtotal;

        // Store shipping data in session
        session.setAttribute("recipientName", recipientName);
        session.setAttribute("phone", phone);
        session.setAttribute("shippingAddress", shippingAddress);
        session.setAttribute("city", city);
        session.setAttribute("postalCode", postalCode);
        session.setAttribute("province", province);
        session.setAttribute("shippingNotes", shippingNotes);

        // Pass totals to payment method page
        request.setAttribute("subtotal", String.format("%.0f", subtotal));
        request.setAttribute("total", String.format("%.0f", total));

        request.getRequestDispatcher("payment-method.jsp").forward(request, response);
    }

    private double calculateTotal(List<Product> cart) {
        double total = 0;
        for (Product item : cart) {
            total += item.getPrice() * item.getStock();
        }
        return total;
    }
}
