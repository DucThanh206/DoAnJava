-- Dữ liệu mẫu cho hệ thống quản lý kho hàng (Đồ án Java - Bài 4b)
-- Người phụ trách: TV5
-- Chạy file này sau khi đã chạy script tạo bảng của TV3 (quan_ly_kho).

USE quan_ly_kho;

-- 1. Nhà cung cấp
INSERT INTO nha_cung_cap (ma_nha_cung_cap, ten_nha_cung_cap, so_dien_thoai, email, dia_chi) VALUES
('NCC01', 'Công ty TNHH Thực phẩm Xanh', '0901234567', 'lienhe@thucphamxanh.vn', '123 Lê Lợi, Quận 1, TP.HCM'),
('NCC02', 'Công ty CP Điện máy Miền Nam', '0912345678', 'sales@dienmaymn.vn', '45 Nguyễn Huệ, Quận 1, TP.HCM'),
('NCC03', 'Nhà phân phối Dược phẩm An Khang', '0923456789', 'info@ankhangpharma.vn', '89 Cách Mạng Tháng 8, Quận 3, TP.HCM');

-- 2. Sản phẩm
INSERT INTO san_pham (ma_san_pham, ten_san_pham, don_vi_tinh, muc_ton_toi_thieu, yeu_cau_bao_quan) VALUES
('SP01', 'Sữa tươi tiệt trùng 1L', 'Hộp', 50, 'Kho mát (2-8°C)'),
('SP02', 'Gạo ST25 túi 5kg', 'Túi', 30, 'Khô ráo, thoáng mát'),
('SP03', 'Nước khoáng đóng chai 500ml', 'Thùng', 40, 'Nhiệt độ thường'),
('SP04', 'Vitamin C 500mg hộp 100 viên', 'Hộp', 20, 'Khô ráo, tránh ánh sáng'),
('SP05', 'Dầu ăn thực vật 1L', 'Chai', 25, 'Nhiệt độ thường');

-- 3. Kho
INSERT INTO kho (ma_kho, ten_kho, dia_chi) VALUES
('KHO01', 'Kho Trung Tâm Bình Tân', 'KCN Tân Tạo, Bình Tân, TP.HCM'),
('KHO02', 'Kho Lạnh Thủ Đức', 'Khu Công Nghệ Cao, TP. Thủ Đức, TP.HCM');

-- 4. Vị trí kệ
INSERT INTO vi_tri_ke (ma_vi_tri, ma_kho, day_ke, tang, loai_bao_quan, trang_thai) VALUES
('VT01', 'KHO01', 'Dãy A', 1, 'Nhiệt độ thường', 'Đang sử dụng'),
('VT02', 'KHO01', 'Dãy A', 2, 'Khô ráo, thoáng mát', 'Đang sử dụng'),
('VT03', 'KHO01', 'Dãy B', 1, 'Khô ráo, tránh ánh sáng', 'Trống'),
('VT04', 'KHO02', 'Dãy L1', 1, 'Kho mát (2-8°C)', 'Đang sử dụng');

-- 5. Tồn kho
INSERT INTO ton_kho (ma_ton_kho, ma_san_pham, ma_vi_tri, so_luong, han_su_dung) VALUES
('TKHO01', 'SP01', 'VT04', 120, '2027-02-15'),
('TKHO02', 'SP02', 'VT02', 80, '2027-06-30'),
('TKHO03', 'SP03', 'VT01', 150, '2027-12-31'),
('TKHO04', 'SP04', NULL, 35, '2027-09-20'),
('TKHO05', 'SP05', 'VT01', 60, '2027-08-10');

-- 6. Nhân viên
INSERT INTO nhan_vien (ma_nhan_vien, ho_ten, so_dien_thoai, ngay_vao_lam, trang_thai) VALUES
('TK01', 'Nguyễn Văn Hùng', '0981111111', '2024-03-01', 'Đang làm việc'),
('TK02', 'Trần Thị Mai', '0982222222', '2024-06-15', 'Đang làm việc'),
('NV01', 'Lê Minh Tuấn', '0983333333', '2025-01-10', 'Đang làm việc'),
('NV02', 'Phạm Ngọc Lan', '0984444444', '2025-02-20', 'Đang làm việc'),
('NV03', 'Hoàng Quốc Bảo', '0985555555', '2025-05-05', 'Đang làm việc'),
('NV04', 'Đỗ Thị Hạnh', '0986666666', '2025-07-01', 'Nghỉ phép');

-- 7. Thủ kho (Kế thừa từ Nhân viên)
INSERT INTO thu_kho (ma_nhan_vien, ngay_bo_nhiem, ma_kho_phu_trach) VALUES
('TK01', '2024-09-01', 'KHO01'),
('TK02', '2025-01-01', 'KHO02');

-- 8. Nhân viên kho (Kế thừa từ Nhân viên)
INSERT INTO nhan_vien_kho (ma_nhan_vien, cong_viec_chinh, ma_thu_kho_quan_ly) VALUES
('NV01', 'Kiểm nhận hàng nhập', 'TK01'),
('NV02', 'Sắp xếp hàng lên kệ', 'TK01'),
('NV03', 'Đóng gói và xuất hàng', 'TK01'),
('NV04', 'Kiểm tra nhiệt độ kho lạnh', 'TK02');

-- 9. Chấm công
INSERT INTO cham_cong (ma_cham_cong, ma_nhan_vien, ngay_lam, gio_vao, gio_ra, trang_thai) VALUES
('CC001', 'TK01', '2026-12-01', '07:55:00', '17:05:00', 'Đủ công'),
('CC002', 'NV01', '2026-12-01', '08:00:00', '17:00:00', 'Đủ công'),
('CC003', 'NV02', '2026-12-01', '08:15:00', '17:10:00', 'Đi muộn'),
('CC004', 'NV03', '2026-12-02', '07:50:00', '16:30:00', 'Về sớm'),
('CC005', 'TK02', '2026-12-02', '07:58:00', '17:02:00', 'Đủ công'),
('CC006', 'NV01', '2026-12-03', '08:05:00', NULL, 'Đi muộn');

-- 10. Chứng từ OCR
INSERT INTO chung_tu_ocr (ma_chung_tu, ten_file_anh, ngay_tai_len, noi_dung_nhan_dang, trang_thai) VALUES
('OCR01', 'hoa_don_nhap_01.jpg', '2026-12-01 09:00:00', 'NCC01 - Sữa tươi tiệt trùng 1L x 120', 'Đã xác nhận'),
('OCR02', 'hoa_don_nhap_02.jpg', '2026-12-03 14:20:00', 'NCC03 - Vitamin C 500mg x 35', 'Chờ xác nhận');

-- 11. Phiếu nhập
INSERT INTO phieu_nhap (ma_phieu_nhap, ngay_nhap, ma_nha_cung_cap, ma_nhan_vien_lap, ma_chung_tu, trang_thai) VALUES
('PN001', '2026-12-01 09:30:00', 'NCC01', 'TK01', 'OCR01', 'Đã duyệt'),
('PN002', '2026-12-03 15:00:00', 'NCC03', 'NV01', 'OCR02', 'Chờ duyệt');

-- 12. Chi tiết phiếu nhập
INSERT INTO chi_tiet_phieu_nhap (ma_chi_tiet, ma_phieu_nhap, ma_san_pham, so_luong_nhap, don_gia_nhap, han_su_dung) VALUES
('CTPN01', 'PN001', 'SP01', 120, 28000.00, '2027-02-15'),
('CTPN02', 'PN001', 'SP02', 80, 145000.00, '2027-06-30'),
('CTPN03', 'PN002', 'SP04', 35, 95000.00, '2027-09-20');

-- 13. Phiếu xuất
INSERT INTO phieu_xuat (ma_phieu_xuat, ngay_xuat, ma_nhan_vien_lap, nguoi_nhan, trang_thai) VALUES
('PX001', '2026-12-02 10:15:00', 'NV03', 'Siêu thị Bách Hóa Xanh Q.Bình Tân', 'Đã duyệt'),
('PX002', '2026-12-04 11:00:00', 'TK01', 'Cửa hàng Tiện Lợi 24h', 'Chờ duyệt');

-- 14. Chi tiết phiếu xuất
INSERT INTO chi_tiet_phieu_xuat (ma_chi_tiet, ma_phieu_xuat, ma_ton_kho, so_luong_xuat) VALUES
('CTPX01', 'PX001', 'TKHO03', 30),
('CTPX02', 'PX001', 'TKHO05', 10),
('CTPX03', 'PX002', 'TKHO02', 15);
