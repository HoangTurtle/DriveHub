<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <a class="back-link" href="${app}/customers"><i data-lucide="arrow-left"></i> Khách hàng</a>
  <header class="page-heading"><div><h1><c:out value="${customer.hoTen()}"/></h1><p>Hồ sơ khách hàng #${customer.ma()}</p></div><div class="button-row">
    <a class="btn btn-outline-primary" href="${app}/customers?edit=${customer.ma()}"><i data-lucide="pencil"></i> Sửa hồ sơ</a>
    <a class="btn btn-primary" href="${app}/rent?step=2&amp;customer=${customer.ma()}"><i data-lucide="calendar-plus"></i> Đặt xe</a>
    <c:if test="${empty history}"><form action="${app}/customer-delete" method="post" data-confirm="Xóa hồ sơ khách hàng này?"><ui:csrf/><input type="hidden" name="id" value="${customer.ma()}"><button class="btn btn-outline-danger"><i data-lucide="trash-2"></i> Xóa</button></form></c:if>
  </div></header>
  <div class="detail-grid">
    <section class="panel"><header class="panel-header"><div><h2>Thông tin khách hàng</h2></div></header>
      <dl class="panel-content detail-list">
        <div><dt>CCCD</dt><dd><c:out value="${customer.cccd()}"/></dd></div><div><dt>Điện thoại</dt><dd><c:out value="${customer.soDienThoai()}"/></dd></div>
        <div><dt>GPLX</dt><dd><c:out value="${customer.soGiayPhepLaiXe()}"/></dd></div><div><dt>Địa chỉ</dt><dd><c:out value="${customer.diaChi()}"/></dd></div>
      </dl>
    </section>
    <section class="panel"><header class="panel-header"><div><h2>Tổng hợp thuê xe</h2></div></header><dl class="panel-content detail-list">
      <div><dt>Số lượt đã nhận xe</dt><dd>${rentCount}</dd></div><div><dt>Tổng chi phí đã thanh toán</dt><dd>${d:money(rentTotal)}</dd></div>
    </dl></section>
  </div>
  <section class="panel"><header class="panel-header"><div><h2>Lịch sử thuê xe</h2></div></header><ui:hopDongTable rows="${history}"/></section>
</ui:layout>
