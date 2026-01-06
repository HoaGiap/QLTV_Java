# Hướng Dẫn Mở Dự Án Trong Eclipse

Dự án này đã được chuyển đổi từ C# (Visual Studio solution) sang Java (Maven Project) để sử dụng trong Eclipse.

## 1. Yêu Cầu

- **Eclipse IDE** (Phiên bản 2024-09 hoặc mới hơn).
- **JDK 17** hoặc mới hơn.
- **SQL Server** đang chạy (đã có cơ sở dữ liệu `QLTV_01`).

## 2. Cách Nhập (Import) Vào Eclipse

1. Mở Eclipse.
2. Chọn **File** > **Import**.
3. Chọn **Maven** > **Existing Maven Projects** và nhấn **Next**.
4. Nhấn **Browse** và chọn thư mục `DoAn_QLTV_Java` (nơi chứa file `pom.xml`).
5. Đảm bảo dự án được chọn và nhấn **Finish**.

## 3. Cấu Hình Kết Nối Cơ Sở Dữ Liệu

Java JDBC kết nối SQL Server hơi khác so với C# `.NET` mặc định.

- Cần mở **SQL Server Configuration Manager**.
- Đi tới **SQL Server Network Configuration** > **Protocols for SQLEXPRESS**.
- Đảm bảo **TCP/IP** được **Enabled**.
- Restart lại service SQL Server.

Nếu gặp lỗi kết nối (Connection Refused hoặc SSL), hãy kiểm tra file:
`src/main/java/com/qltv/util/DatabaseConnection.java`

## 4. Chạy Ứng Dụng

1. Trong Project Explorer, tìm `src/main/java/com/qltv/main/Main.java`.
2. Chuột phải > **Run As** > **Java Application**.

## 5. Cấu Trúc Dự Án

- `com.qltv.main`: Chứa hàm `main` khởi chạy.
- `com.qltv.view`: Chứa các giao diện (JFrame) như Đăng nhập, Trang chủ.
- `com.qltv.util`: Cấu hình kết nối Database và biến dùng chung.

---

