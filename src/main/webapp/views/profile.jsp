<%@ page contentType="text/html; charset=UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ page import="Entity.User"%>
<%
User u = (User) request.getAttribute("user");
String ctx = request.getContextPath();
request.setAttribute("title", "Profile");

// xác định trang trở về theo role
String backUrl = (u != null && u.getRoleId() == 3) 
    ? (ctx + "/admin/users")   // admin -> quản lý users
    : (ctx + "/home");         // user thường -> home
%>

<!DOCTYPE html>
<html>
<head>
<title>Thông tin cá nhân</title>
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
	rel="stylesheet" />
<style>
body {
	background: #f8f9fa;
}

.card {
	border: none;
	box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
	border-radius: 10px;
}

.card h3 {
	color: #34495e;
}

.form-label {
	font-weight: 500;
}
</style>
</head>
<body>

	<div class="container py-5" style="max-width: 600px">
		<div class="card p-4">
			<h3 class="mb-4 text-center">Thông tin cá nhân</h3>

			<form method="post" action="<%=ctx%>/profile"
				enctype="multipart/form-data">
				<div class="mb-3">
					<label class="form-label">Full name</label> <input name="fullName"
						class="form-control" value="<%=u != null ? u.getFullName() : ""%>"
						required>
				</div>

				<div class="mb-3">
					<label class="form-label">Phone</label> <input name="phone"
						class="form-control" value="<%=u != null ? u.getPhone() : ""%>">
				</div>

				<div class="mb-3">
					<label class="form-label">Ảnh đại diện</label> <input type="file"
						name="image" accept="image/*" class="form-control" id="imageInput">

					<div class="mt-3 text-center">
						<c:choose>
							<c:when test="${not empty user.image}">
								<img id="avatarPreview"
									src="${pageContext.request.contextPath}/uploads/${user.image}"
									alt="Avatar" class="rounded-circle"
									style="width: 120px; height: 120px; object-fit: cover;">
							</c:when>
							<c:otherwise>
								<img id="avatarPreview"
									src="https://via.placeholder.com/120?text=avatar" alt="Avatar"
									class="rounded-circle"
									style="width: 120px; height: 120px; object-fit: cover;">
							</c:otherwise>
						</c:choose>
					</div>
				</div>

				<script>
  // xem trước ảnh ngay khi chọn
  const input = document.getElementById('imageInput');
  const preview = document.getElementById('avatarPreview');
  input?.addEventListener('change', e => {
    const f = e.target.files && e.target.files[0];
    if (!f) return;
    preview.src = URL.createObjectURL(f);
  });
</script>


				<div class="d-flex justify-content-between">
					<a href="<%=backUrl%>" class="btn btn-secondary">← Trở về</a>
					<button class="btn btn-primary">Lưu thay đổi</button>
				</div>
			</form>
		</div>
	</div>

	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
