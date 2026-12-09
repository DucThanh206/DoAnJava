# Hệ thống quản lý kho hàng (Đồ án Java – Bài 4b)

Chương trình Java console kết nối MySQL để quản lý kho hàng. Thiết kế bám theo tài liệu Word của đồ án
(Bài 2: đối tượng – thuộc tính – kế thừa – phương thức; Bài 3: cơ sở dữ liệu; Bài 4a: mô tả tính năng).

Gồm 6 tính năng:

| # | Tính năng | Menu (`ui`) |
|---|---|---|
| 1 | Nhập hàng từ nhà cung cấp | `NhapHangMenu` |
| 2 | AI-OCR đọc chứng từ (mô phỏng bằng CSV) | `ChungTuOCRMenu` |
| 3 | Đưa hàng lên kệ, quản lý vị trí | `LenKeMenu` |
| 4 | Theo dõi và bảo quản hàng hóa | `BaoQuanMenu` |
| 5 | Xuất hàng, cập nhật tồn kho | `XuatHangMenu` |
| 6 | Theo dõi nhân sự tại kho (phân công, chấm công) | `NhanSuMenu` |

---

## 1. Yêu cầu môi trường

- JDK 17 trở lên (cả nhóm dùng chung một phiên bản)
- MySQL 8.x
- Maven (hoặc mở bằng IntelliJ / Eclipse / NetBeans và chọn "Import Maven project")
- Thư viện: `mysql-connector-j 8.4.0` (Maven tự tải theo `pom.xml`)

## 2. Cài đặt cơ sở dữ liệu

Tên CSDL: **`quan_ly_kho`** (bộ ký tự `utf8mb4`).

Chạy lần lượt các script trong thư mục `sql/` bằng MySQL Workbench hoặc dòng lệnh:

1. `sql/script_kho.sql` – tạo CSDL và 14 bảng (theo Bài 3).
2. `sql/du_lieu_mau.sql` – dữ liệu mẫu cho cả 6 tính năng.
3. `sql/du_lieu_kiem_thu_bao_quan.sql` – dữ liệu kiểm thử riêng cho tính năng 4 (có thể chạy lại nhiều lần).

Ví dụ dòng lệnh:

```bash
mysql -u root -p < sql/script_kho.sql
mysql -u root -p < sql/du_lieu_mau.sql
mysql -u root -p < sql/du_lieu_kiem_thu_bao_quan.sql
```

> Script tạo bảng chỉ chạy được một lần trên CSDL trống. Muốn tạo lại từ đầu, hãy `DROP DATABASE quan_ly_kho;` rồi chạy lại từ bước 1.

## 3. Cấu hình kết nối (mỗi người làm trên máy mình)

1. Copy `db.properties.example` thành `db.properties` (cùng thư mục gốc dự án, nơi có `pom.xml`).
2. Sửa `db.user` và `db.password` cho đúng tài khoản MySQL của bạn. Giữ nguyên `db.url` nếu MySQL chạy ở `localhost:3306`.
3. **Không đưa `db.properties` lên Git** (đã có trong `.gitignore`).

## 4. Chạy chương trình

Tại thư mục có `pom.xml`:

```bash
mvn clean compile
mvn exec:java
```

Hoặc chạy lớp `quanlykho.Main` trong IDE. Thư mục làm việc (working directory) phải là thư mục gốc dự án
để đọc được `db.properties` và `data/chung_tu_mau.csv`.

Nếu tiếng Việt bị lỗi font trên console: thêm tùy chọn JVM `-Dfile.encoding=UTF-8`
(Windows cmd: chạy `chcp 65001` trước).

## 5. Cấu trúc thư mục

```
data/
  chung_tu_mau.csv          file mẫu cho tính năng AI-OCR (mô phỏng)
sql/
  script_kho.sql            tạo CSDL và 14 bảng
  du_lieu_mau.sql           dữ liệu mẫu
  du_lieu_kiem_thu_bao_quan.sql   dữ liệu kiểm thử tính năng 4
src/main/java/quanlykho/
  Main.java                 điểm khởi động, kiểm tra kết nối CSDL
  model/                    các lớp đối tượng (Bài 2a, 2b)
  dao/                      truy vấn CSDL bằng JDBC (PreparedStatement)
  service/                  xử lý nghiệp vụ (các phương thức Bài 2c)
  ui/                       menu console của từng tính năng
  util/                     DBConnection, NhapLieu (dùng chung)
db.properties.example       mẫu cấu hình kết nối
pom.xml                     cấu hình Maven
```

## 6. Mô hình dữ liệu (đối chiếu với Word)

14 đối tượng ↔ 14 bảng:

| Lớp (`model`) | Bảng | Ghi chú |
|---|---|---|
| `NhaCungCap` | `nha_cung_cap` | |
| `SanPham` | `san_pham` | `yeu_cau_bao_quan`: Thường / Mát / Lạnh |
| `Kho` | `kho` | |
| `ViTriKe` | `vi_tri_ke` | `loai_bao_quan`: Thường / Mát / Lạnh; `trang_thai`: Trống / Có hàng |
| `TonKho` | `ton_kho` | `ma_vi_tri` cho phép NULL (hàng đã nhập nhưng chưa lên kệ) |
| `NhanVien` | `nhan_vien` | Lớp cha; `trang_thai`: Đang làm / Đã nghỉ |
| `ThuKho` | `thu_kho` | Lớp con của `NhanVien` (khóa chính cũng là khóa ngoại) |
| `NhanVienKho` | `nhan_vien_kho` | Lớp con của `NhanVien`; `cong_viec_chinh`: Nhập hàng / Xuất hàng / Sắp xếp kệ |
| `ChamCong` | `cham_cong` | `trang_thai`: Đúng giờ / Đi trễ / Vắng |
| `ChungTuOCR` | `chung_tu_ocr` | `trang_thai`: Chờ xác nhận / Đã xác nhận |
| `PhieuNhap` | `phieu_nhap` | `ma_chung_tu` cho phép NULL (nhập tay); `trang_thai`: Chờ duyệt / Đã duyệt / Đã hoàn tất |
| `ChiTietPhieuNhap` | `chi_tiet_phieu_nhap` | |
| `PhieuXuat` | `phieu_xuat` | `trang_thai`: Chờ duyệt / Đã duyệt / Đã hoàn tất |
| `ChiTietPhieuXuat` | `chi_tiet_phieu_xuat` | Tham chiếu `ton_kho` |

## 7. Mô tả 6 tính năng

### Tính năng 1 – Nhập hàng
Menu chính → `1. Nhập hàng từ nhà cung cấp`.
1. Lập phiếu nhập: chọn nhà cung cấp, nhập các dòng (sản phẩm, số lượng, đơn giá, hạn sử dụng). Phiếu ở trạng thái **Chờ duyệt**.
2. **Thủ kho** duyệt phiếu → **Đã duyệt**.
3. **Nhân viên kho** tiếp nhận hàng → hệ thống ghi nhận nhập kho, phiếu thành **Đã hoàn tất**.
4. Tồn kho: nếu đã có lô cùng sản phẩm và cùng hạn sử dụng thì cộng thêm số lượng, nếu chưa có thì tạo lô mới
   (chưa gán vị trí kệ). Toàn bộ bước này chạy trong một transaction.
5. Có thêm chức năng quản lý nhà cung cấp, sản phẩm và kiểm tra sản phẩm dưới mức tồn tối thiểu.

### Tính năng 2 – AI-OCR đọc chứng từ (mô phỏng)
Menu chính → `2. AI-OCR đọc chứng từ`.

Theo yêu cầu của giáo viên, phần này **chỉ mô phỏng**, không gọi dịch vụ AI-OCR thật: chương trình đọc file CSV
(Enter để dùng `data/chung_tu_mau.csv`) và coi đó là "kết quả nhận dạng".
- Tạo bản ghi `chung_tu_ocr` với trạng thái **Chờ xác nhận**, lưu tên file và nội dung nhận dạng.
- Xem danh sách, xem nội dung, chỉnh sửa nội dung (chỉ khi còn **Chờ xác nhận**).
- Xác nhận → trạng thái **Đã xác nhận**.
- Chứng từ đã xác nhận có thể gắn vào phiếu nhập qua mã chứng từ để hỗ trợ lập phiếu; nhân viên kiểm tra lại trước khi lưu.

Định dạng CSV (dòng đầu là tiêu đề, một file chỉ chứa một nhà cung cấp, hạn sử dụng theo `yyyy-MM-dd`):

```
ma_nha_cung_cap,ten_nha_cung_cap,ma_san_pham,ten_san_pham,so_luong,don_gia,han_su_dung
```

### Tính năng 3 – Đưa hàng lên kệ
Menu chính → `3. Đưa hàng lên kệ, quản lý vị trí`.
1. Chọn lô tồn kho chưa có vị trí kệ.
2. Chọn kho; hệ thống liệt kê các vị trí kệ **phù hợp loại bảo quản** của sản phẩm (`Trống` hoặc `Có hàng` cùng loại bảo quản).
3. Chọn vị trí → cập nhật `ma_vi_tri` của lô hàng và đặt trạng thái kệ thành **Có hàng** (trong một transaction).

### Tính năng 4 – Theo dõi và bảo quản hàng hóa
Menu chính → `4. Theo dõi và bảo quản hàng hóa`. Chọn kho, lập báo cáo gồm 4 cảnh báo:
- Hàng **sắp hết hạn** (từ hôm nay đến 30 ngày tới);
- Hàng **đã hết hạn**;
- Sản phẩm có tổng tồn **dưới mức tồn tối thiểu**;
- Hàng đặt ở kệ **sai điều kiện bảo quản**.

Có thể chuyển lô hàng sai bảo quản sang kệ phù hợp (`Trống` hoặc `Có hàng` cùng loại bảo quản) trong cùng kho; hệ thống cập nhật kệ mới thành **Có hàng** và kệ cũ thành **Trống** nếu không còn hàng.

### Tính năng 5 – Xuất hàng và cập nhật tồn kho
Menu chính → `5. Xuất hàng, cập nhật tồn kho`.
1. Lập phiếu xuất (ngày xuất, người nhận, nhân viên lập) và chọn các lô tồn kho cần xuất. Hệ thống cộng gộp số lượng
   các dòng cùng một mã tồn kho rồi so với tồn thực tế; không đủ thì báo lỗi.
2. **Thủ kho** duyệt phiếu → **Đã duyệt**.
3. **Nhân viên kho** thực hiện xuất hàng; hệ thống kiểm tra lại tồn, trừ số lượng trong một transaction, phiếu thành **Đã hoàn tất**.
4. Kệ chỉ chuyển về **Trống** khi không còn bất kỳ hàng nào (số lượng > 0) tại vị trí đó.

### Tính năng 6 – Theo dõi nhân sự tại kho
Menu chính → `6. Theo dõi nhân sự tại kho`.
- Xem, tìm kiếm, thêm, cập nhật thủ kho và nhân viên kho; đổi trạng thái **Đang làm / Đã nghỉ**.
- **Thủ kho** phân công công việc chính (Nhập hàng / Xuất hàng / Sắp xếp kệ) cho nhân viên kho thuộc kho mình phụ trách.
- Chấm công vào/ra; hệ thống tự xác định trạng thái **Đúng giờ / Đi trễ / Vắng** theo giờ quy định (vào lúc 08:00).
- Xem bảng chấm công theo nhân viên, theo ngày, theo tháng và thống kê chuyên cần.

## 8. Dữ liệu mẫu và kịch bản kiểm thử

`du_lieu_mau.sql` có sẵn: 3 nhà cung cấp, 5 sản phẩm (đủ Thường / Mát / Lạnh), 2 kho, 5 vị trí kệ, 5 lô tồn kho,
2 thủ kho (TK01, TK02), 4 nhân viên kho (NV01–NV04), chấm công, 2 chứng từ OCR, phiếu nhập và phiếu xuất.

Kiểm thử tính năng 4 (sau khi chạy `du_lieu_kiem_thu_bao_quan.sql`, chọn kho `KHO01` và lập báo cáo):

| Mã | Kết quả cần thấy |
|---|---|
| `TKTEST01` | Sắp hết hạn trong 30 ngày |
| `TKTEST02` | Đã hết hạn |
| `SP06` | Tổng tồn 5, mức tối thiểu 100 → dưới mức tối thiểu |
| `TKTEST04` | SP01 cần bảo quản Mát nhưng đặt ở VT02 (kệ Thường) → sai bảo quản |

Có thể di chuyển `TKTEST04` sang `VTTEST01` (kệ Mát trống do script kiểm thử tạo trong `KHO01`).

Gợi ý thử các tính năng khác:
- Tính năng 3: nhập hàng ở tính năng 1 để có lô chưa lên kệ, rồi đưa lên kệ phù hợp (trống hoặc đã có hàng cùng loại bảo quản).
- Tính năng 5: `TKHO03` và `TKHO05` cùng nằm ở `VT01`; xuất hết một lô thì `VT01` vẫn là **Có hàng**, xuất hết cả hai thì chuyển **Trống**.

## 9. Quy ước code

- Tên lớp, thuộc tính, cột, phương thức đúng Bài 2, Bài 2c và Bài 3. Muốn đổi tên phải báo cả nhóm trước.
- Các lớp tham chiếu nhau bằng mã (không lồng nguyên đối tượng).
- Truy vấn dùng `PreparedStatement`; mở kết nối bằng `DBConnection.getConnection()` trong `try-with-resources`.
- Ghi nhiều bảng một lúc phải dùng transaction (`setAutoCommit(false)`, `commit`, `rollback` khi lỗi).
- Nhập liệu từ bàn phím chỉ dùng `NhapLieu` (không tạo `Scanner` riêng). Ngày nhập `dd/MM/yyyy`, giờ nhập `HH:mm`.
- Giá trị trạng thái và loại bảo quản dùng đúng danh sách trong Word (xem mục 6).
- `ThuKho` và `NhanVienKho`: TV5 tạo lớp trước; TV2, TV3, TV4 chỉ thêm phương thức của mình vào cuối lớp,
  trong khối ghi chú riêng, không sửa phần của người khác.

## 10. Phân công

| Người | Menu (`ui`) | Phần phụ trách |
|---|---|---|
| TV1 | `MenuChinh`, `ChungTuOCRMenu`, `BaoQuanMenu`, `Main`, `util/*` | Khung dự án, tính năng 2, tính năng 4, tích hợp |
| TV2 | `NhapHangMenu` | Tính năng 1: NhaCungCap, SanPham, PhieuNhap, ChiTietPhieuNhap |
| TV3 | `LenKeMenu` | Script tạo bảng, Kho, ViTriKe, TonKho, tính năng 3 |
| TV4 | `XuatHangMenu` | Tính năng 5: PhieuXuat, ChiTietPhieuXuat; tài liệu 4b |
| TV5 | `NhanSuMenu` | Tính năng 6: NhanVien, ThuKho, NhanVienKho, ChamCong; dữ liệu mẫu |

## 11. Quy ước Git

- Nhánh chính: `main` (TV1 là người gộp vào `main`).
- Mỗi người một nhánh riêng: `tv2-nhaphang`, `tv3-len-ke`, `tv4-xuathang`, `tv5-nhansu`, `tv1-ocr-baoquan`.
- Trước khi làm: `git pull origin main`. Commit nhỏ, có mô tả rõ ràng.
- Chỉ sửa file của mình; cần sửa file người khác thì nhắn người đó.
- Khi gộp nhánh gặp xung đột: mở file, giữ nội dung đúng, xóa hết các dòng `<<<<<<<`, `=======`, `>>>>>>>` rồi mới commit.

## 12. Xử lý sự cố thường gặp

| Triệu chứng | Cách xử lý |
|---|---|
| "Không đọc được file db.properties" | Chưa copy `db.properties.example` hoặc chạy sai thư mục làm việc. |
| "Unknown database 'quan_ly_kho'" | Chưa chạy `sql/script_kho.sql`. |
| "Access denied for user" | Sai `db.user` / `db.password` trong `db.properties`. |
| Tiếng Việt hiển thị lỗi | Thêm `-Dfile.encoding=UTF-8`; trên Windows chạy `chcp 65001`. |
| Không tìm thấy `data/chung_tu_mau.csv` | Chạy từ thư mục gốc dự án hoặc nhập đường dẫn đầy đủ. |