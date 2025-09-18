<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>

<div class="d-flex justify-content-between align-items-center bg-light p-3 rounded mb-3">
  <div>
    Xin chào,
    <b><c:out value="${sessionScope.AUTH_USER.fullName != null ? sessionScope.AUTH_USER.fullName : sessionScope.AUTH_USER.username}"/></b>
    — <small><c:out value="${sessionScope.AUTH_USER.email}"/></small>
    <span class="badge text-bg-secondary ms-2">Admin</span>
  </div>
  <a href="${pageContext.request.contextPath}/logout" class="btn btn-sm btn-danger">Đăng xuất</a>
</div>

<h2 class="mb-3">Quản lý Categories</h2>

<c:if test="${not empty param.success}">
  <div class="alert alert-success">${param.success}</div>
</c:if>
<c:if test="${not empty param.error}">
  <div class="alert alert-danger">${param.error}</div>
</c:if>

<c:set var="editing" value="${not empty item}"/>
<div class="card mb-3">
  <div class="card-body">
    <h5 class="card-title mb-3">${editing ? 'Sửa Category' : 'Thêm Category mới'}</h5>

    <form method="post" action="${pageContext.request.contextPath}/admin/categories"
          enctype="multipart/form-data" class="row g-3">
      <input type="hidden" name="action" value="${editing ? 'update' : 'create'}"/>
      <c:if test="${editing}">
        <input type="hidden" name="id" value="${item.id}"/>
      </c:if>

      <div class="col-md-4">
        <label class="form-label">Tên</label>
        <input name="name" class="form-control" required value="${editing ? fn:escapeXml(item.name) : ''}"/>
      </div>

      <div class="col-md-5">
        <label class="form-label">Mô tả</label>
        <input name="description" class="form-control" value="${editing ? fn:escapeXml(item.description) : ''}"/>
      </div>

      <div class="col-md-3">
        <label class="form-label">Ảnh</label>
        <input type="file" name="image" accept="image/*" class="form-control"/>
        <c:if test="${editing && not empty item.image}">
          <div class="mt-2">
            <img src="${pageContext.request.contextPath}/uploads/categories/${item.image}"
                 style="height:48px;object-fit:cover;border-radius:6px" alt="thumb"/>
          </div>
        </c:if>
      </div>

      <div class="col-12">
        <button class="btn btn-success">${editing ? 'Cập nhật' : 'Tạo mới'}</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/categories">Hủy</a>
        <a class="btn btn-outline-dark ms-2" href="${pageContext.request.contextPath}/admin/home">← Về Users</a>
      </div>
    </form>
  </div>
</div>

<form method="get" action="${pageContext.request.contextPath}/admin/categories"
      class="d-flex gap-2 mb-2" style="max-width:520px;">
  <input class="form-control" name="q" value="${fn:escapeXml(param.q)}" placeholder="Tìm theo tên/mô tả...">
  <button class="btn btn-outline-primary">Search</button>
  <c:if test="${not empty param.q}">
    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/categories">↺ Reset</a>
  </c:if>
</form>

<table class="table table-bordered table-hover">
  <thead class="table-dark">
    <tr>
      <th style="width:70px;">ID</th>
      <th style="width:240px;">Tên</th>
      <th>Mô tả</th>
      <th style="width:120px;">Ảnh</th>
      <th style="width:160px;">Hành động</th>
    </tr>
  </thead>
  <tbody>
    <c:forEach var="c" items="${data}">
      <tr>
        <td>${c.id}</td>
        <td>${c.name}</td>
        <td>${c.description}</td>
        <td>
          <c:choose>
            <c:when test="${not empty c.image}">
              <img src="${pageContext.request.contextPath}/uploads/categories/${c.image}"
                   style="height:48px;object-fit:cover;border-radius:6px" alt="thumb"/>
            </c:when>
            <c:otherwise>
              <span class="text-muted">—</span>
            </c:otherwise>
          </c:choose>
        </td>
        <td>
          <a class="btn btn-sm btn-link"
             href="${pageContext.request.contextPath}/admin/categories?action=edit&id=${c.id}">Sửa</a>
          <a class="btn btn-sm btn-danger"
             href="${pageContext.request.contextPath}/admin/categories?action=delete&id=${c.id}"
             onclick="return confirm('Xoá category #${c.id}?');">Xoá</a>
        </td>
      </tr>
    </c:forEach>
  </tbody>
</table>

<c:if test="${total gt 0}">
  <c:set var="totalPages" value="${(total + size - 1) / size}"/>
  <nav><ul class="pagination">
    <c:forEach var="p" begin="1" end="${totalPages}">
      <c:choose>
        <c:when test="${p == page}">
          <li class="page-item active"><span class="page-link">${p}</span></li>
        </c:when>
        <c:otherwise>
          <li class="page-item">
            <a class="page-link"
               href="${pageContext.request.contextPath}/admin/categories?page=${p}&size=${size}&q=${fn:escapeXml(param.q)}">${p}</a>
          </li>
        </c:otherwise>
      </c:choose>
    </c:forEach>
  </ul></nav>
</c:if>
