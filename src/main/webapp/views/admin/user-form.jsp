<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<h2>${empty user.id ? 'Thêm User' : ('Sửa User #' += user.id)}</h2>

<c:if test="${not empty error}">
  <div style="color:red;margin:6px 0">${error}</div>
</c:if>

<form method="post" action="${action}">
  <label>Username</label><br/>
  <input name="username" value="${fn:escapeXml(user.username)}" required/><br/><br/>

  <label>Password <small>(để trống nếu không đổi)</small></label><br/>
  <input name="password" type="password" ${empty user.id ? 'required' : ''}/><br/><br/>

  <label>Email</label><br/>
  <input name="email" type="email" value="${fn:escapeXml(user.email)}" required/><br/><br/>

  <label>Full name</label><br/>
  <input name="fullName" value="${fn:escapeXml(user.fullName)}"/><br/><br/>

  <label>Phone</label><br/>
  <input name="phone" value="${fn:escapeXml(user.phone)}"/><br/><br/>

  <label>Role</label><br/>
  <input name="role" type="number" min="1" max="9" value="${user.role != null ? user.role : 1}" required/><br/><br/>

  <button type="submit">${empty user.id ? 'Tạo mới' : 'Cập nhật'}</button>
  <a href="${pageContext.request.contextPath}/admin/home"><button type="button">Hủy</button></a>
</form>
