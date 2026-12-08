<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <header class="page-heading"><div><h1>Thống kê doanh thu</h1><p>Doanh thu ghi nhận theo ngày thanh toán của hợp đồng hoàn thành.</p></div>
    <a class="btn btn-outline-primary" href="${app}/revenue.csv?from=${from}&amp;to=${to}"><i data-lucide="download"></i> Xuất CSV</a>
  </header>
  <form class="panel filter-panel filter-fields" action="${app}/revenue" method="get">
    <label class="field">Từ ngày<input type="date" class="form-control" name="from" value="${from}" required></label><label class="field">Đến ngày<input type="date" class="form-control" name="to" value="${to}" required></label>
    <label class="field">Nhóm doanh thu<select class="form-select" name="group"><option value="day" ${group eq 'day' ? 'selected' : ''}>Theo ngày</option><option value="month" ${group eq 'month' ? 'selected' : ''}>Theo tháng</option><option value="year" ${group eq 'year' ? 'selected' : ''}>Theo năm</option></select></label>
    <button class="btn btn-primary"><i data-lucide="list-filter"></i> Áp dụng</button><a class="btn btn-outline-secondary" href="${app}/revenue">Đặt lại</a>
  </form>
  <section class="report-kpis" aria-label="Doanh thu tổng hợp">
    <article class="kpi"><span class="icon-box icon-blue"><i data-lucide="wallet"></i></span><div><span>Tổng doanh thu</span><strong>${d:money(report.baoCao().tong())}</strong></div></article>
    <article class="kpi"><span class="icon-box icon-green"><i data-lucide="file-check-2"></i></span><div><span>Hợp đồng hoàn thành</span><strong>${page.tong()}</strong></div></article>
    <article class="kpi"><span class="icon-box icon-indigo"><i data-lucide="chart-no-axes-combined"></i></span><div><span>Trung bình mỗi hợp đồng</span><strong>${d:money(report.trungBinh())}</strong></div></article>
  </section>
  <div class="dashboard-grid report-grid">
    <section class="panel"><header class="panel-header"><div><h2>Diễn biến doanh thu</h2><p>${d:date(from)} – ${d:date(to)}</p></div></header><div class="panel-content chart-content"><ui:chart points="${report.chuoi()}" kind="line" label="Diễn biến doanh thu" money="${true}"/></div></section>
    <section class="panel"><header class="panel-header"><div><h2>Doanh thu theo loại xe</h2></div></header><div class="panel-content chart-content"><ui:chart points="${report.loai()}" kind="doughnut" label="Doanh thu theo loại xe" money="${true}"/></div></section>
    <section class="panel top-vehicles"><header class="panel-header"><div><h2>Phương tiện được thuê nhiều nhất</h2><p>Số hợp đồng đã hoàn thành trong kỳ</p></div></header><div class="panel-content chart-content"><ui:chart points="${report.xe()}" kind="bar" label="Phương tiện được thuê nhiều nhất" money="${false}"/></div></section>
  </div>
  <section class="panel"><header class="panel-header"><div><h2>Chi tiết doanh thu</h2><p>Tiền cọc được đối trừ khi quyết toán.</p></div></header>
    <c:choose><c:when test="${empty page.danhSach()}"><ui:emptyState label="Chưa có thanh toán trong kỳ"/></c:when>
    <c:otherwise><div class="table-responsive"><table class="data-table"><thead><tr>
      <th>Thanh toán</th><th>Hợp đồng</th><th>Khách hàng</th><th>Phương tiện</th><th class="text-end">Tiền thuê</th><th class="text-end">Quá hạn</th><th class="text-end">Phụ phí</th><th class="text-end">Tổng</th>
    </tr></thead><tbody><c:forEach items="${page.danhSach()}" var="r"><tr>
      <td>${d:date(r.ngay())}</td><td><a class="table-link" href="${app}/contract?id=${r.maHopDong()}">${r.maHienThi()}</a></td><td><c:out value="${r.khach()}"/></td>
      <td><strong><c:out value="${r.xe()}"/></strong><small class="cell-note"><c:out value="${r.bienSo()}"/></small></td>
      <td class="text-end">${d:money(r.tienThue())}</td><td class="text-end">${d:money(r.phiQuaHan())}</td><td class="text-end">${d:money(r.phuPhi())}</td><td class="text-end"><strong>${d:money(r.tong())}</strong></td>
    </tr></c:forEach></tbody></table></div></c:otherwise></c:choose>
  </section>
  <ui:pagination data="${page}" route="revenue"/>
</ui:layout>
