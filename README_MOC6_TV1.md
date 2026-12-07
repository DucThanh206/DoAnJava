# Triển khai mốc 6 - TV1

## 1. Cấu hình

- JDK 17
- Maven
- MySQL 8.x
- Copy `db.properties.example` thành `db.properties` tại thư mục gốc dự án, sau đó sửa user/password MySQL.
- Không commit `db.properties` lên Git.

## 2. Tạo dữ liệu

Chạy lần lượt bằng MySQL:

1. `sql/script_kho.sql`
2. `sql/du_lieu_mau.sql`
3. `sql/du_lieu_kiem_thu_bao_quan.sql` (dữ liệu kiểm thử riêng của TV1, có thể chạy lại)

## 3. Chạy chương trình

Tại thư mục có `pom.xml`:

```bash
mvn clean compile
mvn exec:java
```

## 4. Tính năng 2 - OCR mô phỏng

Trong menu chính chọn `2. AI-OCR đọc chứng từ`.

- Chọn đọc file CSV; nhấn Enter để dùng `data/chung_tu_mau.csv`.
- Chương trình đọc dữ liệu nhà cung cấp và các dòng sản phẩm, tạo bản ghi trong `chung_tu_ocr` với trạng thái `Chờ xác nhận`.
- Xem danh sách / xem nội dung / chỉnh sửa nội dung / xác nhận.
- Chỉ chứng từ `Chờ xác nhận` mới được chỉnh sửa và xác nhận.
- Khi xác nhận thành công, trạng thái chuyển thành `Đã xác nhận`.

Đây là mô phỏng OCR bằng CSV, không gọi API AI và chưa tạo Phiếu nhập. Phần nối sang `PhieuNhap` thuộc mốc 7.

## 5. Tính năng 4 - Bảo quản

Trong menu chính chọn `4. Theo dõi và bảo quản hàng hóa`.

- Chọn kho.
- Lập báo cáo: hàng sắp hết hạn (từ hôm nay đến 30 ngày), đã hết hạn, sản phẩm dưới mức tồn tối thiểu và hàng sai điều kiện bảo quản.
- Chuyển lô hàng sai bảo quản sang kệ trống phù hợp trong cùng kho.
- Khi chuyển xong, chương trình cập nhật kệ đích thành `Có hàng`; kệ cũ thành `Trống` nếu không còn hàng.

So sánh điều kiện bảo quản được chuẩn hóa thành ba nhóm `Thường`, `Mát`, `Lạnh` để xử lý các mô tả chi tiết trong dữ liệu như `Kho mát (2-8°C)` hoặc `Khô ráo, thoáng mát`.

## 6. Kiểm thử kịch bản 6

Sau khi chạy `du_lieu_kiem_thu_bao_quan.sql`, chọn kho `KHO01` và lập báo cáo. Kết quả cần có:

- TKTEST01: sắp hết hạn trong 30 ngày.
- TKTEST02: đã hết hạn.
- SP06: tổng tồn 5, mức tối thiểu 100.
- TKTEST04: SP01 cần bảo quản mát nhưng đặt tại VT03 (kệ thường).

Có thể di chuyển TKTEST04 từ VT03 sang VTTEST01 (kệ mát trống được tạo riêng trong KHO01 bởi script kiểm thử).
