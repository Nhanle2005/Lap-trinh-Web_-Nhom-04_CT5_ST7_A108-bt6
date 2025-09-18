<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<% request.setAttribute("title","Login"); %>
<!DOCTYPE html>
<html>
<head>
  <title>Đăng nhập</title>
  <!-- Bootstrap 5 -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
  <style>
    body {
      background: linear-gradient(135deg, #74ebd5 0%, #9face6 100%);
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    .card {
      border: none;
      border-radius: 12px;
      box-shadow: 0 8px 20px rgba(0,0,0,.15);
    }
    .form-control {
      border-radius: 8px;
    }
    .btn-primary {
      border-radius: 8px;
      background: #4e73df;
      border: none;
    }
    .btn-primary:hover {
      background: #3759c1;
    }
    .links a {
      margin: 0 6px;
      font-size: 0.9rem;
      text-decoration: none;
      color: #4e73df;
    }
    .links a:hover {
      text-decoration: underline;
    }
  </style>
</head>
<body>

<div class="container" style="max-width:420px;">
  <div class="card p-4">
    <div class="card-body">
      <h3 class="text-center mb-4">Đăng nhập</h3>

      <form method="post" action="<%=request.getContextPath()%>/login">
        <div class="mb-3">
          <label class="form-label">Username</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-person"></i></span>
            <input name="username" class="form-control" required>
          </div>
        </div>

        <div class="mb-3">
          <label class="form-label">Password</label>
          <div class="input-group">
            <span class="input-group-text"><i class="bi bi-lock"></i></span>
            <input name="password" type="password" class="form-control" required>
          </div>
        </div>

        <button class="btn btn-primary w-100">Login</button>
      </form>

      <% String error = (String) session.getAttribute("LOGIN_ERROR");
         if (error != null) { %>
        <div class="alert alert-danger mt-3"><%=error%></div>
        <% session.removeAttribute("LOGIN_ERROR"); } %>

      <div class="links mt-3 text-center">
        <a href="<%=request.getContextPath()%>/register">Đăng ký</a> | 
        <a href="<%=request.getContextPath()%>/forgot">Quên mật khẩu?</a>
      </div>
    </div>
  </div>
</div>

<!-- Bootstrap Icons -->
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css"/>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
