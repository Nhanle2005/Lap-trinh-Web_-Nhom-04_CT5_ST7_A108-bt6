<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html><head><title>Lỗi</title></head>
<body>
  <h2 style="color:#c00">Có lỗi xảy ra</h2>
  <p>${error}</p>
  <p><a href="${pageContext.request.contextPath}/admin/home">Quay lại Admin</a></p>
</body></html>
