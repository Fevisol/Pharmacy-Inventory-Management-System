<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><s:if test="medicine != null && medicine.id > 0">Edit</s:if><s:else>Add</s:else> Medicine - Pharmacist</title>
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
            <h2>
                <i class="fas fa-pills"></i>
                <s:if test="medicine != null && medicine.id > 0">Edit</s:if><s:else>Add</s:else> Medicine
            </h2>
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

            <div class="card">
                <div class="card-content">
                    <s:if test="medicine != null && medicine.id > 0">
                        <s:form action="updateMedicine" namespace="/pharmacist" method="post">
                            <s:hidden name="medicine.id" value="%{medicine.id}"/>
                            <%@ include file="_medicine_fields.jspf" %>
                            <div class="form-actions" style="margin-top:12px; display:flex; gap:8px;">
                                <button type="submit" class="btn btn-primary"><i class="fas fa-save"></i> Update</button>
                                <a class="btn" href="<s:url action='medicines' namespace='/pharmacist'/>">Cancel</a>
                            </div>
                        </s:form>
                    </s:if>
                    <s:else>
                        <s:form action="saveMedicine" namespace="/pharmacist" method="post">
                            <%@ include file="_medicine_fields.jspf" %>
                            <div class="form-actions" style="margin-top:12px; display:flex; gap:8px;">
                                <button type="submit" class="btn btn-success"><i class="fas fa-plus"></i> Save</button>
                                <a class="btn" href="<s:url action='medicines' namespace='/pharmacist'/>">Cancel</a>
                            </div>
                        </s:form>
                    </s:else>
                </div>
            </div>

        </div>
    </main>
</div>

</body>
</html>

