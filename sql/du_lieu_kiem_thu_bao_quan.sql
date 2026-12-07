-- Dữ liệu kiểm thử riêng cho Tính năng 4 (TV1).
-- Chạy sau script_kho.sql và du_lieu_mau.sql trong CSDL quan_ly_kho.
-- Dữ liệu được thiết kế để kiểm tra đủ 4 cảnh báo của kịch bản 6.

USE quan_ly_kho;

-- Cho phép chạy lại script mà không tạo bản ghi kiểm thử trùng.
DELETE FROM ton_kho WHERE ma_ton_kho IN ('TKTEST01', 'TKTEST02', 'TKTEST03', 'TKTEST04');
DELETE FROM vi_tri_ke WHERE ma_vi_tri = 'VTTEST01';
DELETE FROM san_pham WHERE ma_san_pham = 'SP06';

-- Sản phẩm có mức tồn tối thiểu 100 nhưng chỉ có 5 đơn vị tồn.
INSERT INTO san_pham (ma_san_pham, ten_san_pham, don_vi_tinh, muc_ton_toi_thieu, yeu_cau_bao_quan)
VALUES ('SP06', 'Bột ngũ cốc kiểm thử', 'Gói', 100, 'Nhiệt độ thường');

-- Kệ mát trống trong KHO01 để kiểm thử thao tác di chuyển hàng sai bảo quản.
INSERT INTO vi_tri_ke (ma_vi_tri, ma_kho, day_ke, tang, loai_bao_quan, trang_thai)
VALUES ('VTTEST01', 'KHO01', 'Dãy TEST', 1, 'Kho mát (2-8°C)', 'Trống');

-- TKTEST01: sắp hết hạn trong 30 ngày.
-- TKTEST02: đã hết hạn.
-- TKTEST03: tồn dưới mức tối thiểu.
-- TKTEST04: SP01 cần kho mát nhưng đang đặt tại kệ thường VT03.
INSERT INTO ton_kho (ma_ton_kho, ma_san_pham, ma_vi_tri, so_luong, han_su_dung) VALUES
('TKTEST01', 'SP03', 'VT01', 8, DATE_ADD(CURDATE(), INTERVAL 10 DAY)),
('TKTEST02', 'SP03', 'VT01', 6, DATE_SUB(CURDATE(), INTERVAL 10 DAY)),
('TKTEST03', 'SP06', 'VT01', 5, DATE_ADD(CURDATE(), INTERVAL 180 DAY)),
('TKTEST04', 'SP01', 'VT03', 3, DATE_ADD(CURDATE(), INTERVAL 180 DAY));

-- Đồng bộ trạng thái kệ sau khi thêm dữ liệu kiểm thử.
UPDATE vi_tri_ke v
SET v.trang_thai = CASE
    WHEN EXISTS (SELECT 1 FROM ton_kho tk WHERE tk.ma_vi_tri = v.ma_vi_tri AND tk.so_luong > 0)
    THEN 'Có hàng' ELSE 'Trống' END
WHERE v.ma_vi_tri IN ('VT01', 'VT03');
