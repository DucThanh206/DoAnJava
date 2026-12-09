package quanlykho.ui;

import quanlykho.dao.BaoQuanDAO;
import quanlykho.dao.KhoDAO;
import quanlykho.model.Kho;
import quanlykho.model.ViTriKe;
import quanlykho.service.BaoQuanService;
import quanlykho.util.NhapLieu;

import java.util.List;

/** Menu tính năng 4: theo dõi hạn sử dụng, tồn tối thiểu và điều kiện bảo quản. */
public final class BaoQuanMenu {
    private BaoQuanMenu() {}

    public static void chay() {
        BaoQuanService service = new BaoQuanService();
        while (true) {
            NhapLieu.inTieuDe("Theo dõi và bảo quản hàng hóa");
            System.out.println("1. Xem danh sách kho");
            System.out.println("2. Lập báo cáo cảnh báo bảo quản cho một kho");
            System.out.println("3. Di chuyển lô hàng sai điều kiện bảo quản");
            System.out.println("0. Quay lại menu chính");
            int chon = NhapLieu.docSoNguyen("Chọn chức năng", 0, 3);
            try {
                switch (chon) {
                    case 1 -> hienThiKho(service.layDanhSachKho());
                    case 2 -> baoCao(service);
                    case 3 -> diChuyen(service);
                    case 0 -> { return; }
                }
            } catch (Exception e) {
                NhapLieu.inLoi(e.getMessage() == null ? "Có lỗi khi xử lý bảo quản." : e.getMessage());
            }
            NhapLieu.tamDung();
        }
    }

    private static void hienThiKho(List<Kho> ds) {
        if (ds.isEmpty()) { System.out.println("Chưa có kho trong hệ thống."); return; }
        for (Kho kho : ds) System.out.printf("%s | %s | %s%n", kho.getMaKho(), kho.getTenKho(), kho.getDiaChi());
    }

    private static String chonKho(BaoQuanService service) throws Exception {
        List<Kho> ds = service.layDanhSachKho();
        if (ds.isEmpty()) { NhapLieu.inLoi("Không có kho để theo dõi."); return null; }
        hienThiKho(ds);
        String maKho = NhapLieu.docChuoiKhongRong("Nhập mã kho");
        for (Kho kho : ds) if (kho.getMaKho().equalsIgnoreCase(maKho)) return kho.getMaKho();
        NhapLieu.inLoi("Mã kho không tồn tại.");
        return null;
    }

    private static void baoCao(BaoQuanService service) throws Exception {
        String maKho = chonKho(service);
        if (maKho == null) return;
        BaoQuanService.BaoCao bc = service.taoBaoCao(maKho);
        inMuc("HÀNG SẮP HẾT HẠN (trong 30 ngày)", bc.sapHetHan());
        inMuc("HÀNG ĐÃ HẾT HẠN", bc.daHetHan());
        inMuc("SẢN PHẨM DƯỚI MỨC TỒN TỐI THIỂU", bc.duoiMucToiThieu());
        inMuc("HÀNG SAI ĐIỀU KIỆN BẢO QUẢN", bc.saiBaoQuan());
        int tong = bc.sapHetHan().size() + bc.daHetHan().size()
                + bc.duoiMucToiThieu().size() + bc.saiBaoQuan().size();
        System.out.println("Tổng số dòng cảnh báo: " + tong);
    }

    private static void inMuc(String tieuDe, List<String> ds) {
        System.out.println("\n--- " + tieuDe + " ---");
        if (ds.isEmpty()) { System.out.println("Không có cảnh báo."); return; }
        for (int i = 0; i < ds.size(); i++) System.out.println((i + 1) + ". " + ds.get(i));
    }

    private static void diChuyen(BaoQuanService service) throws Exception {
        String maKho = chonKho(service);
        if (maKho == null) return;
        List<BaoQuanDAO.TonKhoBaoQuan> dsTon = service.layTonKhoTheoKho(maKho);
        boolean coSai = false;
        System.out.println("Các lô hàng sai điều kiện bảo quản:");
        for (BaoQuanDAO.TonKhoBaoQuan tk : dsTon) {
            if (!BaoQuanService.cungLoaiBaoQuan(tk.yeuCauBaoQuan(), tk.loaiBaoQuan())) {
                System.out.printf("%s | %s | Kệ %s | Yêu cầu: %s | Kệ: %s%n",
                        tk.maTonKho(), tk.tenSanPham(), tk.maViTri(), tk.yeuCauBaoQuan(), tk.loaiBaoQuan());
                coSai = true;
            }
        }
        if (!coSai) { System.out.println("Không có lô hàng sai bảo quản trong kho này."); return; }

        String maTon = NhapLieu.docChuoiKhongRong("Nhập mã tồn kho cần di chuyển");
        BaoQuanDAO.TonKhoBaoQuan tonChon = null;
        for (BaoQuanDAO.TonKhoBaoQuan tk : dsTon) {
            if (tk.maTonKho().equalsIgnoreCase(maTon)
                    && !BaoQuanService.cungLoaiBaoQuan(tk.yeuCauBaoQuan(), tk.loaiBaoQuan())) {
                tonChon = tk; break;
            }
        }
        if (tonChon == null) { NhapLieu.inLoi("Mã tồn kho không hợp lệ hoặc không sai điều kiện bảo quản."); return; }

        KhoDAO khoDAO = new KhoDAO();
        List<ViTriKe> dsKe = khoDAO.layDanhSachViTri(maKho);
        System.out.println("Các kệ phù hợp:");
        boolean coKe = false;
        for (ViTriKe ke : dsKe) {
            boolean trangThaiHopLe = "Trống".equalsIgnoreCase(ke.getTrangThai())
                    || "Có hàng".equalsIgnoreCase(ke.getTrangThai());
            if (trangThaiHopLe
                    && !ke.getMaViTri().equalsIgnoreCase(tonChon.maViTri())
                    && BaoQuanService.cungLoaiBaoQuan(tonChon.yeuCauBaoQuan(), ke.getLoaiBaoQuan())) {
                System.out.printf("%s | %s | Tầng %d | %s | Trạng thái: %s%n",
                        ke.getMaViTri(), ke.getDayKe(), ke.getTang(), ke.getLoaiBaoQuan(), ke.getTrangThai());
                coKe = true;
            }
        }
        if (!coKe) { NhapLieu.inLoi("Không có kệ phù hợp trong kho đã chọn."); return; }
        String maKe = NhapLieu.docChuoiKhongRong("Nhập mã kệ mới");
        if (!NhapLieu.xacNhan("Xác nhận di chuyển " + maTon + " sang " + maKe + "?")) return;
        if (service.diChuyenHang(maKho, maTon, maKe)) NhapLieu.inThanhCong("Đã di chuyển hàng và cập nhật trạng thái kệ.");
    }
}