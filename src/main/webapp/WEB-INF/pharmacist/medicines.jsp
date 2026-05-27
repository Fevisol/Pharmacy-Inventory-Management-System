<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Medicines - Pharmacist</title>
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
            <li><a href="<s:url action='dashboard' namespace='/pharmacist'/>"><i class="fas fa-tachometer-alt"></i> Dashboard</a></li>
            <li><a class="active" href="<s:url action='medicines' namespace='/pharmacist'/>"><i class="fas fa-pills"></i> Medicines</a></li>
            <li><a href="<s:url action='sales' namespace='/pharmacist'/>"><i class="fas fa-shopping-cart"></i> Sales</a></li>
            <li><a href="<s:url action='stock' namespace='/pharmacist'/>"><i class="fas fa-boxes"></i> Stock</a></li>
            <li><a href="<s:url action='logout' namespace='/'/>"><i class="fas fa-sign-out-alt"></i> Logout</a></li>
        </ul>
    </aside>

    <!-- Main Content -->
    <main class="main-content pharm">
        <div class="header">
            <h2><i class="fas fa-pills"></i> Medicines</h2>
            <div class="user-info">
                <span>Welcome, <s:property value="#session.user.fullName" /></span>
            </div>
        </div>

        <div class="content-body">
            <s:if test="hasActionErrors()">
                <div class="alert alert-error">
                    <i class="fas fa-exclamation-circle"></i>
                    <s:actionerror />
                </div>
            </s:if>
            <s:if test="hasActionMessages()">
                <div class="alert alert-success">
                    <i class="fas fa-check-circle"></i>
                    <s:actionmessage />
                </div>
            </s:if>

            <div class="toolbar" style="display:flex; gap:12px; align-items:center; margin-bottom:16px;">
                <s:form action="medicines" namespace="/pharmacist" method="get" cssClass="form-inline" theme="simple">
                    <input type="text" name="searchTerm" value="<s:property value='searchTerm'/>" placeholder="Search by name" class="form-control" style="padding:8px 10px;" />
                    <button type="submit" class="btn btn-primary" style="margin-left:8px;">
                        <i class="fas fa-search"></i> Search
                    </button>
                    <a href="<s:url action='medicines' namespace='/pharmacist'/>" class="btn btn-secondary" style="margin-left:8px;">Clear</a>
                </s:form>
                <a href="<s:url action='addMedicine' namespace='/pharmacist'/>" class="btn btn-success" style="margin-left:auto;">
                    <i class="fas fa-plus"></i> Add Medicine
                </a>
            </div>

            <div class="card">
                <div class="card-content">
                    <div class="table-responsive">
                        <table class="table" style="width:100%; border-collapse:collapse;">
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>Name</th>
                                <th>Qty</th>
                                <th>Threshold</th>
                                <th>Selling</th>
                                <th>Expiry</th>
                                <th>Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <s:if test="medicines == null || medicines.isEmpty()">
                                <tr><td colspan="7" style="text-align:center; padding:12px;">No medicines found.</td></tr>
                            </s:if>
                            <s:iterator value="medicines" var="m">
                                <tr>
                                    <td><s:property value="#m.id"/></td>
                                    <td>
                                        <strong><s:property value="#m.name"/></strong><br/>
                                        <small><s:property value="#m.manufacturer"/></small>
                                    </td>
                                    <td><s:property value="#m.quantity"/></td>
                                    <td><s:property value="#m.threshold"/></td>
                                    <td>$<s:property value="#m.sellingPrice"/></td>
                                    <td><s:property value="#m.expiryDate"/></td>
                                    <td>
                                        <a class="btn btn-sm btn-primary" href="<s:url action='editMedicine' namespace='/pharmacist'><s:param name='id' value='%{#m.id}'/></s:url>"><i class="fas fa-edit"></i> Edit</a>
                                        <s:form action="restock" namespace="/pharmacist" method="post" cssClass="form-inline" theme="simple" style="display:inline-flex; gap:6px; margin-left:6px;">
                                            <input type="hidden" name="id" value="<s:property value='#m.id'/>"/>
                                            <input type="number" min="1" name="restockAmount" placeholder="Amt" style="width:80px; padding:6px;"/>
                                            <button type="submit" class="btn btn-sm btn-secondary"><i class="fas fa-plus"></i> Restock</button>
                                        </s:form>
                                    </td>
                                </tr>
                            </s:iterator>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

        </div>
    </main>
</div>

</body>
</html>

