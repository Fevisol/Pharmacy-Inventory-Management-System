package com.pharmacy.dao;

import com.pharmacy.util.DBUtil;

import java.sql.*;
import java.time.LocalDate;

public class SalesDAO {
    public int countTodaySales() {
        String sql = "SELECT COUNT(*) FROM sales WHERE DATE(sale_date) = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(LocalDate.now()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
