package com.ecommerce.servlet;

import com.ecommerce.model.Product;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Object userObj = session.getAttribute("user");
        
        // Redirect admin to products page
        if (userObj != null) {
            com.ecommerce.model.User user = (com.ecommerce.model.User) userObj;
            if (user.isAdmin()) {
                response.sendRedirect("products");
                return;
            }
        }
        
        request.getRequestDispatcher("cart.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Object userObj = session.getAttribute("user");
        
        // Redirect admin to products page
        if (userObj != null) {
            com.ecommerce.model.User user = (com.ecommerce.model.User) userObj;
            if (user.isAdmin()) {
                response.sendRedirect("products");
                return;
            }
        }
        
        String action = request.getParameter("action");

        if ("add".equals(action)) {
            int productId = Integer.parseInt(request.getParameter("productId"));
            String productName = request.getParameter("productName");
            double productPrice = Double.parseDouble(request.getParameter("productPrice"));
            
            addToCart(session, productId, productName, productPrice);
        } else if ("remove".equals(action)) {
            int productId = Integer.parseInt(request.getParameter("productId"));
            removeFromCart(session, productId);
        } else if ("increase".equals(action)) {
            int productId = Integer.parseInt(request.getParameter("productId"));
            increaseQuantity(session, productId);
        } else if ("decrease".equals(action)) {
            int productId = Integer.parseInt(request.getParameter("productId"));
            decreaseQuantity(session, productId);
        } else if ("update".equals(action)) {
            int productId = Integer.parseInt(request.getParameter("productId"));
            int quantity = Integer.parseInt(request.getParameter("quantity"));
            System.out.println("DEBUG: Updating product " + productId + " to quantity " + quantity);
            updateQuantity(session, productId, quantity);
        }
        
        response.sendRedirect("cart.jsp");
    }

    @SuppressWarnings("unchecked")
    private void addToCart(HttpSession session, int productId, String productName, double productPrice) {
        List<Product> cart = (List<Product>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }

        for (Product item : cart) {
            if (item.getId() == productId) {
                item.setStock(item.getStock() + 1);
                return;
            }
        }

        Product product = new Product();
        product.setId(productId);
        product.setName(productName);
        product.setPrice(productPrice);
        product.setStock(1);
        cart.add(product);
    }

    @SuppressWarnings("unchecked")
    private void removeFromCart(HttpSession session, int productId) {
        List<Product> cart = (List<Product>) session.getAttribute("cart");
        if (cart != null) {
            cart.removeIf(item -> item.getId() == productId);
        }
    }

    @SuppressWarnings("unchecked")
    private void increaseQuantity(HttpSession session, int productId) {
        List<Product> cart = (List<Product>) session.getAttribute("cart");
        if (cart != null) {
            for (Product item : cart) {
                if (item.getId() == productId) {
                    item.setStock(item.getStock() + 1);
                    return;
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void decreaseQuantity(HttpSession session, int productId) {
        List<Product> cart = (List<Product>) session.getAttribute("cart");
        if (cart != null) {
            for (Product item : cart) {
                if (item.getId() == productId) {
                    if (item.getStock() > 1) {
                        item.setStock(item.getStock() - 1);
                    } else {
                        cart.removeIf(p -> p.getId() == productId);
                    }
                    return;
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void updateQuantity(HttpSession session, int productId, int quantity) {
        List<Product> cart = (List<Product>) session.getAttribute("cart");
        if (cart != null) {
            for (Product item : cart) {
                if (item.getId() == productId) {
                    if (quantity > 0) {
                        item.setStock(quantity);
                    } else {
                        cart.removeIf(p -> p.getId() == productId);
                    }
                    return;
                }
            }
        }
    }
}
