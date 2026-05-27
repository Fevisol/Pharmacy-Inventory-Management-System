package com.pharmacy.util;

import com.pharmacy.dao.UserDAO;

public class SetPlainTextPassword {
    public static void main(String[] args) {
        String username = "admin";
        String plainPassword = "admin123";

        System.out.println("Setting plain text password for admin...");
        System.out.println("Username: " + username);
        System.out.println("New Password: " + plainPassword);

        try {
            // Update the password in the database (plain text)
            UserDAO userDAO = new UserDAO();
            boolean updated = userDAO.updateUserPassword(username, plainPassword);

            if (updated) {
                System.out.println("\n✅ Admin password updated successfully to plain text!");
                System.out.println("You can now log in with:");
                System.out.println("Username: admin");
                System.out.println("Password: admin123");
            } else {
                System.out.println("\n❌ Failed to update admin password!");
            }

        } catch (Exception e) {
            System.err.println("\n❌ An error occurred while updating the password:");
            e.printStackTrace();
        }
    }
}
