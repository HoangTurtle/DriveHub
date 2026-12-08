<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <header class="page-heading"><div><h1>Hợp đồng thuê xe</h1><p>Theo dõi đặt xe, bàn giao và các giao dịch đã hoàn tất.</p></div><div class="button-row">
    <a class="btn btn-outline-secondary" href="${app}/calendar"><i data-lucide="calendar-days"></i> Lịch tuần</a>
    <a class="btn btn-primary" href="${app}/rent"><i data-lucide="plus"></i> Tạo hợp đồng</a>
  </div></header>
  <form class="panel filter-panel filter-fields" action="${app}/contracts" method="get">
    <label class="field filter-search">Tìm hợp đồng<span class="field-icon"><i data-lucide="search"></i><input class="form-control" name="q" maxlength="100" placeholder="Mã hợp đồng, khách hàng, biển số…" value="<c:out value='${param.q}'/>"></span></label>
    <label class="field">Trạng thái<select name="status" class="form-select"><option value="">Tất cả</option><c:forEach items="${statuses}" var="s"><option value="${s.name()}" ${param.status eq s.name() ? 'selected' : ''}><c:out value="${s}"/></option></c:forEach></select></label>
    <label class="field">Lịch từ<input class="form-control" type="date" name="from" value="<c:out value='${param.from}'/>"></label>
    <label class="field">Đến<input class="form-control" type="date" name="to" value="<c:out value='${param.to}'/>"></label>
    <button class="btn btn-primary"><i data-lucide="list-filter"></i> Áp dụng</button><a href="${app}/contracts" class="btn btn-outline-secondary">Đặt lại</a>
  </form>
  <section class="panel"><header class="panel-header"><div><h2>Danh sách hợp đồng</h2><p>${page.tong()} hợp đồng phù hợp</p></div><i class="panel-symbol" data-lucide="files"></i></header>
    <ui:hopDongTable rows="${page.danhSach()}"/>
  </section>
  <ui:pagination data="${page}" route="contracts"/>
</ui:layout>
