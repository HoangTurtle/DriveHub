<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <c:set var="h" value="${contract}"/>
  <a class="back-link" href="${app}/contracts"><i data-lucide="arrow-left"></i> Hợp đồng</a>
  <header class="page-heading"><div><h1>${h.maHienThi()} <ui:badge state="${h.trangThai()}"/></h1><p>Lập ngày ${d:date(h.ngayTao().toLocalDate())}</p></div>
    <div class="button-row">
      <a class="btn btn-outline-secondary" href="${app}/pdf?id=${h.ma()}" target="_blank" rel="noopener"><i data-lucide="printer"></i> Mở để in</a>
      <a class="btn btn-outline-primary" href="${app}/pdf?id=${h.ma()}&amp;download=1"><i data-lucide="download"></i> Tải hợp đồng PDF</a>
      <c:if test="${h.trangThai().name() eq 'DANG_THUE'}"><a class="btn btn-primary" href="${app}/returns?id=${h.ma()}"><i data-lucide="corner-down-left"></i> Trả xe</a></c:if>
    </div>
  </header>
  <div class="detail-grid">
    <section class="panel"><header class="panel-header"><div><h2>Khách thuê</h2></div><a class="text-link" href="${app}/customer?id=${h.maKhach()}">Hồ sơ <i data-lucide="arrow-up-right"></i></a></header>
      <dl class="panel-content detail-list"><div><dt>Họ và tên</dt><dd><c:out value="${h.khach()}"/></dd></div><div><dt>Điện thoại</dt><dd><c:out value="${h.dienThoai()}"/></dd></div>
        <div><dt>CCCD</dt><dd><c:out value="${h.cccd()}"/></dd></div><div><dt>GPLX</dt><dd><c:out value="${h.giayPhep()}"/></dd></div><div class="field-wide"><dt>Địa chỉ</dt><dd><c:out value="${h.diaChi()}"/></dd></div>
      </dl>
    </section>
    <section class="panel"><header class="panel-header"><div><h2>Phương tiện và lịch thuê</h2></div><a class="text-link" href="${app}/vehicle?id=${h.maXe()}">Phương tiện <i data-lucide="arrow-up-right"></i></a></header>
      <dl class="panel-content detail-list">
        <div><dt>Phương tiện</dt><dd><c:out value="${h.xe()}"/> · <c:out value="${h.bienSo()}"/></dd></div><div><dt>Đơn giá đã lưu</dt><dd>${d:money(h.donGia())} / ngày</dd></div>
        <div><dt>Nhận theo lịch</dt><dd>${d:date(h.nhan())}</dd></div><div><dt>Trả dự kiến</dt><dd>${d:date(h.duKien())}</dd></div>
        <div><dt>Bàn giao thực tế</dt><dd>${d:date(h.daNhan())}</dd></div><div><dt>Tiền thuê dự kiến</dt><dd>${d:money(h.tienDuKien())}</dd></div>
        <div><dt>Tiền cọc</dt><dd>${d:money(h.coc())}</dd></div><c:if test="${not empty h.ghiChu()}"><div class="field-wide"><dt>Ghi chú</dt><dd><c:out value="${h.ghiChu()}"/></dd></div></c:if>
      </dl>
    </section>
  </div>
  <c:if test="${h.trangThai().name() eq 'DA_DAT'}">
    <div class="detail-grid">
      <section class="panel"><header class="panel-header"><div><h2>Bàn giao xe</h2><p>Xác nhận khi khách đã nhận phương tiện.</p></div><i class="panel-symbol" data-lucide="key-round"></i></header>
        <div class="panel-content">
          <c:choose><c:when test="${today.isBefore(h.nhan())}"><p class="muted">Có thể bàn giao từ ngày ${d:date(h.nhan())}.</p></c:when>
          <c:otherwise><form method="post" action="${app}/handover" class="filter-fields">
            <ui:csrf/><input type="hidden" name="id" value="${h.ma()}">
            <label class="field">Ngày bàn giao<input type="date" class="form-control" name="date" min="${h.nhan()}" max="${today.isBefore(h.duKien()) ? today : h.duKien().minusDays(1)}" value="${today.isBefore(h.duKien()) ? today : h.duKien().minusDays(1)}" required></label>
            <button class="btn btn-primary">Xác nhận bàn giao</button>
          </form></c:otherwise></c:choose>
        </div>
      </section>
      <section class="panel"><header class="panel-header"><div><h2>Hủy đặt xe</h2><p>Ghi nhận hoàn lại ${d:money(h.coc())} tiền cọc.</p></div><i class="panel-symbol" data-lucide="x-circle"></i></header>
        <form class="panel-content" method="post" action="${app}/cancel" data-confirm="Xác nhận hủy hợp đồng và hoàn cọc?"><ui:csrf/><input type="hidden" name="id" value="${h.ma()}"><button class="btn btn-outline-danger">Hủy hợp đồng</button></form>
      </section>
    </div>
  </c:if>
  <c:if test="${not empty h.ngayHuy()}">
    <section class="panel"><header class="panel-header"><div><h2>Đã hủy hợp đồng</h2><p>Ngày hủy ${d:date(h.ngayHuy().toLocalDate())}</p></div></header>
      <div class="panel-content">Đã ghi nhận hoàn cọc <strong>${d:money(h.daHoanCoc())}</strong>.</div>
    </section>
  </c:if>
  <c:if test="${not empty h.thanhToan()}">
    <section class="panel"><header class="panel-header"><div><h2>Thanh toán</h2><p>Trả xe ${d:date(h.thanhToan().ngayTra())} · Thanh toán ${d:date(h.thanhToan().ngayThu().toLocalDate())}</p></div>
      <div class="button-row"><a class="btn btn-outline-secondary" href="${app}/pdf?id=${h.ma()}&amp;receipt=1" target="_blank" rel="noopener"><i data-lucide="printer"></i> In phiếu</a>
        <a class="btn btn-outline-primary" href="${app}/pdf?id=${h.ma()}&amp;receipt=1&amp;download=1"><i data-lucide="download"></i> Tải phiếu PDF</a></div></header>
      <div class="panel-content"><ui:settlement amounts="${h.thanhToan().chiPhi()}"/></div>
    </section>
  </c:if>
</ui:layout>
