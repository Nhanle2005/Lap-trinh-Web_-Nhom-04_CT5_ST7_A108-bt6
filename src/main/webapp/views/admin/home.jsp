<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<style>
  body { font-family: Arial, sans-serif; margin: 20px; }
  .header { display:flex; justify-content:space-between; align-items:center; margin-bottom:20px;
            background:#f5f5f5; padding:10px 15px; border-radius:6px; }
  .header b { color:#2c3e50; }
  .header button { background:#e74c3c; color:#fff; border:none; padding:6px 12px; border-radius:4px; cursor:pointer; }
  .header button:hover { background:#c0392b; }
  h2 { margin-top:0; color:#34495e; }
  table { width:100%; border-collapse:collapse; margin-top:12px; }
  th, td { border:1px solid #ddd; padding:8px; text-align:left; }
  th { background:#34495e; color:#fff; }
  tr:nth-child(even){ background:#f9f9f9; }
  .actions a, .actions button { margin-right:6px; }
  .actions a { color:#2980b9; text-decoration:none; }
  .actions a:hover { text-decoration:underline; }
  .actions button { background:#e74c3c; color:#fff; border:none; padding:4px 8px; border-radius:3px; cursor:pointer; }
  .actions button:hover { background:#c0392b; }
  .toolbar { margin-bottom:10px; }
  .toolbar input { padding:6px; }
  .toolbar button { padding:6px 10px; }
  .pagination { margin-top:10px; }
  .pagination a, .pagination b { margin:0 3px; }
</style>

<!-- ===== HEADER: admin info + logout ===== -->
<div class="header">
  <div>
    Xin chào,
    <b><c:out value="${sessionScope.AUTH_USER.fullName != null ? sessionScope.AUTH_USER.fullName : sessionScope.AUTH_USER.username}"/></b>
    — <small><c:out value="${sessionScope.AUTH_USER.email}"/></small>
    <c:if test="${not empty sessionScope.AUTH_USER.roleId}">
      <span style="margin-left:8px;padding:2px 6px;border:1px solid #ccc;border-radius:12px;font-size:12px;">
        <c:choose>
          <c:when test="${sessionScope.AUTH_USER.roleId == 3}">Admin</c:when>
          <c:when test="${sessionScope.AUTH_USER.roleId == 2}">Manager</c:when>
          <c:otherwise>User</c:otherwise>
        </c:choose>
      </span>
    </c:if>
  </div>
  <div>
    <a href="${pageContext.request.contextPath}/logout"><button type="button">Đăng xuất</button></a>
  </div>
</div>

<!-- =================================================================== -->
<!--                              USERS                                   -->
<!-- =================================================================== -->
<h2>Danh sách Users</h2>

<div class="toolbar">
  <form method="get" action="${pageContext.request.contextPath}/admin/home" style="display:inline;">
    <input type="text" name="q" value="${fn:escapeXml(param.q)}" placeholder="Tìm username/email..."/>
    <button type="submit">Search</button>

    <!-- giữ tham số của Categories & Videos khi search Users -->
    <input type="hidden" name="cpage" value="${cpage}"/>
    <input type="hidden" name="csize" value="${csize}"/>
    <input type="hidden" name="cq"    value="${cq}"/>
    <input type="hidden" name="vpage" value="${vpage}"/>
    <input type="hidden" name="vsize" value="${vsize}"/>
    <input type="hidden" name="vq"    value="${vq}"/>
    <input type="hidden" name="vcat"  value="${vcat}"/>
  </form>

  <c:if test="${not empty param.q}">
    <c:url var="resetUsersUrl" value="/admin/home">
      <c:param name="page" value="1"/>
      <c:param name="size" value="${size}"/>
      <!-- giữ tham số khối khác -->
      <c:param name="cpage" value="${cpage}"/>
      <c:param name="csize" value="${csize}"/>
      <c:param name="cq"    value=""/>
      <c:param name="vpage" value="${vpage}"/>
      <c:param name="vsize" value="${vsize}"/>
      <c:param name="vq"    value=""/>
      <c:param name="vcat"  value="${vcat}"/>
    </c:url>
    <a href="${pageContext.request.contextPath}${resetUsersUrl}">
      <button type="button">↺ Danh sách tổng</button>
    </a>
  </c:if>

  <a href="${pageContext.request.contextPath}/admin/users?action=edit" style="margin-left:6px;">
    <button type="button">+ Thêm User</button>
  </a>
</div>

<table>
  <thead>
    <tr>
      <th>ID</th><th>Username</th><th>Email</th><th>Full Name</th><th>Phone</th><th>Role</th><th>Hành động</th>
    </tr>
  </thead>
  <tbody>
    <c:forEach var="u" items="${users}">
      <tr>
        <td>${u.id}</td>
        <td>${u.username}</td>
        <td>${u.email}</td>
        <td>${u.fullName}</td>
        <td>${u.phone}</td>
        <td>${u.roleId}</td>
        <td class="actions">
          <a href="${pageContext.request.contextPath}/admin/users?action=edit&id=${u.id}">Sửa</a>
          <form action="${pageContext.request.contextPath}/admin/users" method="post" style="display:inline"
                onsubmit="return confirm('Xoá user #${u.id}?');">
            <input type="hidden" name="action" value="delete"/>
            <input type="hidden" name="id" value="${u.id}"/>
            <button type="submit">Xoá</button>
          </form>
        </td>
      </tr>
    </c:forEach>
  </tbody>
</table>

<!-- Phân trang Users -->
<c:if test="${totalPages > 1}">
  <nav class="pagination">
    <c:forEach var="p" begin="1" end="${totalPages}">
      <c:url var="userPageUrl" value="/admin/home">
        <c:param name="page" value="${p}"/>
        <c:param name="size" value="${size}"/>
        <c:param name="q"    value="${param.q}"/>

        <!-- giữ tham số Categories -->
        <c:param name="cpage" value="${cpage}"/>
        <c:param name="csize" value="${csize}"/>
        <c:param name="cq"    value="${cq}"/>

        <!-- giữ tham số Videos -->
        <c:param name="vpage" value="${vpage}"/>
        <c:param name="vsize" value="${vsize}"/>
        <c:param name="vq"    value="${vq}"/>
        <c:param name="vcat"  value="${vcat}"/>
      </c:url>

      <c:choose>
        <c:when test="${p == page}">[<b>${p}</b>]</c:when>
        <c:otherwise><a href="${pageContext.request.contextPath}${userPageUrl}">[${p}]</a></c:otherwise>
      </c:choose>
    </c:forEach>
  </nav>
</c:if>

<!-- =================================================================== -->
<!--                            CATEGORIES                                -->
<!-- =================================================================== -->
<h2 style="margin-top:28px">Danh sách Categories</h2>

<div class="toolbar">
  <form method="get" action="${pageContext.request.contextPath}/admin/home" style="display:inline;">
    <!-- giữ tham số Users -->
    <input type="hidden" name="page" value="${page}"/>
    <input type="hidden" name="size" value="${size}"/>
    <input type="hidden" name="q"    value="${param.q}"/>

    <input type="text" name="cq" value="${fn:escapeXml(cq)}" placeholder="Tìm tên/mô tả category..."/>
    <button type="submit">Search</button>

    <!-- giữ tham số Videos -->
    <input type="hidden" name="vpage" value="${vpage}"/>
    <input type="hidden" name="vsize" value="${vsize}"/>
    <input type="hidden" name="vq"    value="${vq}"/>
    <input type="hidden" name="vcat"  value="${vcat}"/>
  </form>

  <c:if test="${not empty cq}">
    <c:url var="resetCatUrl" value="/admin/home">
      <c:param name="page" value="${page}"/>
      <c:param name="size" value="${size}"/>
      <c:param name="q"    value="${param.q}"/>

      <c:param name="cpage" value="1"/>
      <c:param name="csize" value="${csize}"/>
      <c:param name="cq"    value=""/>

      <c:param name="vpage" value="${vpage}"/>
      <c:param name="vsize" value="${vsize}"/>
      <c:param name="vq"    value="${vq}"/>
      <c:param name="vcat"  value="${vcat}"/>
    </c:url>
    <a href="${pageContext.request.contextPath}${resetCatUrl}">
      <button type="button">↺ Danh sách tổng</button>
    </a>
  </c:if>

  <a href="${pageContext.request.contextPath}/admin/categories?action=edit" style="margin-left:6px;">
    <button type="button">+ Thêm Category</button>
  </a>
</div>

<table>
  <thead>
    <tr>
      <th style="width:80px">ID</th>
      <th style="width:260px">Tên</th>
      <th>Mô tả</th>
      <th style="width:120px">Ảnh</th>
      <th style="width:160px">Hành động</th>
    </tr>
  </thead>
  <tbody>
    <c:forEach var="c" items="${categories}">
      <tr>
        <td>${c.id}</td>
        <td>${c.name}</td>
        <td>${c.description}</td>
        <td>
          <c:choose>
            <c:when test="${not empty c.image}">
              <img src="${pageContext.request.contextPath}/uploads/categories/${c.image}"
                   alt="thumb" style="height:48px;object-fit:cover;border-radius:6px"/>
            </c:when>
            <c:otherwise><span class="text-muted">—</span></c:otherwise>
          </c:choose>
        </td>
        <td class="actions">
          <a href="${pageContext.request.contextPath}/admin/categories?action=edit&id=${c.id}">Sửa</a>
          <form action="${pageContext.request.contextPath}/admin/categories"
                method="post" style="display:inline"
                onsubmit="return confirm('Xoá category #${c.id}?');">
            <input type="hidden" name="action" value="delete"/>
            <input type="hidden" name="id" value="${c.id}"/>
            <button type="submit">Xoá</button>
          </form>
        </td>
      </tr>
    </c:forEach>
  </tbody>
</table>

<!-- Phân trang Categories -->
<c:if test="${catTotalPages > 1}">
  <nav class="pagination">
    <c:forEach var="p" begin="1" end="${catTotalPages}">
      <c:url var="catPageUrl" value="/admin/home">
        <!-- Users -->
        <c:param name="page" value="${page}"/>
        <c:param name="size" value="${size}"/>
        <c:param name="q"    value="${param.q}"/>

        <!-- Categories -->
        <c:param name="cpage" value="${p}"/>
        <c:param name="csize" value="${csize}"/>
        <c:param name="cq"    value="${cq}"/>

        <!-- Videos -->
        <c:param name="vpage" value="${vpage}"/>
        <c:param name="vsize" value="${vsize}"/>
        <c:param name="vq"    value="${vq}"/>
        <c:param name="vcat"  value="${vcat}"/>
      </c:url>

      <c:choose>
        <c:when test="${p == cpage}">[<b>${p}</b>]</c:when>
        <c:otherwise><a href="${pageContext.request.contextPath}${catPageUrl}">[${p}]</a></c:otherwise>
      </c:choose>
    </c:forEach>
  </nav>
</c:if>

<!-- =================================================================== -->
<!--                              VIDEOS                                  -->
<!-- =================================================================== -->
<h2 style="margin-top:28px">Danh sách Videos</h2>

<div class="toolbar">
  <form method="get" action="${pageContext.request.contextPath}/admin/home" style="display:inline;">
    <!-- giữ tham số Users -->
    <input type="hidden" name="page" value="${page}"/>
    <input type="hidden" name="size" value="${size}"/>
    <input type="hidden" name="q"    value="${param.q}"/>

    <!-- giữ tham số Categories -->
    <input type="hidden" name="cpage" value="${cpage}"/>
    <input type="hidden" name="csize" value="${csize}"/>
    <input type="hidden" name="cq"    value="${cq}"/>

    <!-- tham số riêng cho Videos -->
    <input type="text" name="vq" value="${fn:escapeXml(vq)}" placeholder="Tìm tiêu đề/mô tả video..."/>
    <button type="submit">Search</button>
  </form>

  <c:if test="${not empty vq || not empty vcat}">
    <c:url var="resetVideoUrl" value="/admin/home">
      <!-- Users -->
      <c:param name="page" value="${page}"/>
      <c:param name="size" value="${size}"/>
      <c:param name="q"    value="${param.q}"/>
      <!-- Categories -->
      <c:param name="cpage" value="${cpage}"/>
      <c:param name="csize" value="${csize}"/>
      <c:param name="cq"    value="${cq}"/>
      <!-- Videos reset -->
      <c:param name="vpage" value="1"/>
      <c:param name="vsize" value="${vsize}"/>
      <c:param name="vq"    value=""/>
      <c:param name="vcat"  value="${vcat}"/>
    </c:url>
    <a href="${pageContext.request.contextPath}${resetVideoUrl}">
      <button type="button">↺ Reset Video</button>
    </a>
  </c:if>

  <a href="${pageContext.request.contextPath}/admin/videos?action=edit" style="margin-left:6px;">
    <button type="button">+ Thêm Video</button>
  </a>
</div>

<table>
  <thead>
    <tr>
      <th style="width:80px">ID</th>
      <th>Tiêu đề</th>
      <th style="width:160px">Thumbnail</th>
      <th style="width:180px">Hành động</th>
    </tr>
  </thead>
  <tbody>
    <c:forEach var="v" items="${videos}">
      <tr>
        <td>${v.id}</td>
        <td>
          <div><b>${v.title}</b></div>
          <div class="text-muted" style="font-size:12px">${fn:escapeXml(v.description)}</div>
        </td>
        <td>
          <c:choose>
            <c:when test="${not empty v.thumbnail}">
              <img src="${pageContext.request.contextPath}/uploads/video-thumbs/${v.thumbnail}"
                   alt="thumb" style="height:60px;object-fit:cover;border-radius:6px"/>
            </c:when>
            <c:otherwise><span class="text-muted">—</span></c:otherwise>
          </c:choose>
        </td>
        <td class="actions">
          <a href="${pageContext.request.contextPath}/admin/videos?action=edit&id=${v.id}">Sửa</a>
          <a href="${pageContext.request.contextPath}/admin/videos?action=delete&id=${v.id}"
             onclick="return confirm('Xoá video #${v.id}?');">Xoá</a>
        </td>
      </tr>
    </c:forEach>
  </tbody>
</table>

<!-- Phân trang Videos -->
<c:if test="${vTotalPages > 1}">
  <nav class="pagination">
    <c:forEach var="p" begin="1" end="${vTotalPages}">
      <c:url var="videoPageUrl" value="/admin/home">
        <!-- Users -->
        <c:param name="page" value="${page}"/>
        <c:param name="size" value="${size}"/>
        <c:param name="q"    value="${param.q}"/>

        <!-- Categories -->
        <c:param name="cpage" value="${cpage}"/>
        <c:param name="csize" value="${csize}"/>
        <c:param name="cq"    value="${cq}"/>

        <!-- Videos -->
        <c:param name="vpage" value="${p}"/>
        <c:param name="vsize" value="${vsize}"/>
        <c:param name="vq"    value="${vq}"/>
        <c:param name="vcat"  value="${vcat}"/>
      </c:url>

      <c:choose>
        <c:when test="${p == vpage}">[<b>${p}</b>]</c:when>
        <c:otherwise><a href="${pageContext.request.contextPath}${videoPageUrl}">[${p}]</a></c:otherwise>
      </c:choose>
    </c:forEach>
  </nav>
</c:if>
