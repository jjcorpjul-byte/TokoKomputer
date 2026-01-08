package com.ecommerce.model;

/**
 * Product entity class - merepresentasikan produk dalam katalog.
 * Extends BaseEntity untuk mewarisi properties id, createdAt, updatedAt.
 */
public class Product extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private String name;
    private String description;
    private double price;
    private int stock;
    private String imageUrl;

    public Product() {}

    public Product(int id, String name, String description, double price, int stock, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.imageUrl = imageUrl;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getImageUrl() { return imageUrl != null ? imageUrl : "default.jpg"; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", createdAt=" + createdAt +
                '}';
    }
}
