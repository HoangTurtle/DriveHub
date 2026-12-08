<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="state" type="java.lang.Enum" required="true" %>
<span class="status status-${state.name()}"><span class="status-dot"></span><c:out value="${state}"/></span>
