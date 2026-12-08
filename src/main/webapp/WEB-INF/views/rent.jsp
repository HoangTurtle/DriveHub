<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <header class="page-heading"><div><h1>Tạo hợp đồng thuê xe</h1><p>Chọn khách hàng, thời gian và phương tiện cho lượt thuê.</p></div><a class="btn btn-outline-secondary" href="${app}/contracts"><i data-lucide="files"></i> Danh sách hợp đồng</a></header>
  <ol class="stepper" aria-label="Các bước thuê xe">
    <c:forTokens items="Khách hàng,Thời gian,Phương tiện,Chi phí,Tạo hợp đồng" delims="," var="label" varStatus="loop">
      <li class="${step eq loop.count ? 'step-current' : (step gt loop.count ? 'step-done' : '')}" aria-current="${step eq loop.count ? 'step' : 'false'}">
        <span class="step-number"><c:choose><c:when test="${step gt loop.count}"><i data-lucide="check"></i></c:when><c:otherwise>${loop.count}</c:otherwise></c:choose></span><strong>${label}</strong>
      </li>
    </c:forTokens>
  </ol>
  <c:if test="${step gt 1}"><div class="selection-strip">
    <span><i data-lucide="user-round"></i> <strong><c:out value="${customer.hoTen()}"/></strong></span>
    <c:if test="${step gt 2}"><span><i data-lucide="calendar-range"></i> ${d:date(start)} – ${d:date(end)}</span><span class="summary-pill">${days} ngày</span></c:if>
  </div></c:if>
  <c:choose>
    <c:when test="${step eq 1}">
      <section class="panel"><header class="panel-header"><div><h2>Chọn khách hàng</h2><p>Tìm theo họ tên, số CCCD hoặc điện thoại.</p></div><button type="button" class="btn btn-outline-primary" data-bs-toggle="modal" data-bs-target="#customerEdit"><i data-lucide="user-plus"></i> Thêm khách hàng</button></header>
        <form action="${app}/rent" method="get" class="panel-content filter-fields">
          <label class="field filter-search">Tìm hồ sơ<span class="field-icon"><i data-lucide="search"></i><input class="form-control" name="q" maxlength="100" value="<c:out value='${param.q}'/>" placeholder="Nhập từ khóa"></span></label>
          <button class="btn btn-outline-secondary">Tìm kiếm</button>
        </form>
        <c:if test="${empty customers}"><ui:emptyState label="Không có hồ sơ phù hợp"/></c:if>
        <div class="choice-list"><c:forEach items="${customers}" var="k">
          <div class="choice-row"><span class="avatar"><c:out value="${fn:toUpperCase(fn:substring(k.hoTen(),0,1))}"/></span><div class="choice-label"><strong><c:out value="${k.hoTen()}"/></strong><small><c:out value="${k.soDienThoai()}"/> · CCCD <c:out value="${k.cccd()}"/></small></div>
          <a class="btn btn-primary btn-sm" href="${app}/rent?step=2&amp;customer=${k.ma()}" aria-label="Chọn <c:out value='${k.hoTen()}'/>">Chọn <i data-lucide="arrow-right"></i></a></div>
        </c:forEach></div>
      </section>
      <ui:customerForm rent="${true}"/>
    </c:when>
    <c:when test="${step eq 2}">
      <section class="panel wizard-panel"><header class="panel-header"><div><h2>Chọn thời gian thuê</h2><p>Tiền thuê tính từ ngày nhận đến trước ngày trả.</p></div><i class="panel-symbol" data-lucide="calendar-range"></i></header>
        <form action="${app}/rent" method="get" class="panel-content" data-rent-dates>
          <input type="hidden" name="step" value="3"><input type="hidden" name="customer" value="${customer.ma()}">
          <div class="form-grid">
            <label class="field">Ngày nhận xe<input class="form-control" name="start" type="date" min="${today}" value="${start}" required></label>
            <label class="field">Ngày trả dự kiến<input class="form-control" name="end" type="date" min="${start.plusDays(1)}" value="${end}" required></label>
          </div>
          <div class="form-actions"><a class="btn btn-outline-secondary" href="${app}/rent"><i data-lucide="arrow-left"></i> Quay lại</a><button class="btn btn-primary">Tìm xe còn trống <i data-lucide="arrow-right"></i></button></div>
        </form>
      </section>
    </c:when>
    <c:when test="${step eq 3}">
      <section class="panel"><header class="panel-header"><div><h2>Chọn phương tiện</h2><p>${fn:length(choices)} xe còn trống trong khoảng thời gian đã chọn.</p></div>
        <a class="btn btn-outline-secondary" href="${app}/rent?step=2&amp;customer=${customer.ma()}&amp;start=${start}&amp;end=${end}"><i data-lucide="arrow-left"></i> Sửa lịch</a></header>
        <c:if test="${empty choices}"><ui:emptyState label="Không có xe còn trống trong khoảng này"/></c:if>
        <div class="choice-list"><c:forEach items="${choices}" var="x">
          <div class="choice-row"><img class="choice-img" src="${app}/image?id=${x.ma()}" loading="lazy" alt=""><div class="choice-label"><strong><c:out value="${x.hang()} ${x.ten()}"/></strong><small><c:out value="${x.bienSo()}"/> · <c:out value="${x.loai()}"/></small></div>
          <span class="choice-rate">${d:money(x.giaThueNgay())}<small> / ngày</small></span>
          <a class="btn btn-primary btn-sm" href="${app}/rent?step=4&amp;customer=${customer.ma()}&amp;start=${start}&amp;end=${end}&amp;vehicle=${x.ma()}" aria-label="Chọn <c:out value='${x.hang()} ${x.ten()}'/>">Chọn <i data-lucide="arrow-right"></i></a></div>
        </c:forEach></div>
      </section>
    </c:when>
    <c:otherwise>
      <section class="panel wizard-panel"><header class="panel-header"><div><h2>Xác nhận chi phí</h2><p>Kiểm tra thông tin trước khi tạo hợp đồng.</p></div><i class="panel-symbol" data-lucide="receipt-text"></i></header>
        <form action="${app}/rent" method="post" class="panel-content">
          <ui:csrf/><input type="hidden" name="customer" value="${customer.ma()}"><input type="hidden" name="vehicle" value="${vehicle.ma()}">
          <input type="hidden" name="start" value="${start}"><input type="hidden" name="end" value="${end}"><input type="hidden" name="rate" value="${vehicle.giaThueNgay()}">
          <dl class="detail-list quote-list"><div><dt>Xe đã chọn</dt><dd><c:out value="${vehicle.hang()} ${vehicle.ten()}"/> · <c:out value="${vehicle.bienSo()}"/></dd></div>
            <div><dt>Đơn giá mỗi ngày</dt><dd>${d:money(vehicle.giaThueNgay())}</dd></div><div><dt>Tiền thuê dự kiến (${days} ngày)</dt><dd>${d:money(vehicle.giaThueNgay() * days)}</dd></div></dl>
          <div class="form-grid"><label class="field">Tiền cọc đã nhận (₫)<input type="number" min="0" max="9999999999999.99" step=".01" class="form-control" name="deposit" value="0" required></label>
            <label class="field field-wide">Ghi chú<textarea class="form-control" name="notes" maxlength="500" rows="3"></textarea></label></div>
          <div class="form-actions"><a class="btn btn-outline-secondary" href="${app}/rent?step=3&amp;customer=${customer.ma()}&amp;start=${start}&amp;end=${end}"><i data-lucide="arrow-left"></i> Đổi xe</a><button class="btn btn-primary" type="submit"><i data-lucide="file-check-2"></i> Tạo hợp đồng</button></div>
        </form>
      </section>
    </c:otherwise>
  </c:choose>
</ui:layout>
