CREATE DATABASE IF NOT EXISTS quan_ly_kho
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE quan_ly_kho;

-- 1. Nhà cung cấp
CREATE TABLE nha_cung_cap (
                              ma_nha_cung_cap VARCHAR(20) PRIMARY KEY,
                              ten_nha_cung_cap VARCHAR(255) NOT NULL,
                              so_dien_thoai VARCHAR(15),
                              email VARCHAR(100),
                              dia_chi VARCHAR(255)
) ENGINE=InnoDB;

-- 2. Sản phẩm
CREATE TABLE san_pham (
                          ma_san_pham VARCHAR(20) PRIMARY KEY,
                          ten_san_pham VARCHAR(255) NOT NULL,
                          don_vi_tinh VARCHAR(50) NOT NULL,
                          muc_ton_toi_thieu INT DEFAULT 0 CHECK (muc_ton_toi_thieu >= 0),
                          yeu_cau_bao_quan VARCHAR(255)
) ENGINE=InnoDB;

-- 3. Kho
CREATE TABLE kho (
                     ma_kho VARCHAR(20) PRIMARY KEY,
                     ten_kho VARCHAR(150) NOT NULL,
                     dia_chi VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

-- 4. Vị trí kệ
CREATE TABLE vi_tri_ke (
                           ma_vi_tri VARCHAR(20) PRIMARY KEY,
                           ma_kho VARCHAR(20) NOT NULL,
                           day_ke VARCHAR(50) NOT NULL,
                           tang INT NOT NULL CHECK (tang >= 0),
                           loai_bao_quan VARCHAR(100),
                           trang_thai VARCHAR(50) DEFAULT 'Trống',
                           CONSTRAINT fk_vitri_kho FOREIGN KEY (ma_kho) REFERENCES kho(ma_kho)
) ENGINE=InnoDB;

-- 5. Tồn kho (ĐÃ SỬA: ma_vi_tri cho phép NULL)
CREATE TABLE ton_kho (
                         ma_ton_kho VARCHAR(20) PRIMARY KEY,
                         ma_san_pham VARCHAR(20) NOT NULL,
                         ma_vi_tri VARCHAR(20) NULL,
                         so_luong INT NOT NULL DEFAULT 0 CHECK (so_luong >= 0),
                         han_su_dung DATE,
                         CONSTRAINT fk_tonkho_sanpham FOREIGN KEY (ma_san_pham) REFERENCES san_pham(ma_san_pham),
                         CONSTRAINT fk_tonkho_vitri FOREIGN KEY (ma_vi_tri) REFERENCES vi_tri_ke(ma_vi_tri)
) ENGINE=InnoDB;

-- 6. Nhân viên
CREATE TABLE nhan_vien (
                           ma_nhan_vien VARCHAR(20) PRIMARY KEY,
                           ho_ten VARCHAR(150) NOT NULL,
                           so_dien_thoai VARCHAR(15),
                           ngay_vao_lam DATE NOT NULL,
                           trang_thai VARCHAR(50) DEFAULT 'Đang làm việc'
) ENGINE=InnoDB;

-- 7. Thủ kho (Kế thừa từ Nhân viên)
CREATE TABLE thu_kho (
                         ma_nhan_vien VARCHAR(20) PRIMARY KEY,
                         ngay_bo_nhiem DATE NOT NULL,
                         ma_kho_phu_trach VARCHAR(20) NOT NULL,
                         CONSTRAINT fk_thukho_nhanvien FOREIGN KEY (ma_nhan_vien) REFERENCES nhan_vien(ma_nhan_vien),
                         CONSTRAINT fk_thukho_kho FOREIGN KEY (ma_kho_phu_trach) REFERENCES kho(ma_kho)
) ENGINE=InnoDB;

-- 8. Nhân viên kho (Kế thừa từ Nhân viên)
CREATE TABLE nhan_vien_kho (
                               ma_nhan_vien VARCHAR(20) PRIMARY KEY,
                               cong_viec_chinh VARCHAR(255),
                               ma_thu_kho_quan_ly VARCHAR(20) NOT NULL,
                               CONSTRAINT fk_nvkho_nhanvien FOREIGN KEY (ma_nhan_vien) REFERENCES nhan_vien(ma_nhan_vien),
                               CONSTRAINT fk_nvkho_thukho FOREIGN KEY (ma_thu_kho_quan_ly) REFERENCES thu_kho(ma_nhan_vien)
) ENGINE=InnoDB;

-- 9. Chấm công
CREATE TABLE cham_cong (
                           ma_cham_cong VARCHAR(20) PRIMARY KEY,
                           ma_nhan_vien VARCHAR(20) NOT NULL,
                           ngay_lam DATE NOT NULL,
                           gio_vao TIME,
                           gio_ra TIME,
                           trang_thai VARCHAR(50),
                           CONSTRAINT fk_chamcong_nhanvien FOREIGN KEY (ma_nhan_vien) REFERENCES nhan_vien(ma_nhan_vien)
) ENGINE=InnoDB;

-- 10. Chứng từ OCR (ĐÃ SỬA: trạng thái mặc định)
CREATE TABLE chung_tu_ocr (
                              ma_chung_tu VARCHAR(20) PRIMARY KEY,
                              ten_file_anh VARCHAR(255) NOT NULL,
                              ngay_tai_len DATETIME DEFAULT CURRENT_TIMESTAMP,
                              noi_dung_nhan_dang TEXT,
                              trang_thai VARCHAR(50) DEFAULT 'Chờ xác nhận'
) ENGINE=InnoDB;

-- 11. Phiếu nhập (ĐÃ THÊM: trang_thai)
CREATE TABLE phieu_nhap (
                            ma_phieu_nhap VARCHAR(20) PRIMARY KEY,
                            ngay_nhap DATETIME DEFAULT CURRENT_TIMESTAMP,
                            ma_nha_cung_cap VARCHAR(20) NOT NULL,
                            ma_nhan_vien_lap VARCHAR(20) NOT NULL,
                            ma_chung_tu VARCHAR(20) NULL,
                            trang_thai VARCHAR(50) DEFAULT 'Chờ duyệt',
                            CONSTRAINT fk_phieunhap_ncc FOREIGN KEY (ma_nha_cung_cap) REFERENCES nha_cung_cap(ma_nha_cung_cap),
                            CONSTRAINT fk_phieunhap_nhanvien FOREIGN KEY (ma_nhan_vien_lap) REFERENCES nhan_vien(ma_nhan_vien),
                            CONSTRAINT fk_phieunhap_chungtu FOREIGN KEY (ma_chung_tu) REFERENCES chung_tu_ocr(ma_chung_tu)
) ENGINE=InnoDB;

-- 12. Chi tiết phiếu nhập
CREATE TABLE chi_tiet_phieu_nhap (
                                     ma_chi_tiet VARCHAR(20) PRIMARY KEY,
                                     ma_phieu_nhap VARCHAR(20) NOT NULL,
                                     ma_san_pham VARCHAR(20) NOT NULL,
                                     so_luong_nhap INT NOT NULL CHECK (so_luong_nhap > 0),
                                     don_gia_nhap DECIMAL(15, 2) NOT NULL CHECK (don_gia_nhap >= 0),
                                     han_su_dung DATE,
                                     CONSTRAINT fk_ctpn_phieunhap FOREIGN KEY (ma_phieu_nhap) REFERENCES phieu_nhap(ma_phieu_nhap),
                                     CONSTRAINT fk_ctpn_sanpham FOREIGN KEY (ma_san_pham) REFERENCES san_pham(ma_san_pham)
) ENGINE=InnoDB;

-- 13. Phiếu xuất (ĐÃ THÊM: trang_thai)
CREATE TABLE phieu_xuat (
                            ma_phieu_xuat VARCHAR(20) PRIMARY KEY,
                            ngay_xuat DATETIME DEFAULT CURRENT_TIMESTAMP,
                            ma_nhan_vien_lap VARCHAR(20) NOT NULL,
                            nguoi_nhan VARCHAR(150) NOT NULL,
                            trang_thai VARCHAR(50) DEFAULT 'Chờ duyệt',
                            CONSTRAINT fk_phieuxuat_nhanvien FOREIGN KEY (ma_nhan_vien_lap) REFERENCES nhan_vien(ma_nhan_vien)
) ENGINE=InnoDB;

-- 14. Chi tiết phiếu xuất
CREATE TABLE chi_tiet_phieu_xuat (
                                     ma_chi_tiet VARCHAR(20) PRIMARY KEY,
                                     ma_phieu_xuat VARCHAR(20) NOT NULL,
                                     ma_ton_kho VARCHAR(20) NOT NULL,
                                     so_luong_xuat INT NOT NULL CHECK (so_luong_xuat > 0),
                                     CONSTRAINT fk_ctpx_phieuxuat FOREIGN KEY (ma_phieu_xuat) REFERENCES phieu_xuat(ma_phieu_xuat),
                                     CONSTRAINT fk_ctpx_tonkho FOREIGN KEY (ma_ton_kho) REFERENCES ton_kho(ma_ton_kho)
<<<<<<< HEAD
) ENGINE=InnoDB;
=======
) ENGINE=InnoDB;
>>>>>>> origin/tv3-len-ke
