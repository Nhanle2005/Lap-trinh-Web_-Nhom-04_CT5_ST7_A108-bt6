<!-- webapp/views/admin/video.jsp -->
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
  <div class="d-flex gap-2">
    <a href="${pageContext.request.contextPath}/admin/categories" class="btn btn-sm btn-outline-secondary">Categories</a>
    <a href="${pageContext.request.contextPath}/admin/home" class="btn btn-sm btn-outline-secondary">Users</a>
    <a href="${pageContext.request.contextPath}/logout" class="btn btn-sm btn-danger">Đăng xuất</a>
  </div>
</div>

<h2 class="mb-3">Quản lý Videos</h2>

<c:if test="${not empty param.success}">
  <div class="alert alert-success">${param.success}</div>
</c:if>
<c:if test="${not empty param.error}">
  <div class="alert alert-danger">${param.error}</div>
</c:if>

<c:set var="editing" value="${not empty item}"/>
<div class="card mb-3">
  <div class="card-body">
    <h5 class="card-title mb-3">${editing ? 'Sửa Video' : 'Thêm Video mới'}</h5>

    <form method="post" action="${pageContext.request.contextPath}/admin/videos"
          enctype="multipart/form-data" class="row g-3">
      <input type="hidden" name="action" value="${editing ? 'update' : 'create'}"/>
      <c:if test="${editing}">
        <input type="hidden" name="id" value="${item.id}"/>
      </c:if>

      <div class="col-md-6">
        <label class="form-label">Tiêu đề</label>
        <input name="title" class="form-control" required value="${editing ? fn:escapeXml(item.title) : ''}"/>
      </div>

      <div class="col-12">
        <label class="form-label">Mô tả</label>
        <textarea name="description" class="form-control" rows="2">${editing ? fn:escapeXml(item.description) : ''}</textarea>
      </div>

      <div class="col-md-6">
        <label class="form-label">File Video</label>
        <input type="file" name="video" accept="video/*" class="form-control"/>
        <c:if test="${editing && not empty item.videoPath}">
          <div class="mt-2">
            <video controls style="max-width:240px;max-height:140px;border-radius:6px">
              <source src="${pageContext.request.contextPath}/uploads/videos/${item.videoPath}">
            </video>
          </div>
        </c:if>
      </div>

      <div class="col-md-6">
        <label class="form-label">Thumbnail</label>
        <input type="file" name="thumbnail" accept="image/*" class="form-control"/>
        <c:if test="${editing && not empty item.thumbnail}">
          <div class="mt-2">
            <img src="${pageContext.request.contextPath}/uploads/video-thumbs/${item.thumbnail}"
                 style="height:80px;object-fit:cover;border-radius:6px" alt="thumb"/>
          </div>
        </c:if>
      </div>

      <div class="col-12">
        <button class="btn btn-success">${editing ? 'Cập nhật' : 'Tạo mới'}</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/videos">Hủy</a>
      </div>
    </form>
  </div>
</div>

<!-- Search & filter -->
<form method="get" action="${pageContext.request.contextPath}/admin/videos"
      class="row g-2 align-items-end mb-2">
  <div class="col-md-5">
    <label class="form-label">Tìm theo tiêu đề/mô tả</label>
    <input class="form-control" name="q" value="${fn:escapeXml(param.q)}" placeholder="từ khoá...">
  </div>
  <div class="col-md-4">
    <label class="form-label">Category</label>
    <select name="categoryId" class="form-select">
      <option value="">-- Tất cả --</option>
      <c:forEach var="cat" items="${categories}">
        <option value="${cat.id}" <c:if test="${param.categoryId == cat.id}">selected</c:if>>
          ${cat.name}
        </option>
      </c:forEach>
    </select>
  </div>
  <div class="col-md-3">
    <button class="btn btn-outline-primary w-100">Search</button>
  </div>
</form>

<table class="table table-bordered table-hover">
  <thead class="table-dark">
    <tr>
      <th style="width:70px;">ID</th>
      <th>Tiêu đề</th>
      <th style="width:140px;">Thumbnail</th>
      <th style="width:160px;">Hành động</th>
    </tr>
  </thead>
  <tbody>
    <c:forEach var="v" items="${data}">
      <tr>
        <td>${v.id}</td>
        <td>
          <div class="fw-semibold">${v.title}</div>
          <div class="text-muted small">${fn:escapeXml(v.description)}</div>
        </td>
        <td>
          <c:choose>
            <c:when test="${not empty v.thumbnail}">
              <img src="${pageContext.request.contextPath}/uploads/video-thumbs/${v.thumbnail}"
                   style="height:64px;object-fit:cover;border-radius:6px" alt="thumb"/>
            </c:when>
            <c:otherwise><span class="text-muted">—</span></c:otherwise>
          </c:choose>
        </td>
        <td>
          <a class="btn btn-sm btn-link"
             href="${pageContext.request.contextPath}/admin/videos?action=edit&id=${v.id}">Sửa</a>
          <a class="btn btn-sm btn-danger"
             href="${pageContext.request.contextPath}/admin/videos?action=delete&id=${v.id}"
             onclick="return confirm('Xoá video #${v.id}?');">Xoá</a>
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
               href="${pageContext.request.contextPath}/admin/videos?page=${p}&size=${size}&q=${fn:escapeXml(param.q)}&categoryId=${param.categoryId}">${p}</a>
          </li>
        </c:otherwise>
      </c:choose>
    </c:forEach>
  </ul></nav>
</c:if>
