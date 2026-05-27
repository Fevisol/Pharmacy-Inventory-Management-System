package com.pharmacy.action;

import com.opensymphony.xwork2.ActionSupport;
import com.pharmacy.dao.UserDAO;
import com.pharmacy.model.User;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.interceptor.SessionAware;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class AdminAction extends ActionSupport implements SessionAware {

    private static final long serialVersionUID = 1L;

    // Session map
    private Map<String, Object> sessionMap;

    // Model for form data
    private User user;
    private List<User> userList;
    // Dashboard metrics
    private int totalUsers;
    private int totalMedicines;
    private int totalSales;
    private int lowStockCount;

    // Getters and setters
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<User> getUserList() {
        return userList;
    }
    public int getTotalUsers() { return totalUsers; }
    public int getTotalMedicines() { return totalMedicines; }
    public int getTotalSales() { return totalSales; }
    public int getLowStockCount() { return lowStockCount; }

    // Admin dashboard
    public String dashboard() {
        // Check if user is logged in and is admin
        if (!isAdmin()) {
            addActionError("Unauthorized access. Please log in as admin.");
            return LOGIN;
        }

        // Load data for dashboard
        UserDAO userDAO = new UserDAO();
        userList = userDAO.getAllUsers();
        // Metrics
        totalUsers = (userList != null ? userList.size() : 0);
        // Placeholders until DAOs exist for medicines/sales/stock
        totalMedicines = 0;
        totalSales = 0;
        lowStockCount = 0;

        return SUCCESS;
    }

    // Users page
    public String users() {
        if (!isAdmin()) {
            addActionError("Unauthorized access. Please log in as admin.");
            return LOGIN;
        }
        // Load users list for the page
        UserDAO userDAO = new UserDAO();
        userList = userDAO.getAllUsers();
        return SUCCESS;
    }

    // Medicines page (placeholder)
    public String medicines() {
        if (!isAdmin()) {
            addActionError("Unauthorized access. Please log in as admin.");
            return LOGIN;
        }
        return SUCCESS;
    }

    // Sales page (placeholder)
    public String sales() {
        if (!isAdmin()) {
            addActionError("Unauthorized access. Please log in as admin.");
            return LOGIN;
        }
        return SUCCESS;
    }

    // Reports page (placeholder)
    public String reports() {
        if (!isAdmin()) {
            addActionError("Unauthorized access. Please log in as admin.");
            return LOGIN;
        }
        return SUCCESS;
    }

    // Edit user - load user data for editing
    public String editUser() {
        try {
            // Log incoming request
            System.out.println("[AdminAction.editUser] Called. Incoming user: " + (user != null ? user.getId() : "null"));
            // Fallback: extract id from request if binding failed
            ensureUserIdFromRequest();
            if (!isAdmin()) {
                if (isAjaxRequest()) {
                    try {
                        HttpServletResponse response = ServletActionContext.getResponse();
                        // Always 200 for AJAX to avoid container error pages
                        response.setContentType("application/json");
                        response.setCharacterEncoding("UTF-8");
                        response.getWriter().write("{\"success\":false,\"message\":\"Unauthorized access. Please log in as admin.\"}");
                        return null;
                    } catch (IOException ioe) {
                        ioe.printStackTrace();
                        return ERROR;
                    }
                }
                return LOGIN;
            }

            if (user != null && user.getId() > 0) {
                UserDAO userDAO = new UserDAO();
                User userToEdit = userDAO.getUserById(user.getId());
                if (userToEdit != null) {
                    // For AJAX requests, return JSON response
                    if (isAjaxRequest()) {
                        try {
                            String json = "{\"success\":true,\"user\":{\"id\":" + userToEdit.getId() +
                                    ",\"fullName\":\"" + (userToEdit.getFullName() != null ? userToEdit.getFullName().replace("\"", "\\\"") : "") + "\"" +
                                    ",\"username\":\"" + (userToEdit.getUsername() != null ? userToEdit.getUsername().replace("\"", "\\\"") : "") + "\"" +
                                    ",\"email\":\"" + (userToEdit.getEmail() != null ? userToEdit.getEmail().replace("\"", "\\\"") : "") + "\"" +
                                    ",\"role\":\"" + (userToEdit.getRole() != null ? userToEdit.getRole().replace("\"", "\\\"") : "") + "\"}}";

                            HttpServletResponse response = ServletActionContext.getResponse();
                            response.setContentType("application/json");
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write(json);
                            return null;
                        } catch (IOException e) {
                            e.printStackTrace();
                            return ERROR;
                        }
                    } else {
                        // For non-AJAX requests, set the user and return success
                        this.user = userToEdit;
                        return SUCCESS;
                    }
                } else {
                    addActionError("User not found.");
                    if (isAjaxRequest()) {
                        try {
                            HttpServletResponse response = ServletActionContext.getResponse();
                            // Always 200 for AJAX to avoid container error pages
                            response.setContentType("application/json");
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write("{\"success\":false,\"message\":\"User not found.\"}");
                            return null;
                        } catch (IOException ioe) {
                            ioe.printStackTrace();
                            return ERROR;
                        }
                    }
                    return ERROR;
                }
            } else {
                addActionError("Invalid user ID.");
                if (isAjaxRequest()) {
                    try {
                        HttpServletResponse response = ServletActionContext.getResponse();
                        // Always 200 for AJAX to avoid container error pages
                        response.setContentType("application/json");
                        response.setCharacterEncoding("UTF-8");
                        response.getWriter().write("{\"success\":false,\"message\":\"Invalid user ID.\"}");
                        return null;
                    } catch (IOException ioe) {
                        ioe.printStackTrace();
                        return ERROR;
                    }
                }
                return ERROR;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            if (isAjaxRequest()) {
                try {
                    HttpServletResponse response = ServletActionContext.getResponse();
                    // Always 200 for AJAX to avoid container error pages
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    String msg = ex.getMessage() != null ? ex.getMessage().replace("\"", "\\\"") : "Server error";
                    response.getWriter().write("{\"success\":false,\"message\":\"" + msg + "\"}");
                    return null;
                } catch (IOException ioe) {
                    ioe.printStackTrace();
                    return ERROR;
                }
            }
            addActionError("Unexpected error: " + ex.getMessage());
            return ERROR;
        }
    }

    // Helper method to check if request is AJAX
    private boolean isAjaxRequest() {
        String header = ServletActionContext.getRequest().getHeader("X-Requested-With");
        return "XMLHttpRequest".equals(header);
    }

    // Add new user
    public String addUser() {
        try {
            if (!isAdmin()) {
                addActionError("Unauthorized access: Admin privileges required");
                return LOGIN;
            }

            if (user == null) {
                addActionError("User object is null");
                return INPUT;
            }

            // Log the user details being added
            System.out.println("Attempting to add user: " + user.getUsername() + ", Email: " + user.getEmail());

            // Set a default salt value since we're using plain text passwords
            user.setSalt("default_salt_value");

            // Validate required fields
            if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
                    user.getPassword() == null || user.getPassword().trim().isEmpty() ||
                    user.getFullName() == null || user.getFullName().trim().isEmpty() ||
                    user.getRole() == null) {

                addActionError("All fields are required");
                return INPUT;
            }

            // Check if username already exists
            UserDAO userDAO = new UserDAO();
            if (userDAO.getUserByUsername(user.getUsername()) != null) {
                addActionError("Username already exists");
                return INPUT;
            }

            // Try to create the user
            boolean success = userDAO.createUser(user);

            if (success) {
                System.out.println("User added successfully: " + user.getUsername());
                addActionMessage("User added successfully!");
                return SUCCESS;
            } else {
                System.out.println("Failed to add user to database: " + user.getUsername());
                addActionError("Failed to add user. Please check the logs for details.");
                return ERROR;
            }

        } catch (Exception e) {
            System.err.println("Error in addUser: " + e.getMessage());
            e.printStackTrace();
            addActionError("An unexpected error occurred: " + e.getMessage());
            return ERROR;
        }
    }

    // Update user
    public String updateUser() {
        System.out.println("[AdminAction.updateUser] Called. Incoming user: " + (user != null ? (user.getId() + ", username=" + user.getUsername()) : "null"));
        if (!isAdmin()) {
            return LOGIN;
        }

        if (user != null && user.getId() > 0) {
            UserDAO userDAO = new UserDAO();
            if (userDAO.updateUser(user)) {
                addActionMessage("User updated successfully!");
                return SUCCESS;
            } else {
                addActionError("Failed to update user. Please try again.");
                return ERROR;
            }
        }

        return INPUT;
    }

    // Delete user
    public String deleteUser() {
        try {
            System.out.println("[AdminAction.deleteUser] Called. Incoming user: " + (user != null ? user.getId() : "null"));
            // Fallback: extract id from request if binding failed
            ensureUserIdFromRequest();
            if (!isAdmin()) {
                if (isAjaxRequest()) {
                    try {
                        HttpServletResponse response = ServletActionContext.getResponse();
                        // Always 200 for AJAX to avoid container error pages
                        response.setContentType("application/json");
                        response.setCharacterEncoding("UTF-8");
                        response.getWriter().write("{\"success\":false,\"message\":\"Unauthorized access. Please log in as admin.\"}");
                        return null;
                    } catch (IOException ioe) {
                        ioe.printStackTrace();
                        return ERROR;
                    }
                }
                return LOGIN;
            }

            if (user != null && user.getId() > 0) {
                UserDAO userDAO = new UserDAO();
                boolean deleted = userDAO.deleteUser(user.getId());
                System.out.println("[AdminAction.deleteUser] Deletion result for ID=" + user.getId() + ": " + deleted);
                if (isAjaxRequest()) {
                    try {
                        HttpServletResponse response = ServletActionContext.getResponse();
                        response.setContentType("application/json");
                        response.setCharacterEncoding("UTF-8");
                        if (deleted) {
                            response.getWriter().write("{\"success\":true}");
                        } else {
                            response.getWriter().write("{\"success\":false,\"message\":\"Failed to delete user. Please try again.\"}");
                        }
                        return null;
                    } catch (IOException ioe) {
                        ioe.printStackTrace();
                        return ERROR;
                    }
                } else {
                    if (deleted) {
                        addActionMessage("User deleted successfully!");
                        return SUCCESS;
                    } else {
                        addActionError("Failed to delete user. Please try again.");
                        return ERROR;
                    }
                }
            }

            if (isAjaxRequest()) {
                try {
                    HttpServletResponse response = ServletActionContext.getResponse();
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    response.getWriter().write("{\"success\":false,\"message\":\"Invalid user ID.\"}");
                    return null;
                } catch (IOException ioe) {
                    ioe.printStackTrace();
                    return ERROR;
                }
            }

            return ERROR;
        } catch (Exception ex) {
            ex.printStackTrace();
            if (isAjaxRequest()) {
                try {
                    HttpServletResponse response = ServletActionContext.getResponse();
                    // Always 200 for AJAX to avoid container error pages
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    String msg = ex.getMessage() != null ? ex.getMessage().replace("\"", "\\\"") : "Server error";
                    response.getWriter().write("{\"success\":false,\"message\":\"" + msg + "\"}");
                    return null;
                } catch (IOException ioe) {
                    ioe.printStackTrace();
                    return ERROR;
                }
            }
            addActionError("Unexpected error: " + ex.getMessage());
            return ERROR;
        }
    }

    // Helper method to check if current user is admin
    private boolean isAdmin() {
        if (sessionMap == null || sessionMap.get("user") == null) {
            return false;
        }
        User currentUser = (User) sessionMap.get("user");
        return "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    // Ensure user and id are populated from request parameters if not bound
    private void ensureUserIdFromRequest() {
        try {
            if (this.user == null) {
                this.user = new User();
            }
            if (this.user.getId() <= 0) {
                HttpServletRequest req = ServletActionContext.getRequest();
                String idStr = req.getParameter("user.id");
                if (idStr == null || idStr.trim().isEmpty()) {
                    idStr = req.getParameter("id");
                }
                if (idStr != null && !idStr.trim().isEmpty()) {
                    try {
                        int parsed = Integer.parseInt(idStr.trim());
                        this.user.setId(parsed);
                        System.out.println("[AdminAction.ensureUserIdFromRequest] Parsed id=" + parsed);
                    } catch (NumberFormatException nfe) {
                        System.out.println("[AdminAction.ensureUserIdFromRequest] Invalid id format: " + idStr);
                    }
                } else {
                    System.out.println("[AdminAction.ensureUserIdFromRequest] No id parameter found");
                }
            }
        } catch (Exception e) {
            System.out.println("[AdminAction.ensureUserIdFromRequest] Error: " + e.getMessage());
        }
    }

    // SessionAware implementation
    @Override
    public void setSession(Map<String, Object> session) {
        this.sessionMap = session;
    }

    // Input validation for add/update user
    @Override
    public void validate() {
        // Only validate for addUser and updateUser actions to avoid blocking AJAX delete/edit
        String uri = null;
        try {
            uri = ServletActionContext.getRequest().getRequestURI();
        } catch (Exception ignored) {}
        if (uri == null || !(uri.endsWith("/admin/addUser") || uri.endsWith("/admin/updateUser"))) {
            return; // Skip validation for other actions (e.g., deleteUser, editUser)
        }

        if (user != null) {
            if (user.getFullName() == null || user.getFullName().trim().isEmpty()) {
                addFieldError("user.fullName", "Full name is required");
            }
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                addFieldError("user.username", "Username is required");
            }
            if (user.getRole() == null || (!"ADMIN".equalsIgnoreCase(user.getRole())
                    && !"PHARMACIST".equalsIgnoreCase(user.getRole()))) {
                addFieldError("user.role", "Invalid role");
            }
            if (user.getEmail() != null && !user.getEmail().trim().isEmpty()
                    && !user.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                addFieldError("user.email", "Invalid email format");
            }
        }
    }
}
