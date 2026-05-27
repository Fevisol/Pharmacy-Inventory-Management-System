package com.pharmacy.dao;

import com.pharmacy.model.User;
import com.pharmacy.util.DatabaseUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // SQL Queries
    private static final String INSERT_USER =
            "INSERT INTO users (full_name, username, password, salt, role, email) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String GET_USER_BY_USERNAME =
            "SELECT * FROM users WHERE username = ?";

    private static final String GET_USER_BY_ID =
            "SELECT * FROM users WHERE id = ?";

    private static final String GET_ALL_USERS =
            "SELECT * FROM users ORDER BY full_name";

    private static final String UPDATE_USER =
            "UPDATE users SET full_name = ?, username = ?, role = ?, email = ? WHERE id = ?";

    private static final String UPDATE_USER_PASSWORD =
            "UPDATE users SET password = ?, salt = 'plaintext' WHERE username = ?";

    private static final String DELETE_USER =
            "DELETE FROM users WHERE id = ?";

    // Create a new user
    public boolean createUser(User user) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet generatedKeys = null;

        try {
            // Log the SQL query that will be executed
            String sql = String.format(
                    "INSERT INTO users (full_name, username, password, salt, role, email) VALUES ('%s', '%s', '%s', '%s', '%s', '%s')",
                    user.getFullName(), user.getUsername(), "[PASSWORD]", user.getSalt(), user.getRole(), user.getEmail()
            );
            System.out.println("Executing SQL: " + sql);

            // Get database connection
            conn = DatabaseUtil.getConnection();
            if (conn == null) {
                System.err.println("Failed to get database connection");
                return false;
            }

            // Prepare the statement
            stmt = conn.prepareStatement(INSERT_USER, Statement.RETURN_GENERATED_KEYS);

            // Set parameters
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getPassword());
            stmt.setString(4, user.getSalt());
            stmt.setString(5, user.getRole());
            stmt.setString(6, user.getEmail());

            System.out.println("Parameters set, executing update...");

            // Execute the update
            int affectedRows = stmt.executeUpdate();
            System.out.println("Rows affected: " + affectedRows);

            if (affectedRows == 0) {
                System.err.println("Creating user failed, no rows affected.");
                return false;
            }

            // Get the generated keys
            generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys != null && generatedKeys.next()) {
                int newId = generatedKeys.getInt(1);
                System.out.println("Generated user ID: " + newId);
                user.setId(newId);
                return true;
            } else {
                System.err.println("Creating user failed, no ID obtained.");
                return false;
            }

        } catch (SQLException e) {
            System.err.println("SQL Error creating user: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("Unexpected error creating user: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            // Make sure to close resources
            try {
                if (generatedKeys != null) generatedKeys.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing database resources: " + e.getMessage());
            }
        }
    }

    // Get user by username
    public User getUserByUsername(String username) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(GET_USER_BY_USERNAME);
            stmt.setString(1, username);

            rs = stmt.executeQuery();

            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }

        return null;
    }

    // Get user by ID
    public User getUserById(int id) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(GET_USER_BY_ID);
            stmt.setInt(1, id);

            rs = stmt.executeQuery();

            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }

        return null;
    }

    // Get all users
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(GET_ALL_USERS);
            rs = stmt.executeQuery();

            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseUtil.close(conn, stmt, rs);
        }

        return users;
    }

    // Update user information (except password)
    public boolean updateUser(User user) {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(UPDATE_USER);

            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getRole());
            stmt.setString(4, user.getEmail());
            stmt.setInt(5, user.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseUtil.close(conn, stmt);
        }
    }

    // Update user password with plain text (uses 'plaintext' as salt)
    public boolean updateUserPassword(String username, String plainPassword) {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(UPDATE_USER_PASSWORD);

            stmt.setString(1, plainPassword);
            stmt.setString(2, username);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseUtil.close(conn, stmt, null);
        }
    }

    // Delete a user
    public boolean deleteUser(int id) {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseUtil.getConnection();
            stmt = conn.prepareStatement(DELETE_USER);
            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseUtil.close(conn, stmt, null);
        }
    }

    // Helper method to extract User object from ResultSet
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setFullName(rs.getString("full_name"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setSalt(rs.getString("salt"));
        user.setRole(rs.getString("role"));
        user.setEmail(rs.getString("email"));
        return user;
    }
}
