<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page import="Entity.User" %>
<%
  request.setAttribute("title", "User Home");
  User u = (User) session.getAttribute("AUTH_USER"); // set ở LoginController
  String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
  <title>Trang chủ User</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
  <style>
    body { background:#f4f6f9; }
    .user-card {
      max-width:600px; margin:auto; margin-top:60px;
      border:none; border-radius:16px; box-shadow:0 8px 20px rgba(0,0,0,.12);
    }
    .avatar {
      width:120px; height:120px; border-radius:50%; object-fit:cover;
      border:4px solid #fff; box-shadow:0 4px 12px rgba(0,0,0,.15);
    }
    .info p { margin-bottom:6px; }
  </style>
</head>
<body>

<div class="container">
  <% if (u != null) { %>
    <div class="card user-card p-4 text-center">
      <div class="d-flex flex-column align-items-center">
        <%
          String img = (u.getImage() != null && !u.getImage().isBlank())
              ? (ctx+"/uploads/"+u.getImage())
              : "https://via.placeholder.com/150x150?text=Avatar";
        %>
        <img src="<%= img %>" alt="avatar" class="avatar mb-3">
        <h4 class="fw-bold"><%= u.getFullName() != null ? u.getFullName() : u.getUsername() %></h4>
        <span class="text-muted"><%= u.getEmail() != null ? u.getEmail() : "" %></span>
      </div>

      <div class="info text-start mt-4">
        <p><strong>Username:</strong> <%= u.getUsername() %></p>
        <p><strong>Phone:</strong> <%= u.getPhone() != null ? u.getPhone() : "—" %></p>
      </div>

      <div class="d-flex justify-content-center gap-2 mt-4">
        <a class="btn btn-primary" href="<%=ctx%>/profile">
          <i class="bi bi-pencil"></i> Chỉnh sửa Profile
        </a>
        <a class="btn btn-danger" href="<%=ctx%>/logout">
          <i class="bi bi-box-arrow-right"></i> Đăng xuất
        </a>
      </div>
    </div>
  <% } else { %>
    <div class="text-center mt-5">
      <p class="text-danger fs-5">Bạn chưa đăng nhập!</p>
      <a class="btn btn-outline-primary" href="<%=ctx%>/login">Đăng nhập</a>
    </div>
  <% } %>
</div>

<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
