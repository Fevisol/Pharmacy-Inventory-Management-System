<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Upload Document - Pharmacist</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <link rel="stylesheet" href="<s:url value='/assets/css/admin.css'/>">
</head>
<body>
<div class="dashboard-container">
    <aside class="sidebar">
        <div class="logo">
            <h3>Pharmacy</h3>
            <p>Inventory System</p>
        </div>
        <ul class="sidebar-menu">
            <li><a href="<s:url action='dashboard' namespace='/pharmacist'/>"><i class="fas fa-tachometer-alt"></i> Dashboard</a></li>
            <li><a href="<s:url action='medicines' namespace='/pharmacist'/>"><i class="fas fa-pills"></i> Medicines</a></li>
            <li><a href="<s:url action='sales' namespace='/pharmacist'/>"><i class="fas fa-shopping-cart"></i> Sales</a></li>
            <li><a href="<s:url action='stock' namespace='/pharmacist'/>"><i class="fas fa-boxes"></i> Stock</a></li>
            <li><a href="<s:url action='logout' namespace='/'/>"><i class="fas fa-sign-out-alt"></i> Logout</a></li>
        </ul>
    </aside>

    <main class="main-content pharm">
        <div class="header">
            <h2>Upload Document</h2>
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

            <div class="card" style="max-width:600px;">
                <div class="card-content">
                    <h3 style="margin-bottom: 12px;">Upload Prescription / Document</h3>
                    <s:form action="uploadDocument" namespace="/pharmacist" method="post" enctype="multipart/form-data">
                        <div class="form-group" style="margin-bottom: 12px;">
                            <label for="file">Choose file (PDF/JPG/PNG)</label>
                            <s:file name="upload" id="file" />
                        </div>
                        <div class="form-group" style="margin-bottom: 12px;">
                            <label for="medicineId">Link to Medicine (optional)</label>
                            <s:textfield name="medicineId" id="medicineId" />
                        </div>
                        <s:submit cssClass="btn btn-primary" value="Upload" />
                    </s:form>
                </div>
            </div>
        </div>
    </main>
</div>
</body>
</html>
