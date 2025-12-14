package com.brasilburger.dao;

import com.brasilburger.config.Db;
import com.brasilburger.entities.Order;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    // Crée une commande DRAFT
    public long createDraft(long clientId, String orderType, Long zoneId, Long districtId) {
        String sql = """
            INSERT INTO orders(client_id, order_type, status, zone_id, district_id, total_amount, is_paid)
            VALUES (?, ?::order_type, 'DRAFT', ?, ?, 0, FALSE)
            RETURNING id
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, clientId);
            ps.setString(2, orderType);

            if (zoneId == null) ps.setNull(3, Types.BIGINT); else ps.setLong(3, zoneId);
            if (districtId == null) ps.setNull(4, Types.BIGINT); else ps.setLong(4, districtId);

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getLong(1);

        } catch (SQLException e) {
            throw new RuntimeException("Erreur createDraft order", e);
        }
    }

    // Ajoute un produit dans order_items
    public void addProductItem(long orderId, long productId, int quantity) {
        BigDecimal unitPrice = getProductPrice(productId);

        String sql = """
            INSERT INTO order_items(order_id, product_id, menu_id, quantity, unit_price)
            VALUES (?, ?, NULL, ?, ?)
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setLong(2, productId);
            ps.setInt(3, quantity);
            ps.setBigDecimal(4, unitPrice);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur addProductItem", e);
        }

        recomputeTotal(orderId);
    }

    // Ajoute un menu dans order_items (unit_price = prix calculé du menu)
    public void addMenuItem(long orderId, long menuId, int quantity) {
        BigDecimal unitPrice = computeMenuPrice(menuId);

        String sql = """
            INSERT INTO order_items(order_id, product_id, menu_id, quantity, unit_price)
            VALUES (?, NULL, ?, ?, ?)
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setLong(2, menuId);
            ps.setInt(3, quantity);
            ps.setBigDecimal(4, unitPrice);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur addMenuItem", e);
        }

        recomputeTotal(orderId);
    }

    // Recalcule total_amount = somme(items) + fee(si livraison)
    public void recomputeTotal(long orderId) {
        BigDecimal itemsTotal = getItemsTotal(orderId);
        BigDecimal deliveryFee = getDeliveryFee(orderId);
        BigDecimal total = itemsTotal.add(deliveryFee);

        String sql = "UPDATE orders SET total_amount=? WHERE id=?";
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setBigDecimal(1, total);
            ps.setLong(2, orderId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur recomputeTotal", e);
        }
    }

    public Order findById(long orderId) {
        String sql = """
            SELECT id, client_id, order_type::text, status::text, zone_id, district_id, total_amount, is_paid
            FROM orders WHERE id=?
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;
            return new Order(
                    rs.getLong("id"),
                    rs.getLong("client_id"),
                    rs.getString("order_type"),
                    rs.getString("status"),
                    (Long) rs.getObject("zone_id"),
                    (Long) rs.getObject("district_id"),
                    rs.getBigDecimal("total_amount"),
                    rs.getBoolean("is_paid")
            );
        } catch (SQLException e) {
            throw new RuntimeException("Erreur find order", e);
        }
    }

    public List<String> listItems(long orderId) {
        String sql = """
            SELECT oi.id, oi.quantity, oi.unit_price,
                   p.name AS product_name, p.type::text AS product_type,
                   m.name AS menu_name
            FROM order_items oi
            LEFT JOIN products p ON p.id = oi.product_id
            LEFT JOIN menus m ON m.id = oi.menu_id
            WHERE oi.order_id = ?
            ORDER BY oi.id
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ResultSet rs = ps.executeQuery();

            List<String> out = new ArrayList<>();
            while (rs.next()) {
                long id = rs.getLong("id");
                int q = rs.getInt("quantity");
                BigDecimal up = rs.getBigDecimal("unit_price");

                String pName = rs.getString("product_name");
                String pType = rs.getString("product_type");
                String mName = rs.getString("menu_name");

                String label = (mName != null)
                        ? ("MENU | " + mName)
                        : ("PROD | " + pType + " | " + pName);

                out.add(String.format("#%d | %s | qte=%d | unit=%s | line=%s",
                        id, label, q, up, up.multiply(BigDecimal.valueOf(q))));
            }
            return out;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur listItems order", e);
        }
    }

    // --- Helpers ---
    private BigDecimal getProductPrice(long productId) {
        String sql = "SELECT price FROM products WHERE id=? AND is_active=TRUE";
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) throw new RuntimeException("Produit introuvable ou inactif id=" + productId);
            return rs.getBigDecimal(1);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur getProductPrice", e);
        }
    }

    private BigDecimal computeMenuPrice(long menuId) {
        String sql = """
            SELECT COALESCE(SUM(p.price * mi.quantity), 0) AS total
            FROM menu_items mi
            JOIN products p ON p.id = mi.product_id
            WHERE mi.menu_id = ? AND p.is_active=TRUE
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, menuId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getBigDecimal("total");
        } catch (SQLException e) {
            throw new RuntimeException("Erreur computeMenuPrice", e);
        }
    }

    private BigDecimal getItemsTotal(long orderId) {
        String sql = "SELECT COALESCE(SUM(unit_price * quantity), 0) FROM order_items WHERE order_id=?";
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getBigDecimal(1);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur getItemsTotal", e);
        }
    }

    private BigDecimal getDeliveryFee(long orderId) {
        String sql = """
            SELECT CASE
                WHEN o.order_type = 'DELIVERY' AND o.zone_id IS NOT NULL
                THEN (SELECT z.delivery_fee FROM zones z WHERE z.id = o.zone_id)
                ELSE 0
            END AS fee
            FROM orders o
            WHERE o.id = ?
        """;
        try (Connection cn = Db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getBigDecimal("fee");
        } catch (SQLException e) {
            throw new RuntimeException("Erreur getDeliveryFee", e);
        }
    }
}
