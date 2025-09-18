<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% request.setAttribute("title","Forgot Password"); %>
<!DOCTYPE html>
<html>
<head>
  <title>Quên mật khẩu</title>
  <!-- Bootstrap 5 + Icons -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet"/>
  <style>
    body{
      min-height:100vh;
      display:flex;
      justify-content:center;
      align-items:center;
      background:linear-gradient(135deg,#eef2f7 0%, #d7e1ff 100%);
    }
    .auth-card{
      width:100%; max-width:480px;
      border:none; border-radius:14px;
      box-shadow:0 10px 24px rgba(0,0,0,.12);
    }
    .form-control{ border-radius:10px; }
    .btn-primary{ border-radius:10px; }
  </style>
</head>
<body>

<div class="card auth-card">
  <div class="card-body p-4 p-md-5">
    <h3 class="mb-3 text-center">Quên mật khẩu</h3>
    <p class="text-muted text-center mb-4">
      Nhập địa chỉ email đã đăng ký. Chúng tôi sẽ gửi hướng dẫn đặt lại mật khẩu.
    </p>

    <% String err=(String)request.getAttribute("error");
       String msg=(String)request.getAttribute("message"); %>
    <c:if test="<%= err != null %>">
      <div class="alert alert-danger d-flex align-items-center" role="alert">
        <i class="bi bi-x-circle me-2"></i><%= err %>
      </div>
    </c:if>
    <c:if test="<%= msg != null %>">
      <div class="alert alert-success d-flex align-items-center" role="alert">
        <i class="bi bi-check-circle me-2"></i><%= msg %>
      </div>
    </c:if>

    <form method="post" action="<%=request.getContextPath()%>/forgot" id="forgotForm" novalidate>
      <div class="mb-3">
        <label class="form-label">Email</label>
        <div class="input-group">
          <span class="input-group-text"><i class="bi bi-envelope"></i></span>
          <input name="email" type="email" class="form-control" placeholder="name@example.com" required autofocus>
        </div>
        <div class="form-text">Sử dụng email bạn đã đăng ký tài khoản.</div>
      </div>

      <button id="submitBtn" class="btn btn-primary w-100">
        <span class="btn-text">Lấy lại mật khẩu</span>
        <span class="spinner-border spinner-border-sm d-none ms-2" aria-hidden="true"></span>
      </button>
    </form>

    <div class="text-center mt-3">
      <a href="<%=request.getContextPath()%>/login" class="text-decoration-none">
        <i class="bi bi-arrow-left"></i> Quay lại đăng nhập
      </a>
    </div>
  </div>
</div>

<script>
  const form = document.getElementById('forgotForm');
  const btn  = document.getElementById('submitBtn');
  form.addEventListener('submit', function() {
    btn.disabled = true;
    btn.querySelector('.btn-text').textContent = 'Đang gửi...';
    btn.querySelector('.spinner-border').classList.remove('d-none');
  });
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
