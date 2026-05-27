package com.pharmacy.action;

import com.opensymphony.xwork2.ActionSupport;
import com.pharmacy.dao.UserDAO;
import com.pharmacy.model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.interceptor.SessionAware;

import java.util.Map;

public class LoginAction extends ActionSupport implements SessionAware {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LogManager.getLogger(LoginAction.class);

    // Form fields
    private String username;
    private String password;

    // Session map
    private Map<String, Object> sessionMap;

    // Getters and setters for form fields
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Default execution method
    public String execute() {
        logger.info("LoginAction.execute() called");
        // If user is already logged in, redirect to appropriate dashboard
        if (sessionMap.get("user") != null) {
            User user = (User) sessionMap.get("user");
            logger.info("User already in session. Role: " + user.getRole());
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                return "admin";
            } else if ("PHARMACIST".equalsIgnoreCase(user.getRole())) {
                return "pharmacist";
            }
        }
        logger.info("No user in session, showing login form");
        return INPUT;
    }

    // Handle login form submission
    public String login() {
        logger.info("LoginAction.login() called with username: " + username);

        // Basic validation
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            logger.warn("Login attempt with empty username or password");
            addActionError("Username and password are required");
            return INPUT;
        }

        try {
            logger.debug("Attempting to find user in database: " + username);
            // Get user from database
            UserDAO userDAO = new UserDAO();
            User user = userDAO.getUserByUsername(username.trim());

            if (user == null) {
                logger.warn("User not found in database: " + username);
            } else {
                logger.info("User found in database. Username: " + user.getUsername() +
                        ", Role: " + user.getRole() +
                        ", ID: " + user.getId());
                logger.debug("Verifying password...");
                boolean passwordMatch = user.verifyPassword(password);
                logger.debug("Password verification result: " + (passwordMatch ? "MATCH" : "NO MATCH"));
            }

            // Check if user exists and password is correct
            if (user != null && user.verifyPassword(password)) {
                // Authentication successful
                logger.info("Authentication successful for user: " + username);

                // Store user in session
                sessionMap.put("user", user);
                sessionMap.put("username", user.getUsername());
                sessionMap.put("role", user.getRole().toUpperCase());

                logger.info("Session attributes after login - " +
                        "user: " + sessionMap.get("user") +
                        ", username: " + sessionMap.get("username") +
                        ", role: " + sessionMap.get("role"));

                // Redirect based on role
                String role = user.getRole().toUpperCase();
                logger.info("User role: " + role);

                if ("ADMIN".equals(role)) {
                    logger.info("Returning 'admin' result for admin dashboard redirect");
                    return "admin";
                } else if ("PHARMACIST".equals(role)) {
                    logger.info("Returning 'pharmacist' result for pharmacist dashboard redirect");
                    return "pharmacist";
                } else {
                    logger.error("Invalid user role: " + user.getRole());
                    addActionError("Invalid user role");
                    return ERROR;
                }
            } else {
                // Authentication failed
                logger.warn("Authentication failed for user: " + username);
                addActionError("Invalid username or password");
                return INPUT;
            }

        } catch (Exception e) {
            logger.error("Exception during login for user: " + username, e);
            e.printStackTrace();
            addActionError("An error occurred during login. Please try again.");
            return ERROR;
        }
    }

    // Handle logout
    public String logout() {
        // Invalidate session
        if (sessionMap != null) {
            sessionMap.clear();
            sessionMap = null;
        }
        ServletActionContext.getRequest().getSession().invalidate();
        return SUCCESS;
    }

    // SessionAware implementation
    @Override
    public void setSession(Map<String, Object> session) {
        this.sessionMap = session;
    }

    // Input validation
    @Override
    public void validate() {
        if (username == null || username.trim().isEmpty()) {
            addFieldError("username", "Username is required");
        }
        if (password == null || password.trim().isEmpty()) {
            addFieldError("password", "Password is required");
        }
    }
}
