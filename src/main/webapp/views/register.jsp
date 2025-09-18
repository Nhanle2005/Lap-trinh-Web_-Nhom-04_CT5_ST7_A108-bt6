<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%
request.setAttribute("title", "Register");
%>

<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
	rel="stylesheet">
</head>
<body class="bg-light">
	<div class="container py-5" style="max-width: 480px;">
		<div class="card shadow-sm">
			<div class="card-body">
				<h3 class="mb-3 text-center">Đăng ký tài khoản</h3>

				<%
				String error = (String) request.getAttribute("error");
				String message = (String) request.getAttribute("message");
				if (error != null) {
				%>
				<div class="alert alert-danger"><%=error%></div>
				<%
				} else if (message != null) {
				%>
				<div class="alert alert-success"><%=message%></div>
				<%
				}
				%>

				<form method="post" action="<%=request.getContextPath()%>/register"
					autocomplete="off">
					<div class="mb-3">
						<label class="form-label">Username</label> <input name="username"
							class="form-control" required>
					</div>
					<div class="mb-3">
						<label class="form-label">Email</label> <input name="email"
							type="email" class="form-control" required>
					</div>
					<div class="mb-3">
						<label class="form-label">Full name</label> <input name="fullName"
							class="form-control">
					</div>
					<div class="mb-3">
						<label class="form-label">Phone</label> <input name="phone"
							class="form-control" pattern="\+?\d{8,15}">
					</div>
					<div class="mb-3">
						<label class="form-label">Password</label> <input name="password"
							type="password" minlength="6" class="form-control" required>
					</div>
					<div class="mb-3">
						<label class="form-label">Confirm password</label> <input
							name="confirm" type="password" minlength="6" class="form-control"
							required>
					</div>
					<button class="btn btn-success w-100">Tạo tài khoản</button>
				</form>


				<div class="text-center mt-3">
					Đã có tài khoản? <a href="<%=request.getContextPath()%>/login">Đăng nhập</a>
				</div>
			</div>
		</div>
	</div>
</body>
</html>
