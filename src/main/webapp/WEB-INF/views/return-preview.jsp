<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <a class="back-link" href="${app}/returns?id=${contract.ma()}"><i data-lucide="arrow-left"></i> Trả xe</a>
  <header class="page-heading"><div><h1>Xác nhận trả xe</h1><p>${contract.maHienThi()} · <c:out value="${contract.xe()}"/> · <c:out value="${contract.khach()}"/></p></div></header>
  <section class="panel wizard-panel"><header class="panel-header"><div><h2>Chi phí và thanh toán</h2><p>Ngày trả ${d:date(returnDate)} · Xe chuyển sang ${maintenance ? 'Đang bảo dưỡng' : 'Sẵn sàng'}</p></div><i class="panel-symbol" data-lucide="receipt-text"></i></header>
    <form class="panel-content" method="post" action="${app}/return">
      <ui:csrf/><input type="hidden" name="id" value="${contract.ma()}"><input type="hidden" name="date" value="${returnDate}">
      <input type="hidden" name="fee" value="${quote.phuPhi()}"><input type="hidden" name="lateRate" value="${quote.tyLe()}"><input type="hidden" name="total" value="${quote.tongTien()}">
      <c:if test="${maintenance}"><input type="hidden" name="maintenance" value="1"></c:if>
      <ui:settlement amounts="${quote}"/>
      <div class="form-actions"><a class="btn btn-outline-secondary" href="${app}/returns?id=${contract.ma()}">Sửa thông tin</a><button class="btn btn-primary"><i data-lucide="circle-check"></i> Xác nhận thanh toán và trả xe</button></div>
    </form>
  </section>
</ui:layout>
