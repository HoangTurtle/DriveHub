<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="d" uri="urn:drivehub" %>
<%@ attribute name="amounts" type="model.HopDong.ChiPhi" required="true" %>
<dl class="charge-list">
  <div><dt>Tiền thuê cơ bản · ${amounts.soNgay()} ngày</dt><dd>${d:money(amounts.tienThue())}</dd></div>
  <div><dt>Phí quá hạn · ${amounts.ngayQuaHan()} ngày (${amounts.tyLe().stripTrailingZeros().toPlainString()}%)</dt><dd>${d:money(amounts.phiQuaHan())}</dd></div>
  <div><dt>Phụ phí</dt><dd>${d:money(amounts.phuPhi())}</dd></div>
  <div class="charge-total"><dt>Tổng chi phí</dt><dd>${d:money(amounts.tongTien())}</dd></div>
  <div><dt>Tiền cọc đã nhận</dt><dd>${d:money(amounts.coc())}</dd></div>
  <div class="charge-final"><dt>${amounts.chenhLech().signum() lt 0 ? 'Hoàn lại cho khách' : 'Còn phải thu'}</dt><dd>${d:money(amounts.chenhLech().abs())}</dd></div>
</dl>
