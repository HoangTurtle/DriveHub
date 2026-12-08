<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <section class="dash-hero">
    <div class="hero-content">
      <h1>Tổng quan vận hành</h1>
      <p>Xin chào, <strong><c:out value="${account.hoTen()}"/></strong>. Theo dõi đội xe, lịch thuê và các lượt trả xe hôm nay.</p>
      <div class="button-row">
        <a class="btn btn-hero" href="${app}/rent"><i data-lucide="plus"></i> Tạo hợp đồng</a>
        <a class="btn btn-hero-secondary" href="${app}/calendar"><i data-lucide="calendar-days"></i> Lịch thuê</a>
      </div>
    </div>
  </section>
  <section class="kpi-grid" aria-label="Chỉ số vận hành">
    <article class="kpi"><span class="icon-box icon-blue"><i data-lucide="car-front"></i></span><div><span>Tổng phương tiện</span><strong>${stats.tongXe()}</strong></div></article>
    <article class="kpi"><span class="icon-box icon-green"><i data-lucide="circle-check"></i></span><div><span>Sẵn sàng</span><strong>${stats.doiXe().get(0).giaTri()}</strong></div></article>
    <article class="kpi"><span class="icon-box icon-indigo"><i data-lucide="key-round"></i></span><div><span>Đang thuê</span><strong>${stats.doiXe().get(1).giaTri()}</strong></div></article>
    <article class="kpi"><span class="icon-box icon-warn"><i data-lucide="wrench"></i></span><div><span>Bảo dưỡng</span><strong>${stats.doiXe().get(2).giaTri()}</strong></div></article>
    <article class="kpi"><span class="icon-box icon-slate"><i data-lucide="files"></i></span><div><span>Hợp đồng hoạt động</span><strong>${stats.hopDongDangHoatDong()}</strong></div></article>
    <c:choose><c:when test="${account.laAdmin()}">
      <article class="kpi"><span class="icon-box icon-blue"><i data-lucide="wallet"></i></span><div><span>Doanh thu tháng</span><strong title="${d:money(stats.doanhThuThang())}">${d:compact(stats.doanhThuThang())} ₫</strong></div></article>
    </c:when><c:otherwise>
      <article class="kpi"><span class="icon-box icon-warn"><i data-lucide="clock-alert"></i></span><div><span>Xe quá hạn trả</span><strong>${overdue}</strong></div></article>
    </c:otherwise></c:choose>
  </section>
  <div class="dashboard-grid">
    <c:if test="${account.laAdmin()}">
      <section class="panel trend-panel">
        <header class="panel-header"><div><h2>Xu hướng doanh thu</h2><p>Doanh thu từ các hợp đồng đã thanh toán</p></div><span class="summary-pill"><i data-lucide="calendar-range"></i> 6 tháng</span></header>
        <div class="panel-content chart-content"><ui:chart points="${stats.doanhThu()}" kind="line" label="Doanh thu theo tháng" money="${true}"/></div>
      </section>
    </c:if>
    <section class="panel fleet-panel">
      <header class="panel-header"><div><h2>Trạng thái đội xe</h2><p>Phân bổ ${stats.tongXe()} phương tiện</p></div><i class="panel-symbol" data-lucide="chart-pie"></i></header>
      <div class="panel-content chart-content"><ui:chart points="${stats.doiXe()}" kind="doughnut" label="Phương tiện theo trạng thái" money="${false}"/></div>
    </section>
    <section class="panel recent-panel">
      <header class="panel-header"><div><h2>Hợp đồng gần đây</h2><p>Các hợp đồng mới nhất</p></div><a class="text-link" href="${app}/contracts">Xem tất cả <i data-lucide="arrow-up-right"></i></a></header>
      <ui:hopDongTable rows="${recent}"/>
    </section>
    <section class="panel available-panel">
      <header class="panel-header"><div><h2>Xe sẵn sàng</h2><p>Theo trạng thái hiện tại của đội xe</p></div><a class="text-link" href="${app}/vehicles?status=SAN_SANG">Đội xe <i data-lucide="arrow-up-right"></i></a></header>
      <c:choose><c:when test="${empty available}"><ui:emptyState label="Chưa có phương tiện sẵn sàng"/></c:when>
      <c:otherwise><div class="available-list">
        <c:forEach items="${available}" var="x">
          <a class="available-row" href="${app}/vehicle?id=${x.ma()}">
            <img src="${app}/image?id=${x.ma()}" alt="" width="64" height="40" loading="lazy">
            <span><strong><c:out value="${x.hang()} ${x.ten()}"/></strong><small><c:out value="${x.bienSo()}"/></small></span>
            <span class="available-rate">${d:money(x.giaThueNgay())}<small>/ ngày</small></span>
          </a>
        </c:forEach>
      </div></c:otherwise></c:choose>
    </section>
    <section class="panel due-panel">
      <header class="panel-header"><div><h2>Lịch trả xe cần theo dõi</h2><p>Quá hạn và đến hạn trong 7 ngày tới</p></div><a class="text-link" href="${app}/returns">Trả xe <i data-lucide="arrow-up-right"></i></a></header>
      <c:choose><c:when test="${empty due}"><ui:emptyState label="Không có xe cần theo dõi trong kỳ"/></c:when>
      <c:otherwise><div class="table-responsive"><table class="data-table"><thead><tr><th>Hợp đồng</th><th>Xe</th><th>Khách hàng</th><th>Hạn trả</th><th>Tiến độ</th></tr></thead><tbody>
        <c:forEach items="${due}" var="h">
          <tr><td><a class="table-link" href="${app}/returns?id=${h.ma()}">${h.maHienThi()}</a></td><td><c:out value="${h.xe()}"/></td><td><c:out value="${h.khach()}"/></td><td>${d:date(h.duKien())}</td>
          <td><span class="status ${h.duKien().isBefore(today) ? 'status-danger' : 'status-BAO_DUONG'}"><span class="status-dot"></span>${h.duKien().isBefore(today) ? 'Quá hạn' : 'Sắp đến hạn'}</span></td></tr>
        </c:forEach>
      </tbody></table></div></c:otherwise></c:choose>
    </section>
  </div>
</ui:layout>
