package service;

import java.io.IOException;
import java.math.BigDecimal;
import java.io.Writer;
import model.BaoCao;
import util.DinhDang;

public final class XuatCSV {
    private XuatCSV() {}

    public static void doanhThu(Writer out,BaoCao data)throws IOException{
            out.write("\uFEFFMã hợp đồng;Ngày thanh toán;Khách hàng;Xe;Biển số;Loại xe;Tiền thuê;Phí quá hạn;Phụ phí;Tổng doanh thu\r\n");
            for(BaoCao.Dong d:data.chiTiet()){
                out.write(String.join(";",o(d.maHienThi()),o(DinhDang.ngay(d.ngay())),o(d.khach()),o(d.xe()),o(d.bienSo()),
                        o(d.loai().toString()),tien(d.tienThue()),tien(d.phiQuaHan()),tien(d.phuPhi()),tien(d.tong())));
                out.write("\r\n");
            }
    }

    private static String tien(BigDecimal n){return n.toPlainString().replace('.',',');}
    private static String o(String value){
        String text=value.stripLeading();
        if(!text.isEmpty() && "=+-@".indexOf(text.charAt(0))>=0)value="'"+value;
        return "\"" + value.replace("\"","\"\"") + "\"";
    }
}
