<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <header class="page-heading"><div><h1>Quản lý tài khoản</h1><p>Quản lý quyền truy cập và trạng thái tài khoản.</p></div>
    <c:choose><c:when test="${empty editAccount}"><button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#accountEdit"><i data-lucide="user-plus"></i> Tạo tài khoản</button></c:when><c:otherwise><a class="btn btn-primary" href="${app}/accounts">Về danh sách</a></c:otherwise></c:choose>
  </header>
  <form class="panel filter-panel filter-fields" action="${app}/accounts" method="get">
    <label class="field filter-search">Tìm tài khoản<span class="field-icon"><i data-lucide="search"></i><input class="form-control" name="q" maxlength="100" placeholder="Tên đăng nhập hoặc họ tên…" value="<c:out value='${param.q}'/>"></span></label>
    <button class="btn btn-primary">Tìm kiếm</button><a class="btn btn-outline-secondary" href="${app}/accounts">Đặt lại</a>
  </form>
  <section class="panel"><header class="panel-header"><div><h2>Tài khoản hệ thống</h2><p>${page.tong()} tài khoản phù hợp</p></div><i class="panel-symbol" data-lucide="shield-check"></i></header>
  <c:choose><c:when test="${empty page.danhSach()}"><ui:emptyState label="Không có tài khoản phù hợp"/></c:when>
    <c:otherwise><div class="table-responsive"><table class="data-table">
      <thead><tr><th>Họ tên</th><th>Tên đăng nhập</th><th>Vai trò</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
      <tbody><c:forEach items="${page.danhSach()}" var="a"><tr><td><strong><c:out value="${a.hoTen()}"/></strong></td><td><c:out value="${a.tenDangNhap()}"/></td><td><c:out value="${a.vaiTro()}"/></td>
        <td><span class="status ${a.daKhoa() ? 'status-danger' : 'status-SAN_SANG'}"><span class="status-dot"></span>${a.daKhoa() ? 'Đã khóa' : 'Đang hoạt động'}</span></td>
        <td class="text-end"><a class="btn btn-outline-primary btn-sm" href="${app}/accounts?edit=${a.ma()}"><i data-lucide="pencil"></i> Sửa</a></td></tr></c:forEach></tbody>
    </table></div></c:otherwise>
  </c:choose></section>
  <ui:pagination data="${page}" route="accounts"/>
  <div class="modal fade" id="accountEdit" tabindex="-1" aria-labelledby="accountEditTitle" ${not empty editAccount ? 'data-open-modal' : ''}><div class="modal-dialog modal-dialog-centered">
    <form method="post" action="${app}/accounts" class="modal-content">
      <div class="modal-header"><h2 class="modal-title" id="accountEditTitle">${empty editAccount ? 'Tạo tài khoản' : 'Sửa tài khoản'}</h2><button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button></div>
      <div class="modal-body form-grid">
        <ui:csrf/><input type="hidden" name="id" value="${empty editAccount ? 0 : editAccount.ma()}">
        <label class="field">Họ tên<input name="name" class="form-control" maxlength="100" value="<c:out value='${empty editAccount ? "" : editAccount.hoTen()}'/>" required></label>
        <label class="field">Tên đăng nhập<input name="username" class="form-control" pattern="[A-Za-z0-9._\-]{3,50}" maxlength="50" value="<c:out value='${empty editAccount ? "" : editAccount.tenDangNhap()}'/>" required></label>
        <label class="field">Vai trò<select class="form-select" name="role"><c:forEach items="${roles}" var="r"><option value="${r.name()}" ${r eq selectedRole ? 'selected' : ''}><c:out value="${r}"/></option></c:forEach></select></label>
        <label class="field">Mật khẩu<input type="password" class="form-control" autocomplete="new-password" name="password" minlength="8" maxlength="128" placeholder="${empty editAccount ? '' : 'Giữ nguyên nếu để trống'}" ${empty editAccount ? 'required' : ''}></label>
        <label class="check-row field-wide"><input type="checkbox" class="form-check-input" name="locked" value="1" ${not empty editAccount and editAccount.daKhoa() ? 'checked' : ''}> Khóa đăng nhập</label>
      </div>
      <div class="modal-footer"><button class="btn btn-outline-secondary" type="button" data-bs-dismiss="modal">Đóng</button><button class="btn btn-primary"><i data-lucide="save"></i> Lưu tài khoản</button></div>
    </form>
  </div></div>
</ui:layout>
