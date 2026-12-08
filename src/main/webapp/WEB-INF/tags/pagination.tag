<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="data" type="service.HoSoService.Trang" required="true" %>
<%@ attribute name="route" required="true" %>
<div class="pager">
  <span><strong>${data.tong()}</strong> kết quả · Trang ${data.so()} / ${data.soTrang()}</span>
  <c:if test="${data.soTrang() gt 1}">
    <c:url value="/app/${route}" var="prev">
      <c:forEach items="${param}" var="f"><c:if test="${f.key ne 'p' and f.key ne 'edit'}"><c:param name="${f.key}" value="${f.value}"/></c:if></c:forEach>
      <c:param name="p" value="${data.so() - 1}"/>
    </c:url>
    <c:url value="/app/${route}" var="next">
      <c:forEach items="${param}" var="f"><c:if test="${f.key ne 'p' and f.key ne 'edit'}"><c:param name="${f.key}" value="${f.value}"/></c:if></c:forEach>
      <c:param name="p" value="${data.so() + 1}"/>
    </c:url>
    <nav class="button-row" aria-label="Phân trang">
      <c:choose><c:when test="${data.so() gt 1}"><a class="btn btn-outline-secondary" href="<c:out value='${prev}'/>"><i data-lucide="chevron-left"></i> Trước</a></c:when>
        <c:otherwise><button class="btn btn-outline-secondary" disabled><i data-lucide="chevron-left"></i> Trước</button></c:otherwise></c:choose>
      <c:choose><c:when test="${data.so() lt data.soTrang()}"><a class="btn btn-outline-secondary" href="<c:out value='${next}'/>">Sau <i data-lucide="chevron-right"></i></a></c:when>
        <c:otherwise><button class="btn btn-outline-secondary" disabled>Sau <i data-lucide="chevron-right"></i></button></c:otherwise></c:choose>
    </nav>
  </c:if>
</div>
