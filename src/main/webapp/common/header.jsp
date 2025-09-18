<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<% request.setAttribute("title","Trang chủ WEB"); %>

<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Trang chủ WEB</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <style>
    body { background:#f7f9fc; }
    .hero {
      background: linear-gradient(135deg,#4f46e5 0%, #22c55e 100%);
      color:#fff; border-radius:18px; padding:50px 30px;
      box-shadow: 0 12px 30px rgba(0,0,0,.08);
      text-align:center;
    }
  </style>
</head>
<body>

<div class="container py-5">
  <section class="hero">
    <h1 class="h3 mb-2">Xin chào 👋</h1>
    <p class="mb-0 opacity-75">Chào mừng bạn đến trang WEB.</p>
  </section>
</div>

</body>
</html>
