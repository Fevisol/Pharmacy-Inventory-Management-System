package com.pharmacy.action;

import com.opensymphony.xwork2.ActionSupport;
import com.pharmacy.model.User;
import com.pharmacy.model.Medicine;
import com.pharmacy.model.Category;
import com.pharmacy.dao.MedicineDAO;
import com.pharmacy.dao.CategoryDAO;
import com.pharmacy.dao.SalesDAO;
import org.apache.struts2.interceptor.SessionAware;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

public class PharmacistAction extends ActionSupport implements SessionAware {

    private static final long serialVersionUID = 1L;

    // ===== Session =====
    private Map<String, Object> sessionMap;
    @Override public void setSession(Map<String, Object> session) { this.sessionMap = session; }

    private boolean isPharmacist() {
        if (sessionMap == null || sessionMap.get("user") == null) return false;
        Object u = sessionMap.get("user");
        if (u instanceof User) {
            return "PHARMACIST".equalsIgnoreCase(((User) u).getRole());
        }
        try { // fallback if different User impl is in session
            String role = (String) u.getClass().getMethod("getRole").invoke(u);
            return role != null && "PHARMACIST".equalsIgnoreCase(role);
        } catch (Exception e) { return false; }
    }

    // ===== Dashboard metrics (Sprint 3) =====
    private int totalMedicines;
    private int totalSales;          // kept for compatibility with some JSPs
    private int lowStockCount;       // kept for compatibility with some JSPs
    private int todaysSales;         // shown in senior dashboard
    private int lowStockItems;       // shown in senior dashboard
    private int pendingPrescriptions; // placeholder (0)

    public int getTotalMedicines() { return totalMedicines; }
    public int getTotalSales() { return totalSales; }
    public int getLowStockCount() { return lowStockCount; }
    public int getTodaysSales() { return todaysSales; }
    public int getLowStockItems() { return lowStockItems; }
    public int getPendingPrescriptions() { return pendingPrescriptions; }

    // ===== Page data =====
    private List<Medicine> medicines;
    private List<Medicine> lowStockList;   // Sprint 3 Stock page
    private List<Category> categories;     // for add/edit forms
    private Medicine medicine;

    public List<Medicine> getMedicines() { return medicines; }
    public List<Medicine> getLowStockList() { return lowStockList; }
    public List<Category> getCategories() { return categories; }
    public Medicine getMedicine() { return medicine; }
    public void setMedicine(Medicine medicine) { this.medicine = medicine; }

    // ===== Form / query params =====
    private String searchTerm; // Sprint 3 search
    private int id;            // for edit / restock
    private int restockAmount; // Sprint 3 restock

    public void setSearchTerm(String searchTerm) { this.searchTerm = searchTerm; }
    public String getSearchTerm() { return searchTerm; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRestockAmount() { return restockAmount; }
    public void setRestockAmount(int restockAmount) { this.restockAmount = restockAmount; }

    // ===== Upload fields (senior’s pattern; saving to disk only) =====
    private File upload;
    private String uploadContentType;
    private String uploadFileName;
    private int medicineId; // optional association (not persisted in DB per senior)

    public void setUpload(File upload) { this.upload = upload; }
    public void setUploadContentType(String uploadContentType) { this.uploadContentType = uploadContentType; }
    public void setUploadFileName(String uploadFileName) { this.uploadFileName = uploadFileName; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }

    // ===== DAOs =====
    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final SalesDAO salesDAO = new SalesDAO();

    // ==========================
    // Sprint 3: Dashboard
    // ==========================
    public String dashboard() {
        if (!isPharmacist()) { addActionError("Unauthorized access. Please log in as a pharmacist."); return LOGIN; }
        totalMedicines = medicineDAO.countAll();
        todaysSales = salesDAO.countTodaySales();
        lowStockItems = medicineDAO.countLowStock(10);
        // keep originals for JSPs that expect these names
        totalSales = todaysSales;
        lowStockCount = lowStockItems;
        pendingPrescriptions = 0;
        return SUCCESS;
    }

    // ==========================
    // Medicines list (+ Search)
    // ==========================
    public String medicines() {
        if (!isPharmacist()) { addActionError("Unauthorized access. Please log in as a pharmacist."); return LOGIN; }
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            medicines = medicineDAO.searchByName(searchTerm.trim());
        } else {
            medicines = medicineDAO.listAll();
        }
        return SUCCESS;
    }

    // ==========================
    // Add / Save medicine
    // ==========================
    public String addMedicine() {
        if (!isPharmacist()) { addActionError("Unauthorized access."); return LOGIN; }
        categories = categoryDAO.getAll();
        medicine = new Medicine();
        try { medicine.setThreshold(10); } catch (Exception ignore) {}
        return SUCCESS;
    }

    public String saveMedicine() {
        if (!isPharmacist()) { addActionError("Unauthorized access."); return LOGIN; }
        if (medicine == null || medicine.getName() == null || medicine.getName().trim().isEmpty()) {
            addActionError("Name is required.");
            categories = categoryDAO.getAll();
            return INPUT;
        }
        boolean ok = medicineDAO.insert(medicine);
        if (ok) { addActionMessage("Medicine added successfully."); return SUCCESS; }
        addActionError("Failed to add medicine.");
        categories = categoryDAO.getAll();
        return ERROR;
    }

    // ==========================
    // Edit / Update medicine
    // ==========================
    public String editMedicine() {
        if (!isPharmacist()) { addActionError("Unauthorized access."); return LOGIN; }
        medicine = medicineDAO.findById(id);
        if (medicine == null) { addActionError("Medicine not found."); return ERROR; }
        categories = categoryDAO.getAll();
        return SUCCESS;
    }

    public String updateMedicine() {
        if (!isPharmacist()) { addActionError("Unauthorized access."); return LOGIN; }
        if (medicine == null || medicine.getId() == 0) {
            addActionError("Invalid medicine data.");
            categories = categoryDAO.getAll();
            return INPUT;
        }
        boolean ok = medicineDAO.update(medicine);
        if (ok) { addActionMessage("Medicine updated successfully."); return SUCCESS; }
        addActionError("Failed to update medicine.");
        categories = categoryDAO.getAll();
        return ERROR;
    }

    // ==========================
    // Sprint 3: Restock
    // ==========================
    public String restock() {
        if (!isPharmacist()) { addActionError("Unauthorized access."); return LOGIN; }
        if (restockAmount <= 0) { addActionError("Restock amount must be positive."); return INPUT; }
        User currentUser = (User) sessionMap.get("user");
        boolean ok = medicineDAO.restock(id, restockAmount, currentUser.getId());
        if (ok) { addActionMessage("Restocked successfully."); return SUCCESS; }
        addActionError("Failed to restock.");
        return ERROR;
    }

    // ==========================
    // Sprint 3: Stock page (low stock)
    // ==========================
    public String stock() {
        if (!isPharmacist()) { addActionError("Unauthorized access. Please log in as a pharmacist."); return LOGIN; }
        lowStockList = medicineDAO.listLowStock(10);
        return SUCCESS;
    }

    // ==========================
    // Simple stubs (Sales / Profile)
    // ==========================
    public String sales() {
        if (!isPharmacist()) { addActionError("Unauthorized access. Please log in as a pharmacist."); return LOGIN; }
        return SUCCESS;
    }

    public String profile() {
        if (!isPharmacist()) { addActionError("Unauthorized access. Please log in as a pharmacist."); return LOGIN; }
        return SUCCESS;
    }

    // ==========================
    // Upload (per senior: save to disk only)
    // ==========================
    public String upload() {
        if (!isPharmacist()) { addActionError("Unauthorized access."); return LOGIN; }
        return SUCCESS;
    }

    public String uploadDocument() {
        if (!isPharmacist()) { addActionError("Unauthorized access."); return LOGIN; }
        try {
            if (upload == null) {
                addActionError("No file selected.");
                return INPUT;
            }
            String ct = uploadContentType != null ? uploadContentType.toLowerCase() : "";
            if (!(ct.contains("pdf") || ct.contains("jpeg") || ct.contains("jpg") || ct.contains("png"))) {
                addActionError("Only PDF, JPG, PNG are allowed.");
                return INPUT;
            }
            Path uploadsDir = new File("uploads").toPath();
            Files.createDirectories(uploadsDir);
            Path target = uploadsDir.resolve(System.currentTimeMillis() + "_" +
                    (uploadFileName != null ? uploadFileName : "document"));
            Files.copy(upload.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            addActionMessage("File uploaded successfully.");
            return SUCCESS;
        } catch (Exception ex) {
            addActionError("Upload failed: " + ex.getMessage());
            return ERROR;
        }
    }
}
