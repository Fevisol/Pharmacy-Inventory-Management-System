<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Pharmacist Dashboard - Pharmacy Inventory Management System</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <link rel="stylesheet" href="<s:url value='/assets/css/admin.css'/>">
</head>
<body>
<div class="dashboard-container">
    <!-- Sidebar -->
    <aside class="sidebar">
        <div class="logo">
            <h3>Pharmacy</h3>
            <p>Inventory System</p>
        </div>

        <ul class="sidebar-menu">
            <li>
                <a href="<s:url action='dashboard' namespace='/pharmacist'/>" class="active">
                    <i class="fas fa-tachometer-alt"></i>
                    Dashboard
                </a>
            </li>
            <li>
                <a href="<s:url action='medicines' namespace='/pharmacist'/>">
                    <i class="fas fa-pills"></i>
                    Medicines
                </a>
            </li>
            <li>
                <a href="<s:url action='sales' namespace='/pharmacist'/>">
                    <i class="fas fa-shopping-cart"></i>
                    Sales
                </a>
            </li>
            <li>
                <a href="<s:url action='stock' namespace='/pharmacist'/>">
                    <i class="fas fa-boxes"></i>
                    Stock
                </a>
            </li>
            <li>
                <a href="<s:url action='logout' namespace='/'/>">
                    <i class="fas fa-sign-out-alt"></i>
                    Logout
                </a>
            </li>
        </ul>
    </aside>

    <!-- Main Content -->
    <main class="main-content pharm">
        <div class="header">
            <h2>Pharmacy Dashboard</h2>
            <div class="user-info">
                <span>Welcome, <s:property value="#session.user.fullName" /></span>
                <div class="dropdown">
                    <button class="btn btn-link">
                        <i class="fas fa-user-circle"></i> <i class="fas fa-chevron-down"></i>
                    </button>
                    <div class="dropdown-content">
                        <a href="<s:url action='profile' namespace='/pharmacist'/>"><i class="fas fa-user"></i> Profile</a>
                        <a href="#"><i class="fas fa-cog"></i> Settings</a>
                        <a href="<s:url action='logout' namespace='/'/>"><i class="fas fa-sign-out-alt"></i> Logout</a>
                    </div>
                </div>
            </div>
        </div>
        <s:if test="hasActionErrors()">
            <div class="alert alert-error">
                <i class="fas fa-exclamation-circle"></i>
                <s:actionerror />
            </div>
        </s:if>

        <div class="content-body">
            <div class="dashboard-summary">
                <div class="cards-section">
                    <div class="card medicine-card">
                        <div class="card-icon"><i class="fas fa-pills"></i></div>
                        <div class="card-content">
                            <h3><s:property value="totalMedicines" /></h3>
                            <p>Total Medicines</p>
                        </div>
                    </div>
                    <div class="card sales-card">
                        <div class="card-icon"><i class="fas fa-shopping-cart"></i></div>
                        <div class="card-content">
                            <h3><s:property value="todaysSales" /></h3>
                            <p>Today's Sales</p>
                        </div>
                    </div>
                    <div class="card low-stock-card">
                        <div class="card-icon"><i class="fas fa-exclamation-triangle"></i></div>
                        <div class="card-content">
                            <h3><s:property value="lowStockItems" /></h3>
                            <p>Low Stock Items</p>
                        </div>
                    </div>
                </div>
            </div>
            <div class="quick-links">
                <h2>Quick Links</h2>
                <a class="quick-link-item" href="<s:url action='medicines' namespace='/pharmacist'/>">
                    <i class="fas fa-pills"></i> Manage Medicines
                </a>
                <a class="quick-link-item" href="<s:url action='sales' namespace='/pharmacist'/>">
                    <i class="fas fa-cash-register"></i> New Sale
                </a>
                <a class="quick-link-item" href="<s:url action='stock' namespace='/pharmacist'/>">
                    <i class="fas fa-warehouse"></i> Stock
                </a>
                <a class="quick-link-item" href="<s:url action='upload' namespace='/pharmacist'/>">
                    <i class="fas fa-file-upload"></i> Upload Document
                </a>
            </div>
        </div>
    </main>
</div>

<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<script>
    $(document).ready(function() {
        // Initialize tooltips
        $('[data-toggle="tooltip"]').tooltip();

        // Handle new sale button click
        $('.btn-success').click(function() {
            // In a real application, this would open a new sale modal
            alert('New sale form would open here');
        });

        // Handle restock button clicks
        $('.btn-sm.btn-primary').click(function() {
            // In a real application, this would open a restock form
            const medicineName = $(this).closest('tr').find('td:eq(1)').text();
            alert('Restock form for: ' + medicineName);
        });
    });
</script>
</body>
</html>
