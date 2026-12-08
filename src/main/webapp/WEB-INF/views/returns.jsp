<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <header class="page-heading"><div><h1>Trả xe</h1><p>Kiểm tra tình trạng xe, tính chi phí và quyết toán hợp đồng.</p></div></header>
  <c:if test="${not empty settled}"><p class="selection-strip"><i data-lucide="info"></i> Hợp đồng ${settled.maHienThi()} hiện ở trạng thái <ui:badge state="${settled.trangThai()}"/> <a class="text-link" href="${app}/contract?id=${settled.ma()}">Xem hợp đồng</a></p></c:if>
  <c:if test="${not empty contract}">
    <section class="panel wizard-panel return-panel"><header class="panel-header"><div><h2>Tiếp nhận xe · ${contract.maHienThi()}</h2>
      <p><c:out value="${contract.khach()}"/> · <c:out value="${contract.xe()}"/> · <c:out value="${contract.bienSo()}"/></p></div><a class="text-link" href="${app}/contract?id=${contract.ma()}">Hợp đồng <i data-lucide="arrow-up-right"></i></a></header>
      <form action="${app}/return-preview" method="post" class="panel-content">
        <ui:csrf/><input type="hidden" name="id" value="${contract.ma()}">
        <dl class="detail-list quote-list">
          <div><dt>Ngày bàn giao</dt><dd>${d:date(contract.daNhan())}</dd></div><div><dt>Trả dự kiến</dt><dd>${d:date(contract.duKien())}</dd></div>
          <div><dt>Tiền cọc đã nhận</dt><dd>${d:money(contract.coc())}</dd></div><div><dt>Tỷ lệ phí quá hạn</dt><dd>${lateRate.stripTrailingZeros().toPlainString()}%</dd></div>
        </dl>
        <div class="form-grid">
          <label class="field">Ngày trả thực tế<input type="date" class="form-control" name="date" min="${contract.daNhan()}" max="${today}" value="${today}" required></label>
          <label class="field">Phụ phí hoặc hư hỏng (₫)<input type="number" class="form-control" name="fee" min="0" max="9999999999999.99" step=".01" value="0" required></label>
          <label class="field-wide check-row"><input class="form-check-input" type="checkbox" name="maintenance" value="1"> Chuyển xe sang bảo dưỡng sau khi trả</label>
        </div>
        <div class="form-actions"><a class="btn btn-outline-secondary" href="${app}/returns">Đóng</a><button class="btn btn-primary"><i data-lucide="calculator"></i> Tính chi phí</button></div>
      </form>
    </section>
  </c:if>
  <form action="${app}/returns" method="get" class="panel filter-panel filter-fields">
    <label class="field filter-search">Tìm hợp đồng đang thuê<span class="field-icon"><i data-lucide="search"></i><input class="form-control" name="q" maxlength="100" placeholder="Mã hợp đồng, khách hàng hoặc biển số…" value="<c:out value='${param.q}'/>"></span></label>
    <button class="btn btn-primary">Tìm kiếm</button><a class="btn btn-outline-secondary" href="${app}/returns">Đặt lại</a>
  </form>
  <section class="panel"><header class="panel-header"><div><h2>Hợp đồng đang thuê</h2><p>${page.tong()} kết quả</p></div><i class="panel-symbol" data-lucide="corner-down-left"></i></header>
    <ui:hopDongTable rows="${page.danhSach()}" returns="${true}"/></section>
  <ui:pagination data="${page}" route="returns"/>
</ui:layout>
