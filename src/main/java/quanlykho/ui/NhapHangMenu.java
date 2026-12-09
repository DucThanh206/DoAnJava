package quanlykho.ui;

import quanlykho.dao.NhaCungCapDAO;
import quanlykho.dao.NhanVienKhoDAO;
import quanlykho.dao.PhieuNhapDAO;
import quanlykho.dao.SanPhamDAO;
import quanlykho.dao.ThuKhoDAO;
import quanlykho.model.ChiTietPhieuNhap;
import quanlykho.model.ChungTuOCR;
import quanlykho.model.NhaCungCap;
import quanlykho.model.NhanVienKho;
import quanlykho.model.PhieuNhap;
import quanlykho.model.SanPham;
import quanlykho.model.ThuKho;
import quanlykho.service.ChungTuOCRService;
import quanlykho.service.ChungTuOCRService.DongOCR;
import quanlykho.service.ChungTuOCRService.DuLieuOCR;
import quanlykho.service.PhieuNhapService;
import quanlykho.util.NhapLieu;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Menu: Tính năng 1 - Nhập hàng từ nhà cung cấp
 * Người phụ trách: TV2 (chỉ người này sửa file này).
 */
public final class NhapHangMenu {

    private static final NhaCungCapDAO NHA_CUNG_CAP_DAO = new NhaCungCapDAO();
    private static final ThuKhoDAO THU_KHO_DAO = new ThuKhoDAO();
    private static final NhanVienKhoDAO NHAN_VIEN_KHO_DAO = new NhanVienKhoDAO();
    private static final SanPhamDAO SAN_PHAM_DAO = new SanPhamDAO();
    private static final PhieuNhapDAO PHIEU_NHAP_DAO = new PhieuNhapDAO();
    private static final PhieuNhapService PHIEU_NHAP_SERVICE = new PhieuNhapService(PHIEU_NHAP_DAO);
    private static final ChungTuOCRService CHUNG_TU_OCR_SERVICE = new ChungTuOCRService();

    private NhapHangMenu() {
    }

    public static void chay() {
        while (true) {
            NhapLieu.inTieuDe("Nhập hàng");
            System.out.println("1. Lập phiếu nhập");
            System.out.println("2. Xem, duyệt và tiếp nhận phiếu nhập");
            System.out.println("3. Quản lý nhà cung cấp");
            System.out.println("4. Quản lý sản phẩm");
            System.out.println("0. Quay lại");
            int chon = NhapLieu.docSoNguyen("Chọn chức năng", 0, 4);
            switch (chon) {
                case 1 -> thucHien(NhapHangMenu::lapPhieuNhap);
                case 2 -> thucHien(NhapHangMenu::xuLyPhieuNhap);
                case 3 -> quanLyNhaCungCap();
                case 4 -> quanLySanPham();
                case 0 -> { return; }
                default -> { }
            }
        }
    }

    private static void quanLyNhaCungCap() {
        while (true) {
            NhapLieu.inTieuDe("Quản lý nhà cung cấp");
            System.out.println("1. Xem danh sách");
            System.out.println("2. Thêm nhà cung cấp");
            System.out.println("3. Cập nhật nhà cung cấp");
            System.out.println("0. Quay lại");
            int chon = NhapLieu.docSoNguyen("Chọn chức năng", 0, 3);
            switch (chon) {
                case 1 -> thucHien(NhapHangMenu::inDanhSachNhaCungCap);
                case 2 -> thucHien(NhapHangMenu::themNhaCungCap);
                case 3 -> thucHien(NhapHangMenu::capNhatNhaCungCap);
                case 0 -> { return; }
                default -> { }
            }
        }
    }

    private static void quanLySanPham() {
        while (true) {
            NhapLieu.inTieuDe("Quản lý sản phẩm");
            System.out.println("1. Xem danh sách");
            System.out.println("2. Thêm sản phẩm");
            System.out.println("3. Cập nhật sản phẩm");
            System.out.println("4. Kiểm tra dưới mức tồn tối thiểu");
            System.out.println("0. Quay lại");
            int chon = NhapLieu.docSoNguyen("Chọn chức năng", 0, 4);
            switch (chon) {
                case 1 -> thucHien(NhapHangMenu::inDanhSachSanPham);
                case 2 -> thucHien(NhapHangMenu::themSanPham);
                case 3 -> thucHien(NhapHangMenu::capNhatSanPham);
                case 4 -> thucHien(NhapHangMenu::kiemTraTonToiThieu);
                case 0 -> { return; }
                default -> { }
            }
        }
    }

    private static void lapPhieuNhap() throws SQLException {
        String maChungTuNhap = NhapLieu.docChuoi("Mã chứng từ OCR đã xác nhận (Enter nếu nhập tay)");
        String maChungTu = null;
        DuLieuOCR duLieuOCR = null;

        if (!maChungTuNhap.isBlank()) {
            maChungTu = maChungTuNhap.trim();
            ChungTuOCR chungTu = CHUNG_TU_OCR_SERVICE.timTheoMa(maChungTu);
            if (chungTu == null) {
                NhapLieu.inLoi("Không tìm thấy chứng từ OCR mã " + maChungTu + ".");
                return;
            }
            if (!ChungTuOCR.DA_XAC_NHAN.equals(chungTu.getTrangThai())) {
                NhapLieu.inLoi("Chỉ dùng được chứng từ ở trạng thái 'Đã xác nhận' (hiện tại: "
                        + chungTu.getTrangThai() + ").");
                return;
            }
            duLieuOCR = CHUNG_TU_OCR_SERVICE.phanTichNoiDung(chungTu.getNoiDungNhanDang());
            System.out.println("----- Nội dung chứng từ " + maChungTu + " -----");
            System.out.println(chungTu.getNoiDungNhanDang());
            System.out.println("------------------------------------------");
            for (String cb : duLieuOCR.canhBao()) {
                NhapLieu.inLoi(cb);
            }
        }

        inDanhSachNhaCungCap();
        String maNhaCungCap = null;
        if (duLieuOCR != null && duLieuOCR.maNhaCungCap() != null && !duLieuOCR.maNhaCungCap().isBlank()) {
            Optional<NhaCungCap> nccOcr = NHA_CUNG_CAP_DAO.timTheoMa(duLieuOCR.maNhaCungCap());
            if (nccOcr.isPresent()) {
                System.out.println("Nhà cung cấp từ OCR: " + nccOcr.get().getMaNhaCungCap()
                        + " - " + nccOcr.get().getTenNhaCungCap());
                String nccNhap = NhapLieu.docChuoi("Mã nhà cung cấp (Enter để giữ " + nccOcr.get().getMaNhaCungCap() + ")");
                maNhaCungCap = nccNhap.isBlank() ? nccOcr.get().getMaNhaCungCap() : nccNhap;
            } else {
                NhapLieu.inLoi("Mã nhà cung cấp từ OCR (" + duLieuOCR.maNhaCungCap() + ") chưa có trong hệ thống.");
            }
        }
        if (maNhaCungCap == null) {
            maNhaCungCap = NhapLieu.docChuoiKhongRong("Mã nhà cung cấp");
        }
        if (NHA_CUNG_CAP_DAO.timTheoMa(maNhaCungCap).isEmpty()) {
            NhapLieu.inLoi("Không tìm thấy nhà cung cấp.");
            return;
        }

        inDanhSachSanPham();
        String maPhieuNhap = NhapLieu.docChuoiKhongRong("Mã phiếu nhập");
        String maNhanVienLap = NhapLieu.docChuoiKhongRong("Mã nhân viên lập phiếu");
        PhieuNhap phieuNhap = new PhieuNhap(maPhieuNhap, LocalDate.now(), maNhaCungCap, maNhanVienLap,
                maChungTu, PhieuNhap.CHO_DUYET);

        if (duLieuOCR != null && !duLieuOCR.danhSachHang().isEmpty()
                && NhapLieu.xacNhan("Tự động điền các dòng hàng từ chứng từ OCR để kiểm tra")) {
            for (DongOCR dong : duLieuOCR.danhSachHang()) {
                Optional<SanPham> sanPham = SAN_PHAM_DAO.timTheoMa(dong.maSanPham());
                if (sanPham.isEmpty()) {
                    NhapLieu.inLoi("Sản phẩm mã " + dong.maSanPham() + " chưa tồn tại trong hệ thống, bỏ qua dòng này.");
                    continue;
                }
                System.out.printf("Dòng OCR: %s - %s | SL: %d | Đơn giá: %.2f | HSD: %s%n",
                        dong.maSanPham(), sanPham.get().getTenSanPham(),
                        dong.soLuong(), dong.donGia(), dong.hanSuDung());
                int soLuong = dong.soLuong();
                double donGia = dong.donGia();
                LocalDate hanSuDung = dong.hanSuDung();
                if (NhapLieu.xacNhan("Chỉnh sửa thông tin dòng hàng này trước khi lưu")) {
                    soLuong = NhapLieu.docSoNguyen("Số lượng nhập", 1, Integer.MAX_VALUE);
                    donGia = docDonGia();
                    hanSuDung = NhapLieu.docNgay("Hạn sử dụng");
                }
                String maChiTiet = NhapLieu.docChuoiKhongRong("Mã chi tiết phiếu nhập cho " + dong.maSanPham());
                phieuNhap.themChiTiet(
                        new ChiTietPhieuNhap(maChiTiet, maPhieuNhap, dong.maSanPham(), soLuong, donGia, hanSuDung));
            }
            if (!phieuNhap.getChiTiet().isEmpty() && NhapLieu.xacNhan("Thêm dòng sản phẩm khác ngoài chứng từ")) {
                nhapCacDongThuCong(phieuNhap, maPhieuNhap);
            }
        }

        if (phieuNhap.getChiTiet().isEmpty()) {
            nhapCacDongThuCong(phieuNhap, maPhieuNhap);
        }

        PHIEU_NHAP_SERVICE.taoPhieuNhap(phieuNhap);
        NhapLieu.inThanhCong("Đã lập phiếu nhập " + maPhieuNhap + " ở trạng thái " + PhieuNhap.CHO_DUYET + ".");
    }

    private static void nhapCacDongThuCong(PhieuNhap phieuNhap, String maPhieuNhap) throws SQLException {
        do {
            String maSanPham = NhapLieu.docChuoiKhongRong("Mã sản phẩm");
            Optional<SanPham> sanPham = SAN_PHAM_DAO.timTheoMa(maSanPham);
            if (sanPham.isEmpty()) {
                NhapLieu.inLoi("Không tìm thấy sản phẩm mã " + maSanPham + ".");
                continue;
            }
            int soLuong = NhapLieu.docSoNguyen("Số lượng nhập", 1, Integer.MAX_VALUE);
            double donGia = docDonGia();
            LocalDate hanSuDung = NhapLieu.docNgay("Hạn sử dụng");
            String maChiTiet = NhapLieu.docChuoiKhongRong("Mã chi tiết phiếu nhập");
            phieuNhap.themChiTiet(
                    new ChiTietPhieuNhap(maChiTiet, maPhieuNhap, maSanPham, soLuong, donGia, hanSuDung));
        } while (NhapLieu.xacNhan("Thêm dòng sản phẩm khác"));
    }

    private static double docDonGia() {
        while (true) {
            double donGia = NhapLieu.docSoThuc("Đơn giá nhập", 0);
            if (Double.isFinite(donGia)) {
                return donGia;
            }
            NhapLieu.inLoi("Đơn giá phải là số hữu hạn.");
        }
    }

    private static void xuLyPhieuNhap() throws SQLException {
        List<PhieuNhap> danhSach = PHIEU_NHAP_DAO.layDanhSach();
        if (danhSach.isEmpty()) {
            System.out.println("Chưa có phiếu nhập.");
            return;
        }
        for (PhieuNhap phieu : danhSach) {
            System.out.printf("%s | %s | NCC: %s | NV lập: %s | %s%n",
                    phieu.getMaPhieuNhap(), phieu.getNgayNhap(), phieu.getMaNhaCungCap(),
                    phieu.getMaNhanVienLap(), phieu.getTrangThai());
        }
        String maPhieuNhap = NhapLieu.docChuoi("Mã phiếu (Enter để quay lại)");
        if (maPhieuNhap.isBlank()) {
            return;
        }
        Optional<PhieuNhap> ketQua = PHIEU_NHAP_DAO.timTheoMa(maPhieuNhap);
        if (ketQua.isEmpty()) {
            NhapLieu.inLoi("Không tìm thấy phiếu nhập.");
            return;
        }
        PhieuNhap phieu = ketQua.get();
        System.out.println("Phiếu " + phieu.getMaPhieuNhap() + " - " + phieu.getTrangThai());
        for (ChiTietPhieuNhap dong : phieu.getChiTiet()) {
            System.out.printf("  SP %s | SL %d | Đơn giá %.2f | HSD %s%n",
                    dong.getMaSanPham(), dong.getSoLuongNhap(), dong.getDonGiaNhap(), dong.getHanSuDung());
        }
        if (PhieuNhap.CHO_DUYET.equals(phieu.getTrangThai())) {
            if (NhapLieu.xacNhan("Thủ kho duyệt phiếu này")) {
                String maThuKho = NhapLieu.docChuoiKhongRong("Mã thủ kho");
                ThuKho thuKho = THU_KHO_DAO.timTheoMa(maThuKho);
                if (thuKho == null) {
                    throw new IllegalStateException("Không tìm thấy thủ kho mã " + maThuKho + ".");
                }
                PHIEU_NHAP_SERVICE.duyetPhieuNhap(maPhieuNhap);
                thuKho.duyetPhieuNhap(phieu);
                NhapLieu.inThanhCong("Phiếu đã được duyệt.");
            }
        } else if (PhieuNhap.DA_DUYET.equals(phieu.getTrangThai())) {
            if (NhapLieu.xacNhan("Xác nhận nhân viên kho đã tiếp nhận đủ hàng")) {
                String maNhanVien = NhapLieu.docChuoiKhongRong("Mã nhân viên kho");
                NhanVienKho nhanVienKho = NHAN_VIEN_KHO_DAO.timTheoMa(maNhanVien);
                if (nhanVienKho == null) {
                    throw new IllegalStateException("Không tìm thấy nhân viên kho mã " + maNhanVien + ".");
                }
                PHIEU_NHAP_SERVICE.tiepNhanHang(maPhieuNhap);
                nhanVienKho.tiepNhanHang(phieu);
                NhapLieu.inThanhCong("Đã nhập kho và cập nhật tồn kho.");
            }
        } else {
            System.out.println("Phiếu đã hoàn tất, không thể xử lý thêm.");
        }
    }

    private static void inDanhSachNhaCungCap() throws SQLException {
        List<NhaCungCap> danhSach = NHA_CUNG_CAP_DAO.layDanhSach();
        if (danhSach.isEmpty()) {
            System.out.println("Chưa có nhà cung cấp.");
            return;
        }
        for (NhaCungCap nhaCungCap : danhSach) {
            System.out.printf("%s | %s | %s | %s%n", nhaCungCap.getMaNhaCungCap(),
                    nhaCungCap.getTenNhaCungCap(), nhaCungCap.getSoDienThoai(), nhaCungCap.getEmail());
        }
    }

    private static void themNhaCungCap() throws SQLException {
        NhaCungCap nhaCungCap = new NhaCungCap(
                NhapLieu.docChuoiKhongRong("Mã nhà cung cấp"),
                NhapLieu.docChuoiKhongRong("Tên nhà cung cấp"),
                NhapLieu.docChuoi("Số điện thoại"),
                NhapLieu.docChuoi("Email"),
                NhapLieu.docChuoiKhongRong("Địa chỉ"));
        String ma = NHA_CUNG_CAP_DAO.them(nhaCungCap);
        NhapLieu.inThanhCong("Đã thêm nhà cung cấp mã " + ma + ".");
    }

    private static void capNhatNhaCungCap() throws SQLException {
        String ma = NhapLieu.docChuoiKhongRong("Mã nhà cung cấp");
        Optional<NhaCungCap> ketQua = NHA_CUNG_CAP_DAO.timTheoMa(ma);
        if (ketQua.isEmpty()) {
            NhapLieu.inLoi("Không tìm thấy nhà cung cấp.");
            return;
        }
        NhaCungCap nhaCungCap = ketQua.get();
        nhaCungCap.capNhatThongTin(
                NhapLieu.docChuoiKhongRong("Tên nhà cung cấp"),
                NhapLieu.docChuoi("Số điện thoại"),
                NhapLieu.docChuoi("Email"),
                NhapLieu.docChuoiKhongRong("Địa chỉ"));
        if (!NHA_CUNG_CAP_DAO.capNhat(nhaCungCap)) {
            NhapLieu.inLoi("Không cập nhật được nhà cung cấp.");
            return;
        }
        NhapLieu.inThanhCong("Đã cập nhật nhà cung cấp.");
    }

    private static void inDanhSachSanPham() throws SQLException {
        List<SanPham> danhSach = SAN_PHAM_DAO.layDanhSach();
        if (danhSach.isEmpty()) {
            System.out.println("Chưa có sản phẩm.");
            return;
        }
        for (SanPham sanPham : danhSach) {
            System.out.printf("%s | %s | %s | Tồn tối thiểu: %d | Bảo quản: %s%n",
                    sanPham.getMaSanPham(), sanPham.getTenSanPham(), sanPham.getDonViTinh(),
                    sanPham.getMucTonToiThieu(), sanPham.getYeuCauBaoQuan());
        }
    }

    private static void themSanPham() throws SQLException {
        SanPham sanPham = new SanPham(NhapLieu.docChuoiKhongRong("Mã sản phẩm"),
                NhapLieu.docChuoiKhongRong("Tên sản phẩm"),
                NhapLieu.docChuoiKhongRong("Đơn vị tính"),
                NhapLieu.docSoNguyen("Mức tồn tối thiểu", 0, Integer.MAX_VALUE),
                NhapLieu.docChuoiKhongRong("Yêu cầu bảo quản"));
        String ma = SAN_PHAM_DAO.them(sanPham);
        NhapLieu.inThanhCong("Đã thêm sản phẩm mã " + ma + ".");
    }

    private static void capNhatSanPham() throws SQLException {
        String ma = NhapLieu.docChuoiKhongRong("Mã sản phẩm");
        Optional<SanPham> ketQua = SAN_PHAM_DAO.timTheoMa(ma);
        if (ketQua.isEmpty()) {
            NhapLieu.inLoi("Không tìm thấy sản phẩm.");
            return;
        }
        SanPham sanPham = ketQua.get();
        sanPham.capNhatThongTin(
                NhapLieu.docChuoiKhongRong("Tên sản phẩm"),
                NhapLieu.docChuoiKhongRong("Đơn vị tính"),
                NhapLieu.docSoNguyen("Mức tồn tối thiểu", 0, Integer.MAX_VALUE),
                NhapLieu.docChuoiKhongRong("Yêu cầu bảo quản"));
        if (!SAN_PHAM_DAO.capNhat(sanPham)) {
            NhapLieu.inLoi("Không cập nhật được sản phẩm.");
            return;
        }
        NhapLieu.inThanhCong("Đã cập nhật sản phẩm.");
    }

    private static void kiemTraTonToiThieu() throws SQLException {
        String ma = NhapLieu.docChuoiKhongRong("Mã sản phẩm");
        if (SAN_PHAM_DAO.kiemTraTonToiThieu(ma)) {
            NhapLieu.inLoi("Sản phẩm đang dưới mức tồn tối thiểu.");
        } else {
            NhapLieu.inThanhCong("Sản phẩm không dưới mức tồn tối thiểu.");
        }
    }

    private static void thucHien(ThaoTac thaoTac) {
        try {
            thaoTac.chay();
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            NhapLieu.inLoi(e.getMessage());
        } finally {
            NhapLieu.tamDung();
        }
    }

    @FunctionalInterface
    private interface ThaoTac {
        void chay() throws SQLException;
    }
}