package com.brasilburger.dao;

import com.brasilburger.config.Db;
import com.brasilburger.entities.Menu;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuDao {

    public long create(Menu m) {
        String sql = """
            INSERT INTO menus(name, image_url, is_active)
            VALUES (?, ?, TRUE)
            RETURNING id
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, m.getName());
            ps.setString(2, m.getImageUrl());

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getLong(1);

        } catch (SQLException e) {
            throw new RuntimeException("Erreur create menu", e);
        }
    }

    public List<Menu> findAll(boolean onlyActive) {
        String sql = """
            SELECT id, name, image_url, is_active
            FROM menus
        """ + (onlyActive ? " WHERE is_active=TRUE" : "") + " ORDER BY id DESC";

        try (Connection cn = Db.getConnection();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            List<Menu> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Menu(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("image_url"),
                        rs.getBoolean("is_active")
                ));
            }
            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur list menus", e);
        }
    }

    public boolean deactivate(long id) {
        String sql = "UPDATE menus SET is_active=FALSE WHERE id=?";
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur deactivate menu", e);
        }
    }

    // Ajoute un produit dans un menu (menu_items)
    public void addItem(long menuId, long productId, int quantity) {
        String sql = """
            INSERT INTO menu_items(menu_id, product_id, quantity)
            VALUES (?, ?, ?)
            ON CONFLICT (menu_id, product_id)
            DO UPDATE SET quantity = EXCLUDED.quantity
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, menuId);
            ps.setLong(2, productId);
            ps.setInt(3, quantity);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur addItem menu", e);
        }
    }

    // Calcul du prix du menu = somme(price * quantity)
    public BigDecimal computePrice(long menuId) {
        String sql = """
            SELECT COALESCE(SUM(p.price * mi.quantity), 0) AS total
            FROM menu_items mi
            JOIN products p ON p.id = mi.product_id
            WHERE mi.menu_id = ? AND p.is_active = TRUE
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, menuId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getBigDecimal("total");
        } catch (SQLException e) {
            throw new RuntimeException("Erreur computePrice menu", e);
        }
    }

    // Afficher le détail d'un menu (liste items)
    public List<String> listItems(long menuId) {
        String sql = """
            SELECT p.id, p.name, p.type::text, mi.quantity, p.price
            FROM menu_items mi
            JOIN products p ON p.id = mi.product_id
            WHERE mi.menu_id = ?
            ORDER BY p.type, p.name
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, menuId);
            ResultSet rs = ps.executeQuery();

            List<String> items = new ArrayList<>();
            while (rs.next()) {
                long pid = rs.getLong("id");
                String name = rs.getString("name");
                String type = rs.getString("type");
                int qte = rs.getInt("quantity");
                BigDecimal price = rs.getBigDecimal("price");
                items.add(String.format(" - %d | %s | %s | qte=%d | %.2f",
                        pid, type, name, qte, price.doubleValue()));
            }
            return items;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur listItems menu", e);
        }
    }
}
