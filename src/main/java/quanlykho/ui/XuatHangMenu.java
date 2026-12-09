package quanlykho.ui;

import quanlykho.dao.PhieuXuatDAO;
import quanlykho.model.ChiTietPhieuXuat;
import quanlykho.model.NhanVienKho;
import quanlykho.model.PhieuXuat;
import quanlykho.model.ThuKho;
import quanlykho.service.XuatHangService;
import quanlykho.util.NhapLieu;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public final class XuatHangMenu {

    private static final PhieuXuatDAO DAO = new PhieuXuatDAO();
    private static final XuatHangService SERVICE = new XuatHangService();

    private XuatHangMenu() {
    }

    public static void chay() {
        while (true) {
            NhapLieu.inTieuDe("Tính năng 5: Xuất hàng và cập nhật tồn kho");
            System.out.println("1. Lập phiếu xuất");
            System.out.println("2. Xem danh sách phiếu xuất");
            System.out.println("3. Thủ kho duyệt phiếu xuất");
            System.out.println("4. Nhân viên kho thực hiện xuất hàng");
            System.out.println("0. Quay lại");

            int chon = NhapLieu.docSoNguyen("Chọn chức năng", 0, 4);
            switch (chon) {
                case 1 -> lapPhieuXuat();
                case 2 -> xemDanhSachPhieu();
                case 3 -> duyetPhieuXuat();
                case 4 -> thucHienXuatHang();
                case 0 -> {
                    return;
                }
                default -> {
                }
            }
        }
    }

    private static void lapPhieuXuat() {
        NhapLieu.inTieuDe("Lập phiếu xuất");
        try {
            String maPhieu = NhapLieu.docChuoiKhongRong("Mã phiếu xuất");
            LocalDate ngayXuat = NhapLieu.docNgay("Ngày xuất");
            String maNhanVien = NhapLieu.docChuoiKhongRong("Mã nhân viên lập");
            String nguoiNhan = NhapLieu.docChuoiKhongRong("Người nhận");

            PhieuXuat phieu = new PhieuXuat(maPhieu, ngayXuat, maNhanVien,
                    nguoiNhan, "Chờ duyệt");
            themCacDongHang(phieu);

            if (!phieu.kiemTraDuTonKho()) {
                NhapLieu.inLoi("Tổng số lượng xuất vượt quá tồn kho hoặc dữ liệu không hợp lệ.");
                NhapLieu.tamDung();
                return;
            }

            SERVICE.taoPhieuXuat(phieu);
            NhapLieu.inThanhCong("Đã lưu phiếu xuất " + maPhieu + " ở trạng thái Chờ duyệt.");
        } catch (SQLException | IllegalArgumentException e) {
            NhapLieu.inLoi(e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void themCacDongHang(PhieuXuat phieu) throws SQLException {
        List<String[]> dsTon = DAO.layTonKhoCoHang();
        if (dsTon.isEmpty()) {
            throw new IllegalArgumentException("Hiện không có hàng trong tồn kho để xuất.");
        }

        System.out.printf("%-12s %-12s %-24s %-12s %-10s %-12s%n",
                "Mã tồn", "Mã SP", "Tên sản phẩm", "Mã vị trí", "Số lượng", "Hạn dùng");
        System.out.println("-".repeat(90));
        for (String[] row : dsTon) {
            System.out.printf("%-12s %-12s %-24s %-12s %-10s %-12s%n",
                    row[0], row[1], row[2], row[3] == null ? "Chưa xếp" : row[3], row[4], row[5]);
        }

        do {
            String maTonKho = NhapLieu.docChuoiKhongRong("Mã tồn kho cần xuất");
            int soLuong = NhapLieu.docSoNguyen("Số lượng xuất", 1, Integer.MAX_VALUE);
            phieu.themChiTiet(new ChiTietPhieuXuat(null, phieu.getMaPhieuXuat(), maTonKho, soLuong));
        } while (NhapLieu.xacNhan("Thêm dòng hàng khác?"));
    }

    private static void xemDanhSachPhieu() {
        NhapLieu.inTieuDe("Danh sách phiếu xuất");
        try {
            List<PhieuXuat> ds = DAO.layTatCa();
            if (ds.isEmpty()) {
                System.out.println("Chưa có phiếu xuất nào.");
            } else {
                System.out.printf("%-16s %-14s %-14s %-22s %-15s%n",
                        "Mã phiếu", "Ngày xuất", "Mã NV lập", "Người nhận", "Trạng thái");
                System.out.println("-".repeat(86));
                for (PhieuXuat p : ds) {
                    System.out.printf("%-16s %-14s %-14s %-22s %-15s%n",
                            p.getMaPhieuXuat(), p.getNgayXuat(), p.getMaNhanVienLap(),
                            p.getNguoiNhan(), p.getTrangThai());
                }
            }
        } catch (SQLException e) {
            NhapLieu.inLoi("Không thể tải phiếu xuất: " + e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static void duyetPhieuXuat() {
        NhapLieu.inTieuDe("Thủ kho duyệt phiếu xuất");
        String maThuKho = NhapLieu.docChuoiKhongRong("Mã thủ kho");
        String maPhieu = NhapLieu.docChuoiKhongRong("Mã phiếu xuất cần duyệt");
        ThuKho thuKho = new ThuKho();
        thuKho.setMaNhanVien(maThuKho);
        PhieuXuat phieu = new PhieuXuat();
        phieu.setMaPhieuXuat(maPhieu);
        if (thuKho.duyetPhieuXuat(phieu)) {
            NhapLieu.inThanhCong("Phiếu xuất đã được duyệt.");
        } else {
            NhapLieu.inLoi("Không duyệt được phiếu. Kiểm tra mã thủ kho, mã phiếu hoặc trạng thái phiếu.");
        }
        NhapLieu.tamDung();
    }

    private static void thucHienXuatHang() {
        NhapLieu.inTieuDe("Nhân viên kho thực hiện xuất hàng");
        String maNhanVien = NhapLieu.docChuoiKhongRong("Mã nhân viên kho");
        String maPhieu = NhapLieu.docChuoiKhongRong("Mã phiếu xuất đã duyệt");

        try {
            PhieuXuat phieu = timPhieu(maPhieu);
            if (phieu == null) {
                NhapLieu.inLoi("Không tìm thấy phiếu xuất.");
            } else {
                NhanVienKho nhanVien = new NhanVienKho();
                nhanVien.setMaNhanVien(maNhanVien);
                if (!nhanVien.thucHienXuatHang(phieu)) {
                    NhapLieu.inLoi("Phiếu chưa được duyệt hoặc thông tin nhân viên không hợp lệ.");
                } else if (phieu.xacNhanXuatKho()) {
                    NhapLieu.inThanhCong("Xuất hàng thành công. Tồn kho và trạng thái kệ đã được cập nhật.");
                } else {
                    NhapLieu.inLoi("Không thể xác nhận xuất kho. Vui lòng kiểm tra lại tồn kho.");
                }
            }
        } catch (SQLException e) {
            NhapLieu.inLoi("Lỗi khi xuất hàng: " + e.getMessage());
        }
        NhapLieu.tamDung();
    }

    private static PhieuXuat timPhieu(String maPhieu) throws SQLException {
        for (PhieuXuat p : DAO.layTatCa()) {
            if (p.getMaPhieuXuat().equalsIgnoreCase(maPhieu)) {
                p.getDanhSachChiTiet().addAll(DAO.layChiTiet(maPhieu));
                return p;
            }
        }
        return null;
    }
}
