<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <section class="panel problem"><span class="icon-box icon-warn"><i data-lucide="circle-alert"></i></span><h1>Không thể tải trang</h1>
    <p class="muted"><c:out value="${message}"/></p>
    <a class="btn btn-primary" href="${app}/dashboard"><i data-lucide="arrow-left"></i> Về tổng quan</a>
  </section>
</ui:layout>
