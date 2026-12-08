<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ attribute name="points" type="java.util.List" required="true" %>
<%@ attribute name="kind" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="money" type="java.lang.Boolean" required="true" %>
<c:choose><c:when test="${empty points}"><ui:emptyState label="Chưa có giao dịch trong kỳ"/></c:when>
<c:otherwise>
  <div class="chart-wrap chart-${kind}" data-chart="${kind}" data-money="${money}">
    <div class="chart-canvas"><canvas role="img" aria-label="<c:out value='${label}'/>"></canvas></div>
    <ul class="${kind eq 'doughnut' ? 'chart-legend' : 'visually-hidden'}">
      <c:forEach items="${points}" var="point" varStatus="index">
        <li data-point="<c:out value='${point.nhan()}'/>" data-value="${point.giaTri()}">
          <span class="legend-dot legend-${index.index}"></span><span><c:out value="${point.nhan()}"/></span>
          <strong data-format-value>${point.giaTri()}</strong>
        </li>
      </c:forEach>
    </ul>
  </div>
</c:otherwise></c:choose>
