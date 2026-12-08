<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<c:set var="code" value="${requestScope['javax.servlet.error.status_code']}"/>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<!doctype html><html lang="vi"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Lỗi ${code} | DriveHub</title>
<link rel="icon" href="${base}/assets/images/drivehub-icon.png" type="image/png">
  <link rel="stylesheet" href="${base}/assets/vendor/bootstrap.min.css"><link rel="stylesheet" href="${base}/assets/css/drivehub.css">
</head><body class="error-body"><main class="panel problem"><span class="icon-box icon-warn">!</span>
<h1><c:choose>
<c:when test="${code eq 403}">Thao tác không được phép</c:when>
<c:when test="${code eq 404}">Không tìm thấy trang</c:when>
<c:when test="${code eq 405}">Phương thức không được hỗ trợ</c:when>
<c:when test="${code eq 400}">Dữ liệu gửi lên không hợp lệ</c:when>
<c:otherwise>Hệ thống tạm thời gián đoạn</c:otherwise>
</c:choose></h1>
<p class="muted"><c:if test="${code eq 400}">Ảnh tải lên tối đa 8 MB. </c:if>Vui lòng mở lại trang và thử lại.</p>
<a class="btn btn-primary" href="${base}/">Về DriveHub</a></main></body></html>
