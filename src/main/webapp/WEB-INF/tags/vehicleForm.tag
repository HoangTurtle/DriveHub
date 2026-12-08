<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ attribute name="item" type="model.Xe" required="false" %>
<div class="modal fade" id="vehicleEdit" tabindex="-1" aria-labelledby="vehicleEditTitle" ${not empty item ? 'data-open-modal' : ''}>
<div class="modal-dialog modal-dialog-centered modal-lg modal-dialog-scrollable">
<form action="${app}/vehicle-save" method="post" enctype="multipart/form-data" class="modal-content">
  <div class="modal-header"><h2 class="modal-title" id="vehicleEditTitle">${empty item ? 'Thêm phương tiện' : 'Sửa phương tiện'}</h2><button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button></div>
  <div class="modal-body form-grid">
    <ui:csrf/><input type="hidden" name="id" value="${empty item ? 0 : item.ma()}">
    <label class="field">Tên xe<input class="form-control" name="name" maxlength="100" value="<c:out value='${empty item ? "" : item.ten()}'/>" required></label>
    <label class="field">Hãng xe<input class="form-control" name="brand" maxlength="50" value="<c:out value='${empty item ? "" : item.hang()}'/>" required></label>
    <label class="field">Biển số<input class="form-control" name="plate" maxlength="20" value="<c:out value='${empty item ? "" : item.bienSo()}'/>" pattern="[A-Za-z0-9.\-]{3,20}" required></label>
    <label class="field">Loại phương tiện<select class="form-select" name="type"><c:forEach var="t" items="${types}"><option value="${t.name()}" ${not empty item and item.loai() eq t ? 'selected' : ''}><c:out value="${t}"/></option></c:forEach></select></label>
    <label class="field">Giá thuê mỗi ngày (₫)<input class="form-control" type="number" name="rate" step=".01" min=".01" max="9999999999999.99" value="${empty item ? '' : item.giaThueNgay()}" required></label>
    <label class="field">Trạng thái<select class="form-select" name="status"><c:forEach var="s" items="${statuses}">
      <c:if test="${s.name() ne 'DANG_THUE' or (not empty item and item.trangThai() eq s)}"><option value="${s.name()}" ${not empty item and item.trangThai() eq s ? 'selected' : ''}><c:out value="${s}"/></option></c:if>
    </c:forEach></select></label>
    <label class="field">Năm sản xuất<input class="form-control" type="number" name="year" min="1886" max="2100" value="${empty item ? '' : item.nam()}"></label>
    <label class="field">Số chỗ<input class="form-control" type="number" name="seats" min="1" max="65" value="${empty item ? '' : item.soCho()}"></label>
    <label class="field">Màu sắc<input class="form-control" name="color" maxlength="40" value="<c:out value='${empty item ? "" : item.mau()}'/>"></label>
    <label class="field">Ảnh (JPEG hoặc PNG, tối đa 8 MB)<input class="form-control" type="file" name="photo" accept=".jpg,.jpeg,.png,image/jpeg,image/png" data-photo></label>
    <label class="field field-wide">Ghi chú<textarea class="form-control" name="notes" maxlength="500" rows="2"><c:out value="${empty item ? '' : item.ghiChu()}"/></textarea></label>
  </div>
  <div class="modal-footer"><button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Đóng</button><button class="btn btn-primary"><i data-lucide="save"></i> Lưu phương tiện</button></div>
</form></div></div>
