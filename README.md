# Hệ thống quản lý kho hàng (Đồ án Java – Bài 4b)

Chương trình Java console kết nối MySQL, gồm 6 tính năng: nhập hàng, AI-OCR đọc chứng từ, đưa hàng lên kệ,
theo dõi bảo quản, xuất hàng, theo dõi nhân sự tại kho.

## 1. Yêu cầu
- JDK 17 trở lên (cả nhóm dùng chung một phiên bản)
- MySQL 8
- Maven (hoặc mở bằng IntelliJ / Eclipse / NetBeans và chọn "Import Maven project")

## 2. Cấu hình (mỗi người làm trên máy mình)
1. Tạo CSDL `quanlykho` bằng script trong thư mục `sql/` (TV3 phụ trách, tên CSDL là `quanlykho`).
2. Copy `db.properties.example` thành `db.properties` (cùng thư mục gốc dự án) rồi sửa `db.user`, `db.password`.
3. **Không đưa `db.properties` lên Git** (đã có trong `.gitignore`).

## 3. Chạy chương trình
- Maven: `mvn compile exec:java`
- Hoặc chạy lớp `quanlykho.Main` trong IDE. Thư mục làm việc (working directory) phải là thư mục gốc dự án
  để đọc được `db.properties`.
- Nếu tiếng Việt bị lỗi font trên console: thêm tùy chọn JVM `-Dfile.encoding=UTF-8`
  (Windows cmd: chạy `chcp 65001` trước).

## 4. Cấu trúc thư mục
```
src/main/java/quanlykho/
  Main.java                 khởi động chương trình (chỉ TV1 sửa)
  model/                    các lớp đối tượng (Bài 2)
  dao/                      truy vấn CSDL bằng JDBC
  service/                  xử lý nghiệp vụ (các phương thức ở Bài 2c)
  ui/                       menu từng tính năng
  util/                     DBConnection, NhapLieu (dùng chung)
sql/                        script CSDL và dữ liệu mẫu
```

## 5. Ai sửa file nào
| Người | Menu (ui) | Phần phụ trách |
|---|---|---|
| TV1 | `MenuChinh`, `ChungTuOCRMenu`, `BaoQuanMenu`, `Main`, `util/*` | Khung dự án, tính năng 2, tính năng 4, tích hợp |
| TV2 | `NhapHangMenu` | Tính năng 1: NhaCungCap, SanPham, PhieuNhap, ChiTietPhieuNhap |
| TV3 | `LenKeMenu` | Script tạo bảng, Kho, ViTriKe, TonKho (+ TonKhoDAO), tính năng 3 |
| TV4 | `XuatHangMenu` | Tính năng 5: PhieuXuat, ChiTietPhieuXuat; tài liệu 4b |
| TV5 | `NhanSuMenu` | Tính năng 6: NhanVien, ThuKho, NhanVienKho, ChamCong; dữ liệu mẫu |

Các menu hiện đang là bản giữ chỗ, người phụ trách thay nội dung hàm `chay()` bằng menu thật.

## 6. Quy ước code
- Tên lớp, thuộc tính, cột, phương thức đúng Bài 2, Bài 2c và Bài 3. Muốn đổi tên phải báo cả nhóm trước.
- Các lớp tham chiếu nhau bằng mã (không lồng nguyên đối tượng).
- Truy vấn dùng `PreparedStatement`, mở kết nối bằng `DBConnection.getConnection()` trong `try-with-resources`.
- Ghi nhiều bảng một lúc phải dùng transaction (`setAutoCommit(false)`, `commit`, `rollback` khi lỗi).
- Nhập liệu từ bàn phím chỉ dùng `NhapLieu` (không tạo `Scanner` riêng). Ngày nhập `dd/MM/yyyy`, giờ nhập `HH:mm`.
- `ThuKho` và `NhanVienKho`: TV5 tạo lớp trước; TV2, TV3, TV4 chỉ thêm phương thức của mình vào cuối lớp,
  trong khối ghi chú riêng, không sửa phần của người khác.

## 7. Quy ước Git
- Nhánh chính: `main` (TV1 là người gộp vào `main`).
- Mỗi người một nhánh riêng: `tv2-nhaphang`, `tv3-csdl-lenke`, `tv4-xuathang`, `tv5-nhansu`, `tv1-ocr-baoquan`.
- Trước khi làm: `git pull origin main`. Commit nhỏ, có mô tả rõ ràng.
- Chỉ sửa file của mình; cần sửa file người khác thì nhắn người đó.
