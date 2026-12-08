<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <header class="page-heading"><div><h1>Lịch thuê xe</h1><p>Lịch dự kiến theo tuần, từ ngày nhận đến trước ngày trả.</p></div><div class="button-row"><a class="btn btn-outline-secondary" href="${app}/contracts"><i data-lucide="files"></i> Hợp đồng</a><a class="btn btn-primary" href="${app}/rent"><i data-lucide="plus"></i> Đặt xe</a></div></header>
  <section class="panel"><header class="panel-header">
    <div><h2>${d:date(weekStart)} – ${d:date(weekEnd)}</h2></div>
    <div class="button-row"><a class="icon-btn" href="${app}/calendar?week=${weekStart.minusWeeks(1)}" title="Tuần trước" aria-label="Tuần trước"><i data-lucide="chevron-left"></i></a><a class="btn btn-outline-secondary btn-sm" href="${app}/calendar">Tuần này</a><a class="icon-btn" href="${app}/calendar?week=${weekStart.plusWeeks(1)}" title="Tuần sau" aria-label="Tuần sau"><i data-lucide="chevron-right"></i></a></div>
  </header>
  <div class="calendar-scroll"><div class="week-grid">
    <c:forEach items="${week}" var="day" varStatus="idx">
      <section class="calendar-day ${day.key eq today ? 'is-today' : ''}"><header><span>${idx.last ? 'Chủ nhật' : 'Thứ '.concat(idx.index + 2)}</span><strong>${day.key.getDayOfMonth()}/${day.key.getMonthValue()}</strong></header>
        <c:if test="${empty day.value}"><p class="muted calendar-empty">Trống</p></c:if>
        <c:forEach items="${day.value}" var="h"><a class="calendar-booking calendar-${h.trangThai().name()}" href="${app}/contract?id=${h.ma()}"><strong><c:out value="${h.xe()}"/></strong><small>${h.maHienThi()} · <c:out value="${h.khach()}"/></small><span><c:out value="${h.trangThai()}"/></span></a></c:forEach>
      </section>
    </c:forEach>
  </div></div></section>
</ui:layout>
