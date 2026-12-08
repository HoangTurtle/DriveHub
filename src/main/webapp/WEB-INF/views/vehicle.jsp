<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <a class="back-link" href="${app}/vehicles"><i data-lucide="arrow-left"></i> Phương tiện</a>
  <header class="page-heading"><div><h1><c:out value="${vehicle.hang()} ${vehicle.ten()}"/></h1><p><span class="plate"><c:out value="${vehicle.bienSo()}"/></span> <ui:badge state="${vehicle.trangThai()}"/></p></div>
    <div class="button-row"><a class="btn btn-outline-primary" href="${app}/vehicles?edit=${vehicle.ma()}"><i data-lucide="pencil"></i> Sửa phương tiện</a>
    <c:if test="${empty history}"><form action="${app}/vehicle-delete" method="post" data-confirm="Xóa phương tiện này?"><ui:csrf/><input type="hidden" name="id" value="${vehicle.ma()}"><button class="btn btn-outline-danger"><i data-lucide="trash-2"></i> Xóa</button></form></c:if></div>
  </header>
  <div class="detail-grid">
    <div class="panel detail-photo"><img src="${app}/image?id=${vehicle.ma()}" alt="<c:out value='${vehicle.hang()} ${vehicle.ten()}'/>"></div>
    <section class="panel"><header class="panel-header"><div><h2>Thông tin phương tiện</h2></div></header>
      <dl class="panel-content detail-list">
        <div><dt>Giá thuê</dt><dd>${d:money(vehicle.giaThueNgay())} / ngày</dd></div><div><dt>Loại xe</dt><dd><c:out value="${vehicle.loai()}"/></dd></div>
        <div><dt>Năm sản xuất</dt><dd><c:out value="${vehicle.nam()}" default="—"/></dd></div><div><dt>Số chỗ</dt><dd><c:out value="${vehicle.soCho()}" default="—"/></dd></div>
        <div><dt>Màu sắc</dt><dd><c:out value="${empty vehicle.mau() ? '—' : vehicle.mau()}"/></dd></div>
        <div><dt>Ghi chú</dt><dd><c:out value="${empty vehicle.ghiChu() ? '—' : vehicle.ghiChu()}"/></dd></div>
      </dl>
    </section>
  </div>
  <section class="panel"><header class="panel-header"><div><h2>Lịch sử thuê xe</h2><p>Các hợp đồng liên quan đến phương tiện.</p></div></header><ui:hopDongTable rows="${history}"/></section>
</ui:layout>
