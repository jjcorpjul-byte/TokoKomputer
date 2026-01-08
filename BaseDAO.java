package com.ecommerce.dao;

import com.ecommerce.model.BaseEntity;
import java.sql.SQLException;
import java.util.List;

/**
 * Interface untuk CRUD operations.
 * Menyediakan contract untuk semua DAO classes.
 * Menerapkan polymorphism dan memudahkan maintainability.
 * 
 * @param <T> Generic type yang extends BaseEntity
 */
public interface BaseDAO<T extends BaseEntity> {
    
    /**
     * Create/Insert entity baru ke database
     * @param entity Entity yang akan disimpan
     * @throws SQLException jika terjadi error database
     */
    void create(T entity) throws SQLException;
    
    /**
     * Read/Retrieve entity berdasarkan ID
     * @param id ID dari entity
     * @return Entity dengan ID tersebut, atau null jika tidak ditemukan
     * @throws SQLException jika terjadi error database
     */
    T read(int id) throws SQLException;
    
    /**
     * Retrieve semua entity dari database
     * @return List semua entity
     * @throws SQLException jika terjadi error database
     */
    List<T> readAll() throws SQLException;
    
    /**
     * Update entity yang sudah ada
     * @param entity Entity dengan data yang sudah diupdate
     * @throws SQLException jika terjadi error database
     */
    void update(T entity) throws SQLException;
    
    /**
     * Delete entity berdasarkan ID
     * @param id ID dari entity yang akan didelete
     * @throws SQLException jika terjadi error database
     */
    void delete(int id) throws SQLException;
    
    /**
     * Check apakah entity dengan ID tertentu ada
     * @param id ID yang dicek
     * @return true jika ada, false jika tidak
     * @throws SQLException jika terjadi error database
     */
    boolean exists(int id) throws SQLException;
}
