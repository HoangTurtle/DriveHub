# DriveHub

Ứng dụng quản lý cho thuê ô tô và xe máy tự lái. DriveHub dùng Java 25, Servlet 4.0, JSP/JSTL, Apache Tomcat 9, SQL Server, Bootstrap 5 và Chart.js.

Hệ thống có đăng nhập và phân quyền, quản lý xe và khách hàng, đặt xe, bàn giao, trả xe, lịch thuê, hợp đồng, báo cáo doanh thu, xuất CSV và PDF.

## 1. Cài đặt và clone

Cài Git, JDK 25 x64, Eclipse IDE for Enterprise Java and Web Developers, Apache Tomcat **9.0.x**, SQL Server 2022 và SQL Server Management Studio (SSMS). Máy Windows có sẵn phông Segoe UI dùng cho PDF.

Tài khoản GitHub cần được cấp quyền đọc repository Private.

```powershell
git clone https://github.com/HoangTurtle/DriveHub.git
cd DriveHub
```

## 2. Khởi tạo SQL Server

1. Mở SSMS, kết nối đến instance SQL Server bằng tài khoản có quyền tạo database.
2. Mở [database/init_database.sql](database/init_database.sql) và chạy toàn bộ bằng **F5**. Script tạo database `QuanLyThueXe` với 6 bảng và dữ liệu minh họa, gồm xe, khách hàng, hợp đồng và thanh toán. Script bỏ qua nếu database đã tồn tại.
3. Kiểm tra cổng TCP của instance SQL Server. Dùng cổng thực tế, thường là `1433`.

## 3. Cấu hình kết nối

Sao chép [config/db.example.properties](config/db.example.properties) thành `config/db.local.properties`. Điền `db.server`, `db.port` và `db.database` theo máy. Để `db.trustServerCertificate=true` khi SQL Server cục bộ dùng chứng chỉ tự ký.

- **Windows Authentication**. Đặt `db.authentication=windows`, để trống hai trường tài khoản. Cấp quyền đọc và ghi dữ liệu cho tài khoản Windows chạy Tomcat. Tạo thư mục `native` ở gốc project và đặt DLL x64 `mssql-jdbc_auth-13.6.2.x64.dll` tải từ bản phát hành chính thức vào đó. [Microsoft JDBC 13.6.2](https://github.com/microsoft/mssql-jdbc/releases/tag/v13.6.2)
- **SQL Server Authentication**. Đặt `db.authentication=sql` và điền `db.username`, `db.password` trong file riêng. Dùng login SQL Server đã có quyền đọc và ghi trên `QuanLyThueXe`. Instance phải hỗ trợ SQL Server Authentication.

Git bỏ qua `db.local.properties`. Tài khoản SQL Server ở đây dùng để kết nối database. Tài khoản người dùng DriveHub đăng nhập qua trang Web.

## 4. Chạy trong Eclipse

1. Chọn **File → Import → General → Existing Projects into Workspace**, trỏ đến thư mục `DriveHub` vừa clone. Trong **Preferences → Java → Installed JREs**, chọn JDK 25 x64.
2. Tạo **Tomcat v9.0 Server** trong tab **Servers**, trỏ đến thư mục cài Tomcat 9 và chọn JDK 25.
3. Mở cấu hình Tomcat → **Open launch configuration → Arguments → VM arguments**. Giữ các đối số hiện có. Thêm dòng sau sau khi đổi đường dẫn theo máy.

   ```text
   -Ddrivehub.db="<thư mục clone>/config/db.local.properties"
   ```

   Với Windows Authentication, thêm thư mục `native` vào `java.library.path` đang có, cách nhau bằng dấu chấm phẩy. Nếu chưa có thuộc tính này, thêm `-Djava.library.path="<thư mục clone>/native"`. Thêm `--enable-native-access=ALL-UNNAMED` và bỏ chọn **Auto reloading enabled** cho module DriveHub. Sau khi đổi cấu hình hoặc DLL, khởi động lại Tomcat.
4. Bấm chuột phải project → **Run As → Run on Server** → chọn **Tomcat v9.0 Server**.

**Địa chỉ** [http://localhost:8080/QuanLyThueXeWeb/](http://localhost:8080/QuanLyThueXeWeb/)
**Đăng nhập mẫu** `admin` / `admin123`

Các JAR JDBC, JSTL và PDFBox đi kèm trong `WEB-INF/lib`. Giấy phép thư viện và [nguồn ảnh](src/main/webapp/assets/images/NGUON-ANH.md) nằm cùng tài nguyên. Có thể biên dịch độc lập trên Windows với `./scripts/run-local.ps1 -BuildOnly -TomcatHome <thư mục Tomcat> -JdkHome <thư mục JDK>`.
