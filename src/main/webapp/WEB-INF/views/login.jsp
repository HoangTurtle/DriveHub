<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<!doctype html>
<html lang="vi" data-theme="light">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="color-scheme" content="light dark">
  <title>Đăng nhập | DriveHub</title>
  <script src="${root}/assets/js/theme.js"></script>
  <link rel="icon" href="${root}/assets/images/drivehub-icon.png" type="image/png">
  <link rel="stylesheet" href="${root}/assets/vendor/bootstrap.min.css">
  <link rel="stylesheet" href="${root}/assets/css/drivehub.css">
  <script src="${root}/assets/vendor/lucide.min.js" defer></script>
  <script src="${root}/assets/js/drivehub.js" defer></script>
</head>
<body class="login-body">
  <div class="login-split">
    <section class="login-visual" aria-label="DriveHub, hệ thống quản lý thuê xe tự lái">
      <div class="brand"><span class="brand-mark"><i data-lucide="circle-gauge"></i></span><span class="brand-name">Drive<span>Hub</span></span></div>
      <div class="login-copy">
        <h1>Quản lý thuê xe<br>tự lái</h1>
        <p>Theo dõi phương tiện, lịch thuê và thanh toán trong một hệ thống.</p>
      </div>
      <div class="login-capabilities"><span><i data-lucide="car-front"></i> Phương tiện</span><span><i data-lucide="calendar-days"></i> Lịch thuê</span><span><i data-lucide="receipt-text"></i> Thanh toán</span></div>
    </section>
    <main class="login-panel">
      <button class="icon-btn theme-button login-theme" type="button" data-theme-toggle title="Đổi giao diện" aria-label="Đổi giao diện sáng hoặc tối"><i data-lucide="moon"></i><i data-lucide="sun"></i></button>
      <div class="login-form-wrap">
        <div class="brand mobile-brand"><span class="brand-mark"><i data-lucide="circle-gauge"></i></span><span class="brand-name">Drive<span>Hub</span></span></div>
        <span class="icon-box login-icon"><i data-lucide="key-round"></i></span>
        <h2>Đăng nhập DriveHub</h2>
        <p class="muted">Nhập tài khoản được cấp để truy cập hệ thống.</p>
        <c:if test="${not empty loginError}"><div role="alert" class="alert alert-danger"><i data-lucide="circle-alert"></i><c:out value="${loginError}"/></div></c:if>
        <form action="${root}/login" method="post" class="login-form">
          <ui:csrf/>
          <label class="form-label" for="username">Tên đăng nhập</label>
          <div class="field-icon"><i data-lucide="user-round"></i><input class="form-control" id="username" name="username" maxlength="50" autocomplete="username" placeholder="Nhập tên đăng nhập" value="<c:out value='${param.username}'/>" required></div>
          <label class="form-label" for="password">Mật khẩu</label>
          <div class="field-icon password-field"><i data-lucide="lock-keyhole"></i><input class="form-control" id="password" type="password" name="password" maxlength="128" autocomplete="current-password" placeholder="Nhập mật khẩu" required>
            <button type="button" data-password="password" class="icon-btn" title="Hiện mật khẩu" aria-label="Hiện mật khẩu" aria-pressed="false"><i data-lucide="eye"></i><i data-lucide="eye-off"></i></button>
          </div>
          <button type="submit" class="btn btn-primary">Đăng nhập <i data-lucide="arrow-right"></i></button>
        </form>
      </div>
    </main>
  </div>
</body>
</html>
