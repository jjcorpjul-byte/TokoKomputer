package com.ecommerce.model;

/**
 * User entity class - merepresentasikan user/customer dalam sistem.
 * Extends BaseEntity untuk mewarisi properties id, createdAt, updatedAt.
 */
public class User extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private String email;
    private String password;
    private String name;
    private String address;
    private boolean isAdmin;
    private String role;

    public User() {}

    public User(int id, String email, String password, String name, String address, boolean isAdmin) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.name = name;
        this.address = address;
        this.isAdmin = isAdmin;
        this.role = "user";
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public boolean isAdmin() { return isAdmin; }
    public void setAdmin(boolean isAdmin) { this.isAdmin = isAdmin; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    // EL compatibility getter
    public boolean getAdmin() { return isAdmin; }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", name='" + name + '\'' +
                ", role='" + role + '\'' +
                ", isAdmin=" + isAdmin +
                ", createdAt=" + createdAt +
                '}';
    }
}
