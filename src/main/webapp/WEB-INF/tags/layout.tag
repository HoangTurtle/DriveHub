<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="d" uri="urn:drivehub" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="vi" data-theme="light" data-account="${account.ma()}">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="color-scheme" content="light dark">
  <title><c:out value="${title}"/> | DriveHub</title>
  <script src="${root}/assets/js/theme.js"></script>
  <link rel="icon" href="${root}/assets/images/drivehub-icon.png" type="image/png">
  <link rel="stylesheet" href="${root}/assets/vendor/bootstrap.min.css">
  <link rel="stylesheet" href="${root}/assets/css/drivehub.css">
  <script src="${root}/assets/vendor/bootstrap.bundle.min.js" defer></script>
  <script src="${root}/assets/vendor/lucide.min.js" defer></script>
  <script src="${root}/assets/vendor/chart.umd.js" defer></script>
  <script src="${root}/assets/js/drivehub.js" defer></script>
</head>
<body>
<a class="skip-link" href="#main">Chuyển đến nội dung</a>
<div class="app-shell">
  <aside class="sidebar" id="sidebar" aria-label="Thanh điều hướng">
    <a class="brand" href="${app}/dashboard" aria-label="DriveHub, tổng quan">
      <span class="brand-mark"><i data-lucide="circle-gauge"></i></span>
      <span class="brand-name">Drive<span>Hub</span><small>Quản lý cho thuê xe</small></span>
    </a>
    <nav class="sidebar-nav">
      <div class="nav-caption">VẬN HÀNH</div>
      <ui:nav route="dashboard" icon="layout-dashboard" label="Tổng quan"/>
      <ui:nav route="vehicles" icon="car-front" label="Phương tiện"/>
      <ui:nav route="customers" icon="contact-round" label="Khách hàng"/>
      <ui:nav route="rent" icon="calendar-plus" label="Thuê xe"/>
      <ui:nav route="returns" icon="corner-down-left" label="Trả xe"/>
      <ui:nav route="contracts" icon="files" label="Hợp đồng"/>
      <div class="nav-caption nav-caption-secondary">QUẢN TRỊ</div>
      <c:if test="${account.laAdmin()}">
        <ui:nav route="revenue" icon="chart-no-axes-combined" label="Thống kê doanh thu"/>
        <ui:nav route="accounts" icon="shield-check" label="Quản lý tài khoản"/>
      </c:if>
      <ui:nav route="settings" icon="settings-2" label="Cài đặt"/>
    </nav>
    <div class="sidebar-footer">
      <form action="${app}/logout" method="post">
        <ui:csrf/>
        <button type="submit" class="nav-item sign-out" aria-label="Đăng xuất" title="Đăng xuất"><i data-lucide="log-out"></i><span>Đăng xuất</span></button>
      </form>
    </div>
  </aside>
  <button class="sidebar-scrim" type="button" tabindex="-1" aria-hidden="true" data-sidebar-toggle></button>
  <div class="workspace">
    <header class="topbar">
      <div class="topbar-start">
        <button class="icon-btn" type="button" title="Thu gọn hoặc mở menu" aria-label="Thu gọn hoặc mở menu" aria-controls="sidebar" data-sidebar-toggle><i data-lucide="panel-left"></i></button>
        <span class="topbar-divider"></span>
        <nav aria-label="Vị trí trang" class="breadcrumb-line"><span class="crumb-brand">DriveHub</span><i class="crumb-brand" data-lucide="chevron-right"></i><strong><c:out value="${title}"/></strong></nav>
      </div>
      <div class="topbar-end">
        <span class="topbar-date"><i data-lucide="calendar-days"></i> ${d:date(today)}</span>
        <button class="icon-btn theme-button" type="button" data-theme-toggle title="Đổi giao diện sáng hoặc tối" aria-label="Đổi giao diện sáng hoặc tối"><i data-lucide="moon"></i><i data-lucide="sun"></i></button>
        <span class="topbar-divider profile-divider"></span>
        <div class="dropdown">
          <button type="button" class="profile-button" data-bs-toggle="dropdown" aria-expanded="false" aria-label="Menu tài khoản">
            <span class="avatar"><c:out value="${fn:toUpperCase(fn:substring(account.hoTen(),0,1))}"/></span>
            <span class="profile-text"><strong><c:out value="${account.hoTen()}"/></strong><small><c:out value="${account.vaiTro()}"/></small></span>
            <i data-lucide="chevron-down"></i>
          </button>
          <ul class="dropdown-menu dropdown-menu-end">
            <li><a class="dropdown-item" href="${app}/settings"><i data-lucide="settings"></i> Cài đặt tài khoản</a></li>
            <li><form method="post" action="${app}/logout"><ui:csrf/><button class="dropdown-item"><i data-lucide="log-out"></i> Đăng xuất</button></form></li>
          </ul>
        </div>
      </div>
    </header>
    <main class="content" id="main">
      <jsp:doBody/>
    </main>
  </div>
</div>
<c:if test="${not empty notice}">
  <div class="toast-container position-fixed top-0 end-0 p-3">
    <div class="toast drive-toast ${notice.loi() ? 'toast-error' : 'toast-success'}" role="${notice.loi() ? 'alert' : 'status'}" data-flash>
      <i data-lucide="${notice.loi() ? 'circle-alert' : 'circle-check'}"></i>
      <div class="toast-body"><c:out value="${notice.text()}"/></div>
      <button class="btn-close" type="button" data-bs-dismiss="toast" aria-label="Đóng thông báo"></button>
    </div>
  </div>
</c:if>
</body>
</html>
