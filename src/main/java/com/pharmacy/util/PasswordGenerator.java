package com.pharmacy.util;

import com.pharmacy.model.User;

public class PasswordGenerator {
    public static void main(String[] args) {
        String password = "sami123"; // Default password
        User tempUser = new User();
        tempUser.setPassword(password);

        System.out.println("Password: " + password);
        System.out.println("Salt: " + tempUser.getSalt());
        System.out.println("Hashed Password: " + tempUser.getPassword());
    }
}
