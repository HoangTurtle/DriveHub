<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <header class="page-heading"><div><h1>Quản lý khách hàng</h1><p>Quản lý thông tin liên hệ, giấy tờ và lịch sử thuê.</p></div>
    <div class="button-row"><c:choose><c:when test="${empty editCustomer}"><button class="btn btn-primary" type="button" data-bs-toggle="modal" data-bs-target="#customerEdit"><i data-lucide="user-plus"></i> Thêm khách hàng</button></c:when>
      <c:otherwise><a class="btn btn-primary" href="${app}/customers">Về danh sách</a></c:otherwise></c:choose></div></header>
  <form action="${app}/customers" method="get" class="panel filter-panel filter-fields">
    <label class="field filter-search">Tìm khách hàng<span class="field-icon"><i data-lucide="search"></i><input class="form-control" name="q" maxlength="100" value="<c:out value='${param.q}'/>" placeholder="Họ tên, CCCD, điện thoại…"></span></label>
    <label class="field">Lọc theo điện thoại<input class="form-control" name="phone" type="tel" maxlength="16" value="<c:out value='${param.phone}'/>"></label>
    <label class="field">Lọc theo GPLX<input class="form-control" name="license" maxlength="25" value="<c:out value='${param.license}'/>"></label>
    <button class="btn btn-primary"><i data-lucide="list-filter"></i> Áp dụng</button><a href="${app}/customers" class="btn btn-outline-secondary">Đặt lại</a>
  </form>
  <section class="panel">
    <header class="panel-header"><div><h2>Danh sách khách hàng</h2><p>${page.tong()} hồ sơ phù hợp</p></div><i class="panel-symbol" data-lucide="contact-round"></i></header>
    <c:choose><c:when test="${empty page.danhSach()}"><ui:emptyState label="Không có khách hàng phù hợp"/></c:when>
    <c:otherwise><div class="table-responsive"><table class="data-table">
      <thead><tr><th>Khách hàng</th><th>CCCD</th><th>Điện thoại</th><th>GPLX</th><th>Địa chỉ</th><th class="text-end">Thao tác</th></tr></thead>
      <tbody><c:forEach items="${page.danhSach()}" var="k"><tr>
        <td><a class="person-link" href="${app}/customer?id=${k.ma()}"><span class="avatar avatar-small"><c:out value="${fn:toUpperCase(fn:substring(k.hoTen(),0,1))}"/></span><strong><c:out value="${k.hoTen()}"/></strong></a></td>
        <td><c:out value="${k.cccd()}"/></td><td><c:out value="${k.soDienThoai()}"/></td><td><c:out value="${k.soGiayPhepLaiXe()}"/></td><td class="address-cell"><c:out value="${k.diaChi()}"/></td>
        <td class="text-end"><a class="btn btn-outline-primary btn-sm" href="${app}/customer?id=${k.ma()}">Chi tiết</a> <a class="icon-btn inline-icon-btn" href="${app}/customers?edit=${k.ma()}" title="Sửa khách hàng" aria-label="Sửa khách hàng"><i data-lucide="pencil"></i></a></td>
      </tr></c:forEach></tbody>
    </table></div></c:otherwise></c:choose>
  </section>
  <ui:pagination data="${page}" route="customers"/>
  <ui:customerForm item="${editCustomer}"/>
</ui:layout>
