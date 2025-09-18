<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html>
<head>
  <title>Quản lý Users</title>
  <!-- Bootstrap 5 CDN -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
</head>
<body class="container py-3">

<!-- ===== Header: Admin info + logout ===== -->
<div class="d-flex justify-content-between align-items-center bg-light p-3 rounded mb-4">
  <div>
    Xin chào,
    <b><c:out value="${sessionScope.AUTH_USER.fullName != null ? sessionScope.AUTH_USER.fullName : sessionScope.AUTH_USER.username}"/></b>
    — <small><c:out value="${sessionScope.AUTH_USER.email}"/></small>
    <c:if test="${not empty sessionScope.AUTH_USER.roleId}">
      <span class="badge bg-secondary ms-2">
        <c:choose>
          <c:when test="${sessionScope.AUTH_USER.roleId == 3}">Admin</c:when>
          <c:when test="${sessionScope.AUTH_USER.roleId == 2}">Manager</c:when>
          <c:otherwise>User</c:otherwise>
        </c:choose>
      </span>
    </c:if>
  </div>
  <a href="${pageContext.request.contextPath}/logout" class="btn btn-sm btn-danger">Đăng xuất</a>
</div>

<h2 class="mb-3">Quản lý Users</h2>

<!-- Thông báo -->
<c:if test="${not empty param.success}">
  <div class="alert alert-success">${param.success}</div>
</c:if>
<c:if test="${not empty param.error}">
  <div class="alert alert-danger">${param.error}</div>
</c:if>

<!-- ===== FORM CREATE/EDIT ===== -->
<c:set var="editing" value="${not empty item}"/>
<h4 class="mb-3">${editing ? ('Sửa User #' += item.id) : 'Thêm User mới'}</h4>

<form method="post" action="${pageContext.request.contextPath}/admin/users" class="row g-3 mb-4">
  <input type="hidden" name="action" value="${editing ? 'update' : 'create'}"/>
  <c:if test="${editing}">
    <input type="hidden" name="id" value="${item.id}"/>
  </c:if>

  <div class="col-md-6">
    <label class="form-label">Username</label>
    <input name="username" class="form-control" required value="${editing ? fn:escapeXml(item.username) : ''}"/>
  </div>

  <div class="col-md-6">
    <label class="form-label">Password <small>(để trống nếu không đổi)</small></label>
    <input name="password" type="password" class="form-control" ${editing ? '' : 'required'}/>
  </div>

  <div class="col-md-6">
    <label class="form-label">Email</label>
    <input name="email" type="email" class="form-control" required value="${editing ? fn:escapeXml(item.email) : ''}"/>
  </div>

  <div class="col-md-6">
    <label class="form-label">Full name</label>
    <input name="fullName" class="form-control" value="${editing ? fn:escapeXml(item.fullName) : ''}"/>
  </div>

  <div class="col-md-6">
    <label class="form-label">Phone</label>
    <input name="phone" class="form-control" value="${editing ? fn:escapeXml(item.phone) : ''}"/>
  </div>

  <div class="col-md-6">
    <label class="form-label">Role ID</label>
    <input name="roleId" type="number" min="1" class="form-control" value="${editing ? item.roleId : 1}" required/>
  </div>

  <div class="col-12">
    <button type="submit" class="btn btn-success">${editing ? 'Cập nhật' : 'Tạo mới'}</button>
    <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-secondary">Hủy</a>
  </div>
</form>

<!-- ===== Search bar ===== -->
<form method="get" action="${pageContext.request.contextPath}/admin/users" class="d-flex mb-3" style="max-width:400px;">
  <input type="text" name="q" value="${fn:escapeXml(param.q)}" placeholder="Tìm username/email..." class="form-control me-2"/>
  <button type="submit" class="btn btn-outline-primary">Search</button>
  <c:if test="${not empty param.q}">
    <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline-secondary ms-2">↺ Danh sách tổng</a>
  </c:if>
</form>

<!-- ===== Danh sách Users ===== -->
<table class="table table-bordered table-hover">
  <thead class="table-dark">
    <tr>
      <th>ID</th>
      <th>Username</th>
      <th>Email</th>
      <th>Full Name</th>
      <th>Phone</th>
      <th>Role</th>
      <th>Hành động</th>
    </tr>
  </thead>
  <tbody>
    <c:forEach var="u" items="${data}">
      <tr>
        <td><c:out value="${u.id}"/></td>
        <td><c:out value="${u.username}"/></td>
        <td><c:out value="${u.email}"/></td>
        <td><c:out value="${u.fullName}"/></td>
        <td><c:out value="${u.phone}"/></td>
        <td><c:out value="${u.roleId}"/></td>
        <td class="actions">
          <a href="${pageContext.request.contextPath}/admin/users?action=edit&id=${u.id}" class="btn btn-sm btn-link text-primary">Sửa</a>
          <form action="${pageContext.request.contextPath}/admin/users" method="post" style="display:inline"
                onsubmit="return confirm('Xoá user #${u.id}?');">
            <input type="hidden" name="action" value="delete"/>
            <input type="hidden" name="id" value="${u.id}"/>
            <button type="submit" class="btn btn-sm btn-danger">Xoá</button>
          </form>
        </td>
      </tr>
    </c:forEach>
  </tbody>
</table>

<!-- ===== Phân trang ===== -->
<c:if test="${total gt 0}">
  <nav>
    <ul class="pagination">
      <c:set var="totalPages" value="${(total + size - 1) / size}"/>
      <c:forEach var="p" begin="1" end="${totalPages}">
        <c:choose>
          <c:when test="${p == page}">
            <li class="page-item active"><span class="page-link">${p}</span></li>
          </c:when>
          <c:otherwise>
            <li class="page-item">
              <a class="page-link" href="${pageContext.request.contextPath}/admin/users?page=${p}&size=${size}&q=${fn:escapeXml(param.q)}">${p}</a>
            </li>
          </c:otherwise>
        </c:choose>
      </c:forEach>
    </ul>
  </nav>
</c:if>

</body>
</html>
