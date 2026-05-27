package com.pharmacy.util;

import com.pharmacy.dao.UserDAO;

public class ResetAdminPassword {
    public static void main(String[] args) {
        String username = "admin";
        String newPassword = "admin123";

        System.out.println("Resetting admin password to plain text...");
        System.out.println("Username: " + username);
        System.out.println("New Password: " + newPassword);

        try {
            // Update the database with plain text password
            UserDAO userDAO = new UserDAO();
            boolean updated = userDAO.updateUserPassword(username, newPassword);

            if (updated) {
                System.out.println("\n✅ Admin password updated successfully to plain text!");
                System.out.println("You can now log in with:");
                System.out.println("Username: admin");
                System.out.println("Password: admin123");
            } else {
                System.out.println("\n❌ Failed to update admin password!");
            }

        } catch (Exception e) {
            System.err.println("\n❌ An error occurred while resetting the password:");
            e.printStackTrace();
        }
    }
}
