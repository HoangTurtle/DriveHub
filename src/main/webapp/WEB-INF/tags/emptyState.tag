<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="label" required="true" %>
<div class="empty-state"><span class="icon-box"><i data-lucide="inbox"></i></span><strong><c:out value="${label}"/></strong></div>
