package com.pharmacy.dao;

import com.pharmacy.model.Medicine;
import com.pharmacy.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM medicines";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int countLowStock(int threshold) {
        String sql = "SELECT COUNT(*) FROM medicines WHERE quantity < threshold OR quantity < ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Medicine> listAll() {
        String sql = "SELECT id, name, description, category_id, purchase_price, selling_price, quantity, threshold, manufacturer, batch_number, expiry_date FROM medicines ORDER BY name";
        List<Medicine> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Medicine> listLowStock(int threshold) {
        String sql = "SELECT id, name, description, category_id, purchase_price, selling_price, quantity, threshold, manufacturer, batch_number, expiry_date FROM medicines WHERE quantity < threshold OR quantity < ? ORDER BY quantity ASC";
        List<Medicine> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Medicine> searchByName(String term) {
        String sql = "SELECT id, name, description, category_id, purchase_price, selling_price, quantity, threshold, manufacturer, batch_number, expiry_date FROM medicines WHERE name LIKE ? ORDER BY name";
        List<Medicine> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + term + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Medicine findById(int id) {
        String sql = "SELECT id, name, description, category_id, purchase_price, selling_price, quantity, threshold, manufacturer, batch_number, expiry_date FROM medicines WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Medicine m) {
        String sql = "INSERT INTO medicines (name, description, category_id, purchase_price, selling_price, quantity, threshold, manufacturer, batch_number, expiry_date) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, m);
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) m.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Medicine m) {
        String sql = "UPDATE medicines SET name=?, description=?, category_id=?, purchase_price=?, selling_price=?, quantity=?, threshold=?, manufacturer=?, batch_number=?, expiry_date=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, m);
            ps.setInt(11, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean restock(int id, int amount, int userId) {
        String updateSql = "UPDATE medicines SET quantity = quantity + ? WHERE id = ?";
        String movementSql = "INSERT INTO stock_movements (medicine_id, user_id, movement_type, quantity, reference_id, reference_type, notes) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(updateSql);
                 PreparedStatement ps2 = conn.prepareStatement(movementSql)) {
                ps1.setInt(1, amount);
                ps1.setInt(2, id);
                int updated = ps1.executeUpdate();
                ps2.setInt(1, id);
                ps2.setInt(2, userId);
                ps2.setString(3, "PURCHASE");
                ps2.setInt(4, amount);
                ps2.setNull(5, Types.INTEGER);
                ps2.setString(6, "RESTOCK");
                ps2.setString(7, "Manual restock");
                ps2.executeUpdate();
                conn.commit();
                return updated > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void bind(PreparedStatement ps, Medicine m) throws SQLException {
        if (m.getName() == null) m.setName("");
        ps.setString(1, m.getName());
        ps.setString(2, m.getDescription());
        if (m.getCategoryId() == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, m.getCategoryId());
        ps.setDouble(4, m.getPurchasePrice());
        ps.setDouble(5, m.getSellingPrice());
        ps.setInt(6, m.getQuantity());
        ps.setInt(7, m.getThreshold());
        ps.setString(8, m.getManufacturer());
        ps.setString(9, m.getBatchNumber());
        if (m.getExpiryDate() == null) ps.setNull(10, Types.DATE); else ps.setDate(10, new java.sql.Date(m.getExpiryDate().getTime()));
    }

    private Medicine mapRow(ResultSet rs) throws SQLException {
        Medicine m = new Medicine();
        m.setId(rs.getInt("id"));
        m.setName(rs.getString("name"));
        m.setDescription(rs.getString("description"));
        int cat = rs.getInt("category_id");
        m.setCategoryId(rs.wasNull() ? null : cat);
        m.setPurchasePrice(rs.getDouble("purchase_price"));
        m.setSellingPrice(rs.getDouble("selling_price"));
        m.setQuantity(rs.getInt("quantity"));
        m.setThreshold(rs.getInt("threshold"));
        m.setManufacturer(rs.getString("manufacturer"));
        m.setBatchNumber(rs.getString("batch_number"));
        m.setExpiryDate(rs.getDate("expiry_date"));
        return m;
    }
}
