package com.ecommerce.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Abstract base class untuk semua entity dalam aplikasi.
 * Menyediakan common properties dan behaviors untuk inheritance.
 */
public abstract class BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;
    
    protected int id;
    protected LocalDateTime createdAt;
    protected LocalDateTime updatedAt;
    
    // Constructor default
    public BaseEntity() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Constructor dengan ID
    public BaseEntity(int id) {
        this();
        this.id = id;
    }
    
    // Getter dan Setter
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    /**
     * Abstract method untuk string representation
     * Harus diimplementasikan oleh subclass
     */
    @Override
    public abstract String toString();
}
