<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <header class="page-heading"><div><h1>Quản lý phương tiện</h1><p>Theo dõi hồ sơ, giá thuê và tình trạng đội xe.</p></div><div class="button-row">
    <c:choose><c:when test="${empty editVehicle}"><button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#vehicleEdit"><i data-lucide="plus"></i> Thêm phương tiện</button></c:when>
      <c:otherwise><a class="btn btn-primary" href="${app}/vehicles"><i data-lucide="list"></i> Về danh sách</a></c:otherwise></c:choose>
  </div></header>
  <form class="panel filter-panel" action="${app}/vehicles" method="get">
    <div class="filter-fields">
      <label class="field filter-search">Tìm phương tiện<span class="field-icon"><i data-lucide="search"></i><input class="form-control" name="q" maxlength="100" placeholder="Tên xe, biển số…" value="<c:out value='${param.q}'/>"></span></label>
      <label class="field">Loại xe<select class="form-select" name="type"><option value="">Tất cả</option><c:forEach items="${types}" var="t"><option value="${t.name()}" ${param.type eq t.name() ? 'selected' : ''}><c:out value="${t}"/></option></c:forEach></select></label>
      <label class="field">Hãng xe<select class="form-select" name="brand"><option value="">Tất cả</option><c:forEach items="${brands}" var="brand"><option ${param.brand eq brand ? 'selected' : ''}><c:out value="${brand}"/></option></c:forEach></select></label>
      <label class="field">Trạng thái<select class="form-select" name="status"><option value="">Tất cả</option><c:forEach items="${statuses}" var="s"><option value="${s.name()}" ${param.status eq s.name() ? 'selected' : ''}><c:out value="${s}"/></option></c:forEach></select></label>
      <label class="field">Sắp xếp<select class="form-select" name="sort"><option value="">Mới nhất</option><option value="low" ${param.sort eq 'low' ? 'selected' : ''}>Giá thấp đến cao</option><option value="high" ${param.sort eq 'high' ? 'selected' : ''}>Giá cao đến thấp</option><option value="name" ${param.sort eq 'name' ? 'selected' : ''}>Tên A–Z</option></select></label>
    </div>
    <div class="filter-fields range-filter">
      <label class="field">Giá từ (₫)<input class="form-control" type="number" min="0" step=".01" name="min" value="<c:out value='${param.min}'/>" placeholder="0"></label>
      <label class="field">Đến (₫)<input class="form-control" type="number" min="0" step=".01" name="max" value="<c:out value='${param.max}'/>" placeholder="Không giới hạn"></label>
      <button class="btn btn-primary" type="submit"><i data-lucide="list-filter"></i> Áp dụng</button><a href="${app}/vehicles" class="btn btn-outline-secondary">Đặt lại</a>
    </div>
  </form>
  <div class="list-bar"><strong>Đội xe <span class="count-pill">${page.tong()}</span></strong>
    <div class="segmented" aria-label="Kiểu hiển thị" data-view-switch>
      <button type="button" class="icon-btn" data-view="grid" title="Dạng lưới" aria-label="Dạng lưới" aria-pressed="true"><i data-lucide="grid-2x2"></i></button>
      <button type="button" class="icon-btn" data-view="table" title="Dạng bảng" aria-label="Dạng bảng" aria-pressed="false"><i data-lucide="list"></i></button>
    </div>
  </div>
  <c:choose><c:when test="${empty page.danhSach()}"><section class="panel"><ui:emptyState label="Không có phương tiện phù hợp"/></section></c:when>
  <c:otherwise>
    <div class="vehicle-grid" data-view-panel="grid"><c:forEach items="${page.danhSach()}" var="x">
      <article class="panel vehicle-card">
        <a class="vehicle-visual" href="${app}/vehicle?id=${x.ma()}" aria-label="Xem <c:out value='${x.hang()} ${x.ten()}'/>">
          <img src="${app}/image?id=${x.ma()}" alt="<c:out value='${x.hang()} ${x.ten()}'/>" loading="lazy">
          <span class="vehicle-badge"><ui:badge state="${x.trangThai()}"/></span>
        </a>
        <div class="vehicle-body">
          <span class="plate"><c:out value="${x.bienSo()}"/></span>
          <h2><c:out value="${x.hang()} ${x.ten()}"/></h2>
          <div class="vehicle-spec"><span><i data-lucide="car-front"></i> <c:out value="${x.loai()}"/></span><c:if test="${not empty x.soCho()}"><span><i data-lucide="users-round"></i> ${x.soCho()} chỗ</span></c:if><c:if test="${not empty x.nam()}"><span><i data-lucide="calendar"></i> ${x.nam()}</span></c:if><c:if test="${not empty x.mau()}"><span><i data-lucide="palette"></i> <c:out value="${x.mau()}"/></span></c:if></div>
          <div class="vehicle-footer"><strong>${d:money(x.giaThueNgay())}<small> / ngày</small></strong><a class="btn btn-outline-primary btn-sm" href="${app}/vehicle?id=${x.ma()}">Chi tiết <i data-lucide="arrow-up-right"></i></a></div>
        </div>
      </article>
    </c:forEach></div>
    <section class="panel" data-view-panel="table" hidden><div class="table-responsive"><table class="data-table">
      <thead><tr><th>Phương tiện</th><th>Biển số</th><th>Loại</th><th>Năm / màu / chỗ</th><th>Giá / ngày</th><th>Trạng thái</th><th class="text-end">Thao tác</th></tr></thead>
      <tbody><c:forEach items="${page.danhSach()}" var="x"><tr>
        <td><strong><c:out value="${x.hang()} ${x.ten()}"/></strong></td><td><span class="plate"><c:out value="${x.bienSo()}"/></span></td><td><c:out value="${x.loai()}"/></td>
        <td><c:out value="${x.nam()}" default="—"/> / <c:out value="${x.mau()}" default="—"/> / <c:out value="${x.soCho()}" default="—"/></td>
        <td>${d:money(x.giaThueNgay())}</td><td><ui:badge state="${x.trangThai()}"/></td>
        <td class="text-end"><a class="btn btn-outline-primary btn-sm" href="${app}/vehicle?id=${x.ma()}">Chi tiết</a> <a class="icon-btn inline-icon-btn" href="${app}/vehicles?edit=${x.ma()}" title="Sửa phương tiện" aria-label="Sửa phương tiện"><i data-lucide="pencil"></i></a></td>
      </tr></c:forEach></tbody>
    </table></div></section>
  </c:otherwise></c:choose>
  <ui:pagination data="${page}" route="vehicles"/>
  <ui:vehicleForm item="${editVehicle}"/>
</ui:layout>
