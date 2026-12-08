<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ attribute name="item" type="model.KhachHang" required="false" %>
<%@ attribute name="rent" type="java.lang.Boolean" required="false" %>
<div class="modal fade" id="customerEdit" tabindex="-1" aria-labelledby="customerEditTitle" ${not empty item ? 'data-open-modal' : ''}>
<div class="modal-dialog modal-dialog-centered modal-dialog-scrollable">
<form action="${app}/customer-save" method="post" class="modal-content">
  <div class="modal-header"><h2 class="modal-title" id="customerEditTitle">${empty item ? 'Thêm khách hàng' : 'Sửa khách hàng'}</h2><button class="btn-close" type="button" data-bs-dismiss="modal" aria-label="Đóng"></button></div>
  <div class="modal-body form-grid">
    <ui:csrf/><input type="hidden" name="id" value="${empty item ? 0 : item.ma()}">
    <c:if test="${rent}"><input type="hidden" name="rent" value="1"></c:if>
    <label class="field field-wide">Họ và tên<input class="form-control" name="name" maxlength="100" value="<c:out value='${empty item ? "" : item.hoTen()}'/>" required></label>
    <label class="field">CCCD<input class="form-control" name="cccd" maxlength="12" inputmode="numeric" pattern="[0-9]{12}" value="<c:out value='${empty item ? "" : item.cccd()}'/>" required></label>
    <label class="field">Số điện thoại<input class="form-control" name="phone" type="tel" maxlength="16" pattern="[+]?[0-9]{9,15}" value="<c:out value='${empty item ? "" : item.soDienThoai()}'/>" required></label>
    <label class="field field-wide">Số giấy phép lái xe<input class="form-control" name="license" maxlength="25" value="<c:out value='${empty item ? "" : item.soGiayPhepLaiXe()}'/>" required></label>
    <label class="field field-wide">Địa chỉ<textarea class="form-control" name="address" rows="2" maxlength="250" required><c:out value="${empty item ? '' : item.diaChi()}"/></textarea></label>
  </div>
  <div class="modal-footer"><button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Đóng</button><button class="btn btn-primary"><i data-lucide="save"></i> Lưu khách hàng</button></div>
</form></div></div>
