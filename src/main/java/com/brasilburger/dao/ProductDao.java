package com.brasilburger.dao;

import com.brasilburger.config.Db;
import com.brasilburger.entities.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    public long create(Product p) {
        String sql = """
            INSERT INTO products(type, name, price, image_url, is_active)
            VALUES (?::product_type, ?, ?, ?, TRUE)
            RETURNING id
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getType());
            ps.setString(2, p.getName());
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(p.getPrice()));
            ps.setString(4, p.getImageUrl());

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getLong(1);

        } catch (SQLException e) {
            throw new RuntimeException("Erreur create product", e);
        }
    }

    public boolean update(Product p) {
        String sql = """
            UPDATE products
            SET type=?::product_type, name=?, price=?, image_url=?
            WHERE id=? 
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getType());
            ps.setString(2, p.getName());
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(p.getPrice()));
            ps.setString(4, p.getImageUrl());
            ps.setLong(5, p.getId());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur update product", e);
        }
    }

    // "archiver" = désactiver
    public boolean deactivate(long id) {
        String sql = "UPDATE products SET is_active=FALSE WHERE id=?";
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur deactivate product", e);
        }
    }

    public Product findById(long id) {
        String sql = "SELECT id, type::text, name, price, image_url, is_active FROM products WHERE id=?";
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;
            return map(rs);

        } catch (SQLException e) {
            throw new RuntimeException("Erreur find product", e);
        }
    }

    public List<Product> findByType(String type, boolean onlyActive) {
        String sql = """
            SELECT id, type::text, name, price, image_url, is_active
            FROM products
            WHERE type=?::product_type
        """ + (onlyActive ? " AND is_active=TRUE" : "") + " ORDER BY id DESC";

        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, type);
            ResultSet rs = ps.executeQuery();

            List<Product> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur list products", e);
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        return new Product(
                rs.getLong("id"),
                rs.getString("type"),
                rs.getString("name"),
                rs.getBigDecimal("price").doubleValue(),
                rs.getString("image_url"),
                rs.getBoolean("is_active")
        );
    }
}
