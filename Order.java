package com.ecommerce.model;

import java.sql.Timestamp;
import java.util.Date;

/**
 * Order entity class - merepresentasikan order/pesanan dari user.
 * Extends BaseEntity untuk mewarisi properties id, createdAt, updatedAt.
 */
public class Order extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private int userId;
    private Date orderDate;
    private double totalAmount;
    private String status;
    private String shippingAddress;
    private String paymentMethod;

    public Order() {}

    public Order(int id, int userId, Timestamp orderDate, double totalAmount, String status) {
        this.id = id;
        this.userId = userId;
        this.orderDate = new Date(orderDate.getTime());
        this.totalAmount = totalAmount;
        this.status = status != null ? status : "pending";
    }

    public Order(int id, int userId, Timestamp orderDate, double totalAmount, String status, String shippingAddress) {
        this(id, userId, orderDate, totalAmount, status);
        this.shippingAddress = shippingAddress;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Timestamp orderDate) { 
        this.orderDate = new Date(orderDate.getTime()); 
    }
    
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    
    public String getStatus() { return status != null ? status : "pending"; }
    public void setStatus(String status) { this.status = status; }
    
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    
    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", userId=" + userId +
                ", orderDate=" + orderDate +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                '}';
    }
}
