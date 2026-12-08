<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="directives.jspf" %>
<ui:layout>
  <header class="page-heading"><div><h1>Cài đặt</h1><p>Thông tin cửa hàng, bảo mật tài khoản và giao diện.</p></div></header>
  <div class="detail-grid settings-grid">
    <section class="panel"><header class="panel-header"><div><h2>Thông tin cửa hàng</h2><p>Hiển thị trên hợp đồng và phiếu thanh toán.</p></div><i class="panel-symbol" data-lucide="store"></i></header>
      <c:choose><c:when test="${account.laAdmin()}">
        <form class="panel-content" action="${app}/store" method="post"><ui:csrf/><div class="form-grid">
          <label class="field field-wide">Tên cửa hàng<input class="form-control" name="name" maxlength="120" value="<c:out value='${store.cuaHang()}'/>" required></label>
          <label class="field field-wide">Địa chỉ<textarea class="form-control" name="address" rows="2" maxlength="250"><c:out value="${store.diaChi()}"/></textarea></label>
          <label class="field">Điện thoại<input class="form-control" name="phone" type="tel" maxlength="16" pattern="[+]?[0-9]{9,15}" value="<c:out value='${store.dienThoai()}'/>"></label>
          <label class="field">Tỷ lệ phí quá hạn (%)<input class="form-control" name="lateRate" type="number" step=".01" min="0" max="100" value="${store.tyLeQuaHan()}" required></label>
        </div><div class="form-actions"><button class="btn btn-primary"><i data-lucide="save"></i> Lưu thông tin</button></div></form>
      </c:when><c:otherwise>
        <dl class="panel-content detail-list"><div><dt>Cửa hàng</dt><dd><c:out value="${store.cuaHang()}"/></dd></div><div><dt>Điện thoại</dt><dd><c:out value="${store.dienThoai()}"/></dd></div><div><dt>Địa chỉ</dt><dd><c:out value="${store.diaChi()}"/></dd></div><div><dt>Tỷ lệ phí quá hạn</dt><dd>${store.tyLeQuaHan().stripTrailingZeros().toPlainString()}%</dd></div></dl>
      </c:otherwise></c:choose>
    </section>
    <section class="panel"><header class="panel-header"><div><h2>Đổi mật khẩu</h2><p>Mật khẩu mới cần có ít nhất 8 ký tự.</p></div><i class="panel-symbol" data-lucide="lock-keyhole"></i></header>
      <form class="panel-content" action="${app}/password" method="post" data-password-form><ui:csrf/><div class="form-grid">
        <label class="field field-wide">Mật khẩu hiện tại<input class="form-control" type="password" name="current" autocomplete="current-password" maxlength="128" required></label>
        <label class="field field-wide">Mật khẩu mới<input class="form-control" type="password" name="password" autocomplete="new-password" minlength="8" maxlength="128" required></label>
        <label class="field field-wide">Nhập lại mật khẩu mới<input class="form-control" type="password" name="confirm" autocomplete="new-password" minlength="8" maxlength="128" required></label>
      </div><div class="form-actions"><button class="btn btn-primary"><i data-lucide="key-round"></i> Đổi mật khẩu</button></div></form>
    </section>
    <section class="panel"><header class="panel-header"><div><h2>Giao diện</h2><p>Tùy chọn được lưu cho tài khoản này trên trình duyệt.</p></div><i class="panel-symbol" data-lucide="palette"></i></header>
      <div class="panel-content button-row"><button type="button" class="btn btn-outline-secondary" data-theme-select="light"><i data-lucide="sun"></i> Giao diện sáng</button><button type="button" class="btn btn-outline-secondary" data-theme-select="dark"><i data-lucide="moon"></i> Giao diện tối</button></div>
    </section>
  </div>
</ui:layout>
