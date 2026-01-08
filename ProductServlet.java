package com.ecommerce.servlet;

import com.ecommerce.dao.ProductDAO;
import com.ecommerce.model.Product;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {
    private ProductDAO productDAO = new ProductDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Product> products = productDAO.getAllProducts();
            
            // Handle search
            String search = request.getParameter("search");
            if (search != null && !search.trim().isEmpty()) {
                products = filterBySearch(products, search);
                request.setAttribute("search", search);
            }
            
            // Handle price filter
            String minPrice = request.getParameter("minPrice");
            String maxPrice = request.getParameter("maxPrice");
            if (minPrice != null && !minPrice.isEmpty() && maxPrice != null && !maxPrice.isEmpty()) {
                try {
                    double min = Double.parseDouble(minPrice);
                    double max = Double.parseDouble(maxPrice);
                    products = filterByPrice(products, min, max);
                    request.setAttribute("minPrice", minPrice);
                    request.setAttribute("maxPrice", maxPrice);
                } catch (NumberFormatException e) {
                    // ignore
                }
            }
            
            // Handle sorting
            String sort = request.getParameter("sort");
            if (sort != null && !sort.isEmpty()) {
                products = sortProducts(products, sort);
                request.setAttribute("sort", sort);
            }
            
            request.setAttribute("products", products);
            request.getRequestDispatcher("catalog.jsp").forward(request, response);
        } catch (SQLException e) {
            // send HTTP 500 and log
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        }
    }

    private List<Product> filterBySearch(List<Product> products, String search) {
        List<Product> filtered = new ArrayList<>();
        String searchLower = search.toLowerCase();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(searchLower) || 
                p.getDescription().toLowerCase().contains(searchLower)) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    private List<Product> filterByPrice(List<Product> products, double min, double max) {
        List<Product> filtered = new ArrayList<>();
        for (Product p : products) {
            if (p.getPrice() >= min && p.getPrice() <= max) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    private List<Product> sortProducts(List<Product> products, String sort) {
        List<Product> sorted = new ArrayList<>(products);
        if ("price_asc".equals(sort)) {
            sorted.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
        } else if ("price_desc".equals(sort)) {
            sorted.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
        } else if ("name_asc".equals(sort)) {
            sorted.sort((a, b) -> a.getName().compareTo(b.getName()));
        }
        return sorted;
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Produk management via admin only");
    }
}
