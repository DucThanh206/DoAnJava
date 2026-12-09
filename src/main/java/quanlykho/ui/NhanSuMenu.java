package quanlykho.ui;

import quanlykho.model.ChamCong;
import quanlykho.model.NhanVien;
import quanlykho.model.NhanVienKho;
import quanlykho.model.ThuKho;
import quanlykho.service.NhanSuService;
import quanlykho.service.NhanSuService.ThongKeNhanVien;
import quanlykho.util.NhapLieu;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * Menu: Tính năng 6 - Theo dõi nhân sự tại kho
 * Người phụ trách: TV5 (chỉ người này sửa file này).
 */
public final class NhanSuMenu {

    private static final NhanSuService SERVICE = new NhanSuService();

    private NhanSuMenu() {
    }

    public static void chay() {
        while (true) {
            NhapLieu.inTieuDe("Theo dõi nhân sự tại kho");
            System.out.println("1. Xem danh sách toàn bộ nhân viên");
            System.out.println("2. Xem danh sách Thủ kho");
            System.out.println("3. Xem danh sách Nhân viên kho");
            System.out.println("4. Thêm Thủ kho mới");
            System.out.println("5. Thêm Nhân viên kho mới");
            System.out.println("6. Cập nhật thông tin / trạng thái nhân viên");
            System.out.println("7. Tìm kiếm nhân viên theo mã hoặc tên");
            System.out.println("8. Chấm công vào (Check-in)");
            System.out.println("9. Chấm công ra (Check-out)");
            System.out.println("10. Xem bảng chấm công");
            System.out.println("11. Thống kê chấm công theo tháng");
            System.out.println("12. Phân công công việc cho Nhân viên kho");
            System.out.println("0. Quay lại menu chính");

            int chon = NhapLieu.docSoNguyen("Chọn chức năng", 0, 12);
            switch (chon) {
                case 1 -> xemTatCaNhanVien();
                case 2 -> xemDanhSachThuKho();
                case 3 -> xemDanhSachNhanVienKho();
                case 4 -> themThuKho();
                case 5 -> themNhanVienKho();
                case 6 -> capNhatNhanVien();
                case 7 -> timKiemNhanVien();
                case 8 -> chamCongVao();
                case 9 -> chamCongRa();
                case 10 -> xemBangChamCong();
                case 11 -> thongKeTheoThang();
                case 12 -> phanCongCongViec();
                case 0 -> {
                    return;
                }
                default -> {
                }
            }
        }
    }

    private static void xemTatCaNhanVien() {
        try {
            List<NhanVien> ds = SERVICE.layTatCaNhanVien();
            inDanhSachNhanVien(ds);
        } catch (SQLException e) {
            NhapLieu.inLoi("Không thể tải danh sách nhân viên: " + e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void xemDanhSachThuKho() {
        try {
            List<ThuKho> ds = SERVICE.layTatCaThuKho();
            if (ds.isEmpty()) {
                System.out.println("Chưa có thủ kho nào.");
            } else {
                System.out.printf("%-10s %-24s %-13s %-12s %-12s %-10s %-15s%n",
                        "Mã NV", "Họ tên", "SĐT", "Vào làm", "Bổ nhiệm", "Mã kho", "Trạng thái");
                System.out.println("-".repeat(100));
                for (ThuKho tk : ds) {
                    System.out.printf("%-10s %-24s %-13s %-12s %-12s %-10s %-15s%n",
                            tk.getMaNhanVien(),
                            tk.getHoTen(),
                            giaTri(tk.getSoDienThoai()),
                            dinhDangNgay(tk.getNgayVaoLam()),
                            dinhDangNgay(tk.getNgayBoNhiem()),
                            tk.getMaKhoPhuTrach(),
                            tk.getTrangThai());
                }
            }
        } catch (SQLException e) {
            NhapLieu.inLoi("Không thể tải danh sách thủ kho: " + e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void xemDanhSachNhanVienKho() {
        try {
            List<NhanVienKho> ds = SERVICE.layTatCaNhanVienKho();
            if (ds.isEmpty()) {
                System.out.println("Chưa có nhân viên kho nào.");
            } else {
                System.out.printf("%-10s %-24s %-13s %-12s %-25s %-10s %-15s%n",
                        "Mã NV", "Họ tên", "SĐT", "Vào làm", "Công việc chính", "Thủ kho", "Trạng thái");
                System.out.println("-".repeat(113));
                for (NhanVienKho nvk : ds) {
                    System.out.printf("%-10s %-24s %-13s %-12s %-25s %-10s %-15s%n",
                            nvk.getMaNhanVien(),
                            nvk.getHoTen(),
                            giaTri(nvk.getSoDienThoai()),
                            dinhDangNgay(nvk.getNgayVaoLam()),
                            giaTri(nvk.getCongViecChinh()),
                            nvk.getMaThuKhoQuanLy(),
                            nvk.getTrangThai());
                }
            }
        } catch (SQLException e) {
            NhapLieu.inLoi("Không thể tải danh sách nhân viên kho: " + e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void themThuKho() {
        NhapLieu.inTieuDe("Thêm Thủ kho mới");
        String ma = NhapLieu.docChuoiKhongRong("Mã nhân viên (vd: TK03)");
        String hoTen = NhapLieu.docChuoiKhongRong("Họ tên");
        String sdt = NhapLieu.docChuoi("Số điện thoại");
        LocalDate ngayVaoLam = NhapLieu.docNgay("Ngày vào làm");
        LocalDate ngayBoNhiem = NhapLieu.docNgay("Ngày bổ nhiệm");
        String maKho = NhapLieu.docChuoiKhongRong("Mã kho phụ trách");

        ThuKho tk = new ThuKho(ma, hoTen, sdt.isEmpty() ? null : sdt,
                ngayVaoLam, "Đang làm", ngayBoNhiem, maKho);
        try {
            SERVICE.themThuKho(tk);
            NhapLieu.inThanhCong("Đã thêm thủ kho " + ma + " - " + hoTen);
        } catch (IllegalArgumentException | SQLException e) {
            NhapLieu.inLoi(e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void themNhanVienKho() {
        NhapLieu.inTieuDe("Thêm Nhân viên kho mới");
        String ma = NhapLieu.docChuoiKhongRong("Mã nhân viên (vd: NV05)");
        String hoTen = NhapLieu.docChuoiKhongRong("Họ tên");
        String sdt = NhapLieu.docChuoi("Số điện thoại");
        LocalDate ngayVaoLam = NhapLieu.docNgay("Ngày vào làm");
        String congViec = chonCongViecChinh();
        String maThuKho = NhapLieu.docChuoiKhongRong("Mã thủ kho quản lý");

        NhanVienKho nvk = new NhanVienKho(ma, hoTen, sdt.isEmpty() ? null : sdt,
                ngayVaoLam, "Đang làm", congViec, maThuKho);
        try {
            SERVICE.themNhanVienKho(nvk);
            NhapLieu.inThanhCong("Đã thêm nhân viên kho " + ma + " - " + hoTen);
        } catch (IllegalArgumentException | SQLException e) {
            NhapLieu.inLoi(e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void capNhatNhanVien() {
        NhapLieu.inTieuDe("Cập nhật thông tin / trạng thái nhân viên");
        String ma = NhapLieu.docChuoiKhongRong("Nhập mã nhân viên cần sửa");
        try {
            ThuKho tk = SERVICE.timThuKhoTheoMa(ma);
            if (tk != null) {
                capNhatThuKho(tk);
                NhapLieu.tamDung();
                return;
            }
            NhanVienKho nvk = SERVICE.timNhanVienKhoTheoMa(ma);
            if (nvk != null) {
                capNhatNhanVienKho(nvk);
                NhapLieu.tamDung();
                return;
            }
            NhanVien nv = SERVICE.timNhanVienTheoMa(ma);
            if (nv == null) {
                NhapLieu.inLoi("Không tìm thấy nhân viên có mã '" + ma + "'.");
            } else {
                String tt = chonTrangThaiNhanVien(nv.getTrangThai());
                SERVICE.capNhatTrangThaiNhanVien(ma, tt);
                NhapLieu.inThanhCong("Đã cập nhật trạng thái nhân viên " + ma + " thành '" + tt + "'.");
            }
        } catch (IllegalArgumentException | SQLException e) {
            NhapLieu.inLoi(e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void capNhatThuKho(ThuKho tk) throws SQLException {
        System.out.println("Đang sửa Thủ kho: " + tk.getHoTen() + " (Enter để giữ nguyên)");
        String hoTen = NhapLieu.docChuoi("Họ tên mới [" + tk.getHoTen() + "]");
        if (!hoTen.isEmpty()) {
            tk.setHoTen(hoTen);
        }
        String sdt = NhapLieu.docChuoi("SĐT mới [" + giaTri(tk.getSoDienThoai()) + "]");
        if (!sdt.isEmpty()) {
            tk.setSoDienThoai(sdt);
        }
        String maKho = NhapLieu.docChuoi("Mã kho phụ trách mới [" + tk.getMaKhoPhuTrach() + "]");
        if (!maKho.isEmpty()) {
            tk.setMaKhoPhuTrach(maKho);
        }
        tk.setTrangThai(chonTrangThaiNhanVien(tk.getTrangThai()));
        SERVICE.capNhatThuKho(tk);
        NhapLieu.inThanhCong("Đã cập nhật thông tin thủ kho " + tk.getMaNhanVien());
    }

    private static void capNhatNhanVienKho(NhanVienKho nvk) throws SQLException {
        System.out.println("Đang sửa Nhân viên kho: " + nvk.getHoTen() + " (Enter để giữ nguyên)");
        String hoTen = NhapLieu.docChuoi("Họ tên mới [" + nvk.getHoTen() + "]");
        if (!hoTen.isEmpty()) {
            nvk.setHoTen(hoTen);
        }
        String sdt = NhapLieu.docChuoi("SĐT mới [" + giaTri(nvk.getSoDienThoai()) + "]");
        if (!sdt.isEmpty()) {
            nvk.setSoDienThoai(sdt);
        }
        String congViec = NhapLieu.docChuoi("Công việc chính mới [" + giaTri(nvk.getCongViecChinh()) + "]");
        if (!congViec.isEmpty()) {
            nvk.setCongViecChinh(congViec);
        }
        String maThuKho = NhapLieu.docChuoi("Mã thủ kho quản lý mới [" + nvk.getMaThuKhoQuanLy() + "]");
        if (!maThuKho.isEmpty()) {
            nvk.setMaThuKhoQuanLy(maThuKho);
        }
        nvk.setTrangThai(chonTrangThaiNhanVien(nvk.getTrangThai()));
        SERVICE.capNhatNhanVienKho(nvk);
        NhapLieu.inThanhCong("Đã cập nhật thông tin nhân viên kho " + nvk.getMaNhanVien());
    }

    private static String chonTrangThaiNhanVien(String hienTai) {
        System.out.println("Trạng thái hiện tại: " + hienTai);
        System.out.println("  1. Đang làm");
        System.out.println("  2. Đã nghỉ");
        System.out.println("  0. Giữ nguyên");
        int chon = NhapLieu.docSoNguyen("Chọn trạng thái", 0, 2);
        return switch (chon) {
            case 1 -> "Đang làm";
            case 2 -> "Đã nghỉ";
            default -> hienTai;
        };
    }

    private static void timKiemNhanVien() {
        String tuKhoa = NhapLieu.docChuoiKhongRong("Nhập mã hoặc tên nhân viên cần tìm");
        try {
            List<NhanVien> ds = SERVICE.timKiemNhanVien(tuKhoa);
            inDanhSachNhanVien(ds);
        } catch (SQLException e) {
            NhapLieu.inLoi("Lỗi tìm kiếm: " + e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void chamCongVao() {
        NhapLieu.inTieuDe("Chấm công vào (Check-in)");
        String maCC = NhapLieu.docChuoiKhongRong("Mã chấm công (vd: CC007)");
        String maNV = NhapLieu.docChuoiKhongRong("Mã nhân viên");
        LocalDate ngay = NhapLieu.docNgayHoacTrong("Ngày làm");
        if (ngay == null) {
            ngay = LocalDate.now();
        }
        LocalTime gioVao = NhapLieu.docGio("Giờ vào");
        try {
            ChamCong cc = SERVICE.chamCongVao(maCC, maNV, ngay, gioVao);
            NhapLieu.inThanhCong("Đã chấm công vào: " + cc.getMaChamCong()
                    + " | Trạng thái: " + cc.getTrangThai());
        } catch (IllegalArgumentException | SQLException e) {
            NhapLieu.inLoi(e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void chamCongRa() {
        NhapLieu.inTieuDe("Chấm công ra (Check-out)");
        String maNV = NhapLieu.docChuoiKhongRong("Mã nhân viên");
        LocalDate ngay = NhapLieu.docNgayHoacTrong("Ngày làm");
        if (ngay == null) {
            ngay = LocalDate.now();
        }
        LocalTime gioRa = NhapLieu.docGio("Giờ ra");
        try {
            ChamCong cc = SERVICE.chamCongRa(maNV, ngay, gioRa);
            NhapLieu.inThanhCong("Đã chấm công ra: " + cc.getMaChamCong()
                    + " | Trạng thái: " + cc.getTrangThai());
        } catch (IllegalArgumentException | SQLException e) {
            NhapLieu.inLoi(e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void xemBangChamCong() {
        NhapLieu.inTieuDe("Xem bảng chấm công");
        System.out.println("1. Theo mã nhân viên");
        System.out.println("2. Theo ngày");
        System.out.println("3. Theo tháng/năm");
        System.out.println("0. Quay lại");
        int chon = NhapLieu.docSoNguyen("Chọn cách xem", 0, 3);
        try {
            List<ChamCong> ds;
            switch (chon) {
                case 1 -> {
                    String maNV = NhapLieu.docChuoiKhongRong("Mã nhân viên");
                    ds = SERVICE.layChamCongTheoNhanVien(maNV);
                }
                case 2 -> {
                    LocalDate ngay = NhapLieu.docNgay("Ngày cần xem");
                    ds = SERVICE.layChamCongTheoNgay(ngay);
                }
                case 3 -> {
                    int thang = NhapLieu.docSoNguyen("Tháng", 1, 12);
                    int nam = NhapLieu.docSoNguyen("Năm", 2000, 2100);
                    ds = SERVICE.layChamCongTheoThang(thang, nam);
                }
                default -> {
                    return;
                }
            }
            inDanhSachChamCong(ds);
        } catch (SQLException e) {
            NhapLieu.inLoi("Không thể tải bảng chấm công: " + e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void thongKeTheoThang() {
        NhapLieu.inTieuDe("Thống kê chấm công theo tháng");
        int thang = NhapLieu.docSoNguyen("Tháng", 1, 12);
        int nam = NhapLieu.docSoNguyen("Năm", 2000, 2100);
        try {
            Map<String, ThongKeNhanVien> ketQua = SERVICE.thongKeTheoThang(thang, nam);
            if (ketQua.isEmpty()) {
                System.out.println("Không có dữ liệu chấm công trong tháng " + thang + "/" + nam + ".");
            } else {
                System.out.printf("%-10s %-14s %-12s %-12s%n",
                        "Mã NV", "Số ngày công", "Đi trễ", "Tổng giờ");
                System.out.println("-".repeat(52));
                for (ThongKeNhanVien tk : ketQua.values()) {
                    System.out.printf("%-10s %-14d %-12d %-12.2f%n",
                            tk.maNhanVien, tk.soNgayCong, tk.soLanDiTre, tk.getTongGioLam());
                }
            }
        } catch (SQLException e) {
            NhapLieu.inLoi("Lỗi thống kê: " + e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void phanCongCongViec() {
        NhapLieu.inTieuDe("Phân công công việc cho Nhân viên kho");
        String maThuKho = NhapLieu.docChuoiKhongRong("Mã thủ kho phân công (vd: TK01)");
        try {
            List<NhanVienKho> dsThuocQuyen = SERVICE.layNhanVienKhoTheoThuKho(maThuKho);
            if (!dsThuocQuyen.isEmpty()) {
                System.out.println("Nhân viên kho thuộc quyền quản lý của " + maThuKho + ":");
                for (NhanVienKho item : dsThuocQuyen) {
                    System.out.printf("- %s | %s | Công việc hiện tại: %s%n",
                            item.getMaNhanVien(), item.getHoTen(), giaTri(item.getCongViecChinh()));
                }
            }
            String maNV = NhapLieu.docChuoiKhongRong("Mã nhân viên kho (vd: NV01)");
            String congViec = chonCongViecChinh();
            NhanVienKho nvk = SERVICE.phanCongCongViec(maThuKho, maNV, congViec);
            NhapLieu.inThanhCong("Đã phân công '" + nvk.getCongViecChinh() + "' cho "
                    + nvk.getMaNhanVien() + " (" + nvk.getHoTen() + "), Thủ kho quản lý: " + nvk.getMaThuKhoQuanLy());
        } catch (IllegalArgumentException | SQLException e) {
            NhapLieu.inLoi(e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static String chonCongViecChinh() {
        System.out.println("Chọn công việc chính:");
        System.out.println("  1. Nhập hàng");
        System.out.println("  2. Xuất hàng");
        System.out.println("  3. Sắp xếp kệ");
        int chon = NhapLieu.docSoNguyen("Chọn công việc", 1, 3);
        return switch (chon) {
            case 1 -> "Nhập hàng";
            case 2 -> "Xuất hàng";
            default -> "Sắp xếp kệ";
        };
    }

    private static void inDanhSachNhanVien(List<NhanVien> ds) {
        if (ds.isEmpty()) {
            System.out.println("Không có nhân viên nào.");
            return;
        }
        System.out.printf("%-10s %-25s %-15s %-14s %-15s%n",
                "Mã NV", "Họ tên", "Số điện thoại", "Ngày vào làm", "Trạng thái");
        System.out.println("-".repeat(83));
        for (NhanVien nv : ds) {
            System.out.printf("%-10s %-25s %-15s %-14s %-15s%n",
                    nv.getMaNhanVien(),
                    nv.getHoTen(),
                    giaTri(nv.getSoDienThoai()),
                    dinhDangNgay(nv.getNgayVaoLam()),
                    nv.getTrangThai());
        }
    }

    private static void inDanhSachChamCong(List<ChamCong> ds) {
        if (ds.isEmpty()) {
            System.out.println("Không có dữ liệu chấm công.");
            return;
        }
        System.out.printf("%-10s %-10s %-14s %-10s %-10s %-20s%n",
                "Mã CC", "Mã NV", "Ngày làm", "Giờ vào", "Giờ ra", "Trạng thái");
        System.out.println("-".repeat(78));
        for (ChamCong cc : ds) {
            System.out.printf("%-10s %-10s %-14s %-10s %-10s %-20s%n",
                    cc.getMaChamCong(),
                    cc.getMaNhanVien(),
                    dinhDangNgay(cc.getNgayLam()),
                    cc.getGioVao() != null ? cc.getGioVao().format(NhapLieu.DINH_DANG_GIO) : "--:--",
                    cc.getGioRa() != null ? cc.getGioRa().format(NhapLieu.DINH_DANG_GIO) : "--:--",
                    giaTri(cc.getTrangThai()));
        }
    }

    private static String dinhDangNgay(LocalDate d) {
        return d != null ? d.format(NhapLieu.DINH_DANG_NGAY) : "-";
    }

    private static String giaTri(String s) {
        return (s == null || s.isEmpty()) ? "-" : s;
    }
}