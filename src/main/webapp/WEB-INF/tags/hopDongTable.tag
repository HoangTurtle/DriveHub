<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="d" uri="urn:drivehub" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ attribute name="rows" type="java.util.List" required="true" %>
<%@ attribute name="returns" type="java.lang.Boolean" required="false" %>
<c:choose><c:when test="${empty rows}"><ui:emptyState label="Không có hợp đồng phù hợp"/></c:when>
<c:otherwise>
<div class="table-responsive"><table class="data-table">
  <thead><tr><th>Hợp đồng</th><th>Khách hàng</th><th>Phương tiện</th><th>Nhận xe</th><th>Trả dự kiến</th><th>Trạng thái</th><c:if test="${returns}"><th class="text-end">Thao tác</th></c:if></tr></thead>
  <tbody>
    <c:forEach items="${rows}" var="h">
      <tr>
        <td><a class="table-link" href="${app}/contract?id=${h.ma()}">${h.maHienThi()}</a></td>
        <td><c:out value="${h.khach()}"/></td>
        <td><strong><c:out value="${h.xe()}"/></strong><small class="cell-note"><c:out value="${h.bienSo()}"/></small></td>
        <td>${d:date(h.nhan())}</td><td>${d:date(h.duKien())}</td><td><ui:badge state="${h.trangThai()}"/></td>
        <c:if test="${returns}"><td class="text-end"><a class="btn btn-outline-primary btn-sm" href="${app}/returns?id=${h.ma()}" aria-label="Trả xe ${h.maHienThi()}">Trả xe <i data-lucide="arrow-up-right"></i></a></td></c:if>
      </tr>
    </c:forEach>
  </tbody>
</table></div>
</c:otherwise></c:choose>
