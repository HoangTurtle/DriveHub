package service;

import java.awt.Color;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import model.CauHinh;
import model.HopDong;
import util.DinhDang;

public final class InChungTu {
    private static final Color NAVY = new Color(0x101C30);
    private static final Color BLUE = new Color(0x2563EB);
    private static final Color GREY = new Color(0x52647E);
    private static final float MARGIN = 49;
    private static final float WIDTH = PDRectangle.A4.getWidth() - 2*MARGIN;

    private InChungTu() {}

    public static void xuat(OutputStream out, HopDong h, CauHinh ch, boolean phieu) throws IOException {
        try (PDDocument doc = tao(h, ch, phieu)) {
            doc.save(out);
        }
    }

    private static PDDocument tao(HopDong h,CauHinh ch,boolean phieu) throws IOException{
        if(phieu && h.thanhToan()==null)throw new IllegalArgumentException("Hợp đồng chưa thanh toán.");
        PDDocument doc=new PDDocument();
        try{
            try(But but=new But(doc)){
                doc.getDocumentInformation().setTitle((phieu?"Phiếu thanh toán ":"Hợp đồng thuê xe ")+h.maHienThi());
                but.moTrang();
                but.viet(ch.cuaHang(),16,true,BLUE);
                if(!ch.diaChi().isBlank())but.viet(ch.diaChi(),10,false,GREY);
                if(!ch.dienThoai().isBlank())but.viet("Điện thoại  "+ch.dienThoai(),10,false,GREY);
                but.cach(13);
                but.viet(phieu?"PHIẾU THANH TOÁN":"HỢP ĐỒNG THUÊ XE TỰ LÁI",23,true,NAVY);
                but.viet(h.maHienThi()+"   •   "+h.trangThai()+"   •   Lập ngày "+DinhDang.ngay(h.ngayTao().toLocalDate()),11,false,GREY);
                but.muc("Thông tin khách hàng");
                but.cot("Họ và tên",h.khach(),"CCCD",h.cccd());
                but.cot("Điện thoại",h.dienThoai(),"GPLX",h.giayPhep());
                but.viet("Địa chỉ   "+h.diaChi(),11,false,NAVY);
                but.muc("Phương tiện và thời gian");
                but.cot("Phương tiện",h.xe(),"Biển số",h.bienSo());
                but.cot("Ngày nhận theo lịch",DinhDang.ngay(h.nhan()),"Trả dự kiến",DinhDang.ngay(h.duKien()));
                but.cot("Đơn giá mỗi ngày",DinhDang.tien(h.donGia()),"Tiền cọc",DinhDang.tien(h.coc()));
                if(h.daNhan()!=null)but.viet("Bàn giao thực tế   "+DinhDang.ngay(h.daNhan()),11,false,NAVY);
                if(h.thanhToan()!=null){
                    var t=h.thanhToan();
                    var p=t.chiPhi();
                    but.muc("Quyết toán");
                    but.cot("Ngày trả thực tế",DinhDang.ngay(t.ngayTra()),"Ngày thanh toán",DinhDang.ngay(t.ngayThu().toLocalDate()));
                    but.cot("Tiền thuê · "+p.soNgay()+" ngày",DinhDang.tien(p.tienThue()),"Phụ phí",DinhDang.tien(p.phuPhi()));
                    but.cot("Quá hạn · "+p.ngayQuaHan()+" ngày",DinhDang.tien(p.phiQuaHan()),"Tổng chi phí",DinhDang.tien(p.tongTien()));
                    but.viet((p.chenhLech().signum()<0?"Hoàn lại   ":"Còn phải thu   ")+DinhDang.tien(p.chenhLech().abs()),13,true,BLUE);
                }else{
                    but.viet("Tiền thuê dự kiến   "+DinhDang.tien(h.tienDuKien()),12,true,BLUE);
                    if(h.ngayHuy()!=null)but.viet("Đã hoàn cọc   "+DinhDang.tien(h.daHoanCoc())
                            +"   •   "+DinhDang.ngay(h.ngayHuy().toLocalDate()),11,false,NAVY);
                }
                if(!phieu){
                    but.muc("Điều khoản sử dụng");
                    but.viet("1. Bên thuê và bên cho thuê xác nhận tình trạng phương tiện khi bàn giao và khi nhận lại.",10,false,NAVY);
                    but.viet("2. Bên thuê sử dụng xe đúng mục đích, giữ gìn phương tiện và liên hệ cửa hàng khi cần điều chỉnh lịch.",10,false,NAVY);
                    but.viet("3. Khi trả xe, hai bên đối chiếu thời gian thuê, phí quá hạn, phụ phí và tiền cọc để chốt thanh toán.",10,false,NAVY);
                }
                if(!h.ghiChu().isBlank()){
                    but.cach(6);
                    but.viet("Ghi chú   "+h.ghiChu(),10,false,GREY);
                }
                but.ky(phieu?"Người lập phiếu":"Đại diện bên cho thuê",phieu?"Khách hàng":"Đại diện bên thuê");
            }
            return doc;
        }catch(IOException | RuntimeException e){
            try{doc.close();}catch(IOException close){e.addSuppressed(close);}
            throw e;
        }
    }

    private static final class But implements AutoCloseable {
        private final PDDocument doc;
        private final PDType0Font normal,bold;
        private PDPageContentStream out;
        private float y;

        But(PDDocument doc) throws IOException {
            this.doc=doc;
            Path fonts=Path.of(System.getenv().getOrDefault("WINDIR","C:/Windows"),"Fonts");
            normal=PDType0Font.load(doc,fonts.resolve("segoeui.ttf").toFile());
            bold=PDType0Font.load(doc,fonts.resolve("segoeuib.ttf").toFile());
        }
        void moTrang() throws IOException{
            if(out!=null)out.close();
            PDPage page=new PDPage(PDRectangle.A4);doc.addPage(page);
            out=new PDPageContentStream(doc,page);
            y=PDRectangle.A4.getHeight()-50;
            out.setNonStrokingColor(BLUE);out.addRect(MARGIN,y+14,36,3);out.fill();
        }
        void cach(int khoang){y-=khoang;}
        void duCho(float space) throws IOException{if(y-space<46)moTrang();}

        void viet(String text,int c,boolean dam,Color color) throws IOException{
            PDType0Font font=dam?bold:normal;
            for(String dong:ngat(text,font,c,WIDTH)){
                duCho(c+4);
                ve(dong,font,c,color,MARGIN,y);y-=c+5;
            }
        }
        void muc(String ten) throws IOException{
            duCho(67);cach(9);
            out.setStrokingColor(new Color(0xE2E8F0));out.moveTo(MARGIN,y+4);out.lineTo(MARGIN+WIDTH,y+4);out.stroke();
            cach(9);viet(ten,13,true,NAVY);
        }
        void cot(String tenTrai,String trai,String tenPhai,String phai)throws IOException{
            var a=ngat(trai,normal,11,WIDTH/2-13);
            var b=ngat(phai,normal,11,WIDTH/2-13);
            int soDong=Math.max(a.size(),b.size());
            duCho(17+soDong*15);
            ve(tenTrai,bold,9,GREY,MARGIN,y);ve(tenPhai,bold,9,GREY,MARGIN+WIDTH/2,y);
            y-=16;
            for(int i=0;i<soDong;i++){
                if(i<a.size())ve(a.get(i),normal,11,NAVY,MARGIN,y);
                if(i<b.size())ve(b.get(i),normal,11,NAVY,MARGIN+WIDTH/2,y);
                y-=15;
            }
            y-=4;
        }
        void ky(String trai,String phai)throws IOException{
            duCho(63);cach(12);
            ve(trai,bold,11,NAVY,MARGIN,y);ve(phai,bold,11,NAVY,MARGIN+WIDTH/2,y);
            y-=16;
            ve("Ký và ghi rõ họ tên",normal,10,GREY,MARGIN,y);
            ve("Ký và ghi rõ họ tên",normal,10,GREY,MARGIN+WIDTH/2,y);
        }
        void ve(String text,PDType0Font font,int c,Color color,float x,float y)throws IOException{
            out.beginText();out.setFont(font,c);out.setNonStrokingColor(color);
            out.newLineAtOffset(x,y);out.showText(tuongThich(text,font));out.endText();
        }
        static List<String> ngat(String text,PDType0Font font,int c,float width)throws IOException{
            List<String> rows=new ArrayList<>();
            StringBuilder line=new StringBuilder();
            for(String word:tuongThich(text,font).split("\\s+")){
                String candidate=line.isEmpty()?word:line+" "+word;
                if(!line.isEmpty() && font.getStringWidth(candidate)*c/1000>width){
                    rows.add(line.toString());line.setLength(0);
                }else if(!line.isEmpty())line.append(' ');
                for(int i=0;i<word.length();){
                    int code=word.codePointAt(i);i+=Character.charCount(code);
                    String kyTu=new String(Character.toChars(code));
                    if(!line.isEmpty() && font.getStringWidth(line.toString()+kyTu)*c/1000>width){
                        rows.add(line.toString());line.setLength(0);
                    }
                    line.append(kyTu);
                }
            }
            if(!line.isEmpty())rows.add(line.toString());
            return rows;
        }
        static String tuongThich(String text,PDType0Font font)throws IOException{
            StringBuilder s=new StringBuilder();
            for(int i=0;i<text.length();){
                int cp=text.codePointAt(i);i+=Character.charCount(cp);
                if(Character.isISOControl(cp)){s.append(' ');continue;}
                String c=new String(Character.toChars(cp));
                try{font.encode(c);s.append(c);}catch(IllegalArgumentException e){s.append('?');}
            }
            return s.toString();
        }
        @Override public void close()throws IOException{if(out!=null)out.close();}
    }
}
