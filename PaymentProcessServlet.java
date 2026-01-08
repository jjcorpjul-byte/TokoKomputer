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

@WebServlet("/payment-process")
public class PaymentProcessServlet extends HttpServlet {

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

        // Get payment method
        String paymentMethod = request.getParameter("paymentMethod");
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            response.sendRedirect("payment-method.jsp?error=Pilih metode pembayaran");
            return;
        }

        // Calculate total
        double subtotal = calculateTotal(cart);
        double total = subtotal;

        // Store payment method in session
        session.setAttribute("paymentMethod", paymentMethod);
        session.setAttribute("paymentTotal", total);

        // Redirect to payment confirmation page based on method
        String nextPage = "payment-confirmation.jsp";
        switch (paymentMethod) {
            case "qris":
                nextPage = "payment-qris.jsp";
                break;
            case "bank_transfer":
                nextPage = "payment-bank.jsp";
                break;
            case "cod":
                nextPage = "payment-cod.jsp";
                break;
        }

        response.sendRedirect(nextPage);
    }

    private double calculateTotal(List<Product> cart) {
        double total = 0;
        for (Product item : cart) {
            total += item.getPrice() * item.getStock();
        }
        return total;
    }
}
