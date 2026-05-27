<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Pharmacy Inventory Management System - Login</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f4f4f4;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
        }
        .login-container {
            background: white;
            padding: 2rem;
            border-radius: 8px;
            box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
            width: 100%;
            max-width: 400px;
            text-align: center;
        }
        .login-header {
            margin-bottom: 2rem;
        }
        .login-header h1 {
            color: #2c3e50;
            margin: 0 0 0.5rem 0;
            font-size: 1.8rem;
        }
        .login-header p {
            color: #7f8c8d;
            margin: 0;
        }
        .form-group {
            margin-bottom: 1.5rem;
            text-align: left;
        }
        .form-group label {
            display: block;
            margin-bottom: 0.5rem;
            color: #2c3e50;
            font-weight: bold;
        }
        .form-group input {
            width: 100%;
            padding: 0.8rem;
            border: 1px solid #ddd;
            border-radius: 4px;
            font-size: 1rem;
            box-sizing: border-box;
        }
        .login-button {
            background-color: #3498db;
            color: white;
            border: none;
            padding: 0.8rem 2rem;
            border-radius: 4px;
            font-size: 1rem;
            cursor: pointer;
            width: 100%;
            transition: background-color 0.3s;
        }
        .login-button:hover {
            background-color: #2980b9;
        }
        .forgot-password {
            display: block;
            margin-top: 1rem;
            color: #7f8c8d;
            text-decoration: none;
            font-size: 0.9rem;
        }
        .error-message {
            color: #e74c3c;
            margin-bottom: 1rem;
            padding: 0.5rem;
            background-color: #fadbd8;
            border-radius: 4px;
            font-size: 0.9rem;
        }
    </style>
</head>
<body>
<div class="login-container">
    <div class="login-header">
        <h1>Pharmacy Inventory</h1>
        <p>Management System</p>
    </div>

    <s:if test="hasActionErrors()">
        <div class="error-message">
            <s:actionerror/>
        </div>
    </s:if>

    <s:form action="login" method="post" id="loginForm">
        <!-- Add hidden field to specify the method to call -->
        <input type="hidden" name="method:login" value="" />

        <div class="form-group">
            <label for="username">Username/Email</label>
            <input type="text" id="username" name="username" required>
        </div>

        <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password" required>
        </div>

        <button type="submit" class="login-button">LOGIN</button>

        <a href="#" class="forgot-password">Forgot Password?</a>
    </s:form>
</div>

<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<script>
    $(document).ready(function() {
        $('#loginForm').on('submit', function(e) {
            let isValid = true;
            const username = $('#username').val().trim();
            const password = $('#password').val().trim();

            if (!username) {
                isValid = false;
                alert('Please enter your username or email');
                return false;
            }

            if (!password) {
                isValid = false;
                alert('Please enter your password');
                return false;
            }

            return isValid;
        });
    });
</script>
</body>
</html>
