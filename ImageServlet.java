package com.ecommerce.servlet;

import java.io.IOException;
import java.io.OutputStream;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/image")
public class ImageServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String productId = request.getParameter("id");
        String productName = request.getParameter("name");
        
        if (productId == null || productName == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // Generate SVG image berdasarkan nama produk
        String svgImage = generateProductImage(productName);
        
        response.setContentType("image/svg+xml");
        response.setHeader("Cache-Control", "public, max-age=86400");
        
        try (OutputStream out = response.getOutputStream()) {
            out.write(svgImage.getBytes("UTF-8"));
            out.flush();
        }
    }

    private String generateProductImage(String productName) {
        String icon = getIconForProduct(productName);
        String color = getColorForProduct(productName.hashCode());
        
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
               "<svg width=\"200\" height=\"200\" viewBox=\"0 0 200 200\" xmlns=\"http://www.w3.org/2000/svg\">" +
               "  <defs>" +
               "    <linearGradient id=\"grad\" x1=\"0%\" y1=\"0%\" x2=\"100%\" y2=\"100%\">" +
               "      <stop offset=\"0%\" style=\"stop-color:" + color + ";stop-opacity:1\" />" +
               "      <stop offset=\"100%\" style=\"stop-color:" + adjustBrightness(color, -20) + ";stop-opacity:1\" />" +
               "    </linearGradient>" +
               "  </defs>" +
               "  <rect width=\"200\" height=\"200\" fill=\"url(#grad)\" rx=\"10\"/>" +
               "  <text x=\"100\" y=\"110\" font-size=\"60\" text-anchor=\"middle\" fill=\"white\" dominant-baseline=\"middle\">" +
               icon +
               "  </text>" +
               "  <text x=\"100\" y=\"160\" font-size=\"12\" text-anchor=\"middle\" fill=\"white\" opacity=\"0.8\">" +
               productName.substring(0, Math.min(10, productName.length())) +
               "  </text>" +
               "</svg>";
    }

    private String getIconForProduct(String name) {
        String lower = name.toLowerCase();
        if (lower.contains("laptop")) return "💻";
        if (lower.contains("mouse")) return "🖱️";
        if (lower.contains("keyboard")) return "⌨️";
        if (lower.contains("monitor")) return "🖥️";
        if (lower.contains("headset")) return "🎧";
        if (lower.contains("ssd")) return "💾";
        if (lower.contains("ram")) return "🔌";
        if (lower.contains("power")) return "⚡";
        if (lower.contains("cooling")) return "❄️";
        if (lower.contains("casing")) return "📦";
        return "📱";
    }

    private String getColorForProduct(int hash) {
        String[] colors = {
            "#667eea", "#764ba2", "#f093fb", "#4facfe", "#00f2fe",
            "#43e97b", "#fa709a", "#fee140", "#30b57b", "#a8edea"
        };
        int index = Math.abs(hash % colors.length);
        return colors[index];
    }

    private String adjustBrightness(String hexColor, int percent) {
        int r = Integer.parseInt(hexColor.substring(1, 3), 16);
        int g = Integer.parseInt(hexColor.substring(3, 5), 16);
        int b = Integer.parseInt(hexColor.substring(5, 7), 16);
        
        r = Math.max(0, Math.min(255, r + percent));
        g = Math.max(0, Math.min(255, g + percent));
        b = Math.max(0, Math.min(255, b + percent));
        
        return String.format("#%02x%02x%02x", r, g, b);
    }
}
