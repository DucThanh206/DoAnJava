package quanlykho.ui;

import quanlykho.dao.KhoDAO;
import quanlykho.dao.TonKhoDAO;
import quanlykho.dao.ViTriKeDAO;
import quanlykho.model.NhanVienKho;
import quanlykho.model.TonKho;
import quanlykho.model.ViTriKe;
import quanlykho.util.NhapLieu;

import java.util.List;

public final class LenKeMenu {

    private LenKeMenu() {
    }

    public static void chay() {
        NhapLieu.inTieuDe("Tính năng 3: Đưa hàng lên kệ");

        TonKhoDAO tonKhoDAO = new TonKhoDAO();
        KhoDAO khoDAO = new KhoDAO();
        ViTriKeDAO viTriKeDAO = new ViTriKeDAO();

        // 1. Lấy danh sách tồn kho chưa xếp kệ
        List<TonKho> dsTonKho = tonKhoDAO.layTonKhoChuaXepKe();
        if (dsTonKho.isEmpty()) {
            System.out.println("Không có lô hàng nào đang chờ xếp lên kệ.");
            NhapLieu.tamDung();
            return;
        }

        System.out.println("Danh sách hàng chờ lên kệ:");
        for (TonKho tk : dsTonKho) {
            System.out.printf("- Mã tồn kho: %s | Mã SP: %s | SL: %d%n",
                    tk.getMaTonKho(), tk.getMaSanPham(), tk.getSoLuong());
        }

        String maTonKho = NhapLieu.docChuoiKhongRong("Nhập mã tồn kho cần xếp");
        TonKho tkChon = null;
        for (TonKho tk : dsTonKho) {
            if (tk.getMaTonKho().equalsIgnoreCase(maTonKho)) {
                tkChon = tk;
                break;
            }
        }

        if (tkChon == null) {
            NhapLieu.inLoi("Mã tồn kho không hợp lệ hoặc đã được xếp kệ.");
            NhapLieu.tamDung();
            return;
        }

        // Lấy yêu cầu bảo quản của sản phẩm
        String yeuCauBQ = tonKhoDAO.layYeuCauBaoQuan(tkChon.getMaSanPham());
        if (yeuCauBQ == null) yeuCauBQ = "";

        // 2. Nhập mã kho và lấy danh sách vị trí
        String maKho = NhapLieu.docChuoiKhongRong("Nhập mã kho muốn xếp (VD: KHO01)");
        List<ViTriKe> dsViTri = khoDAO.layDanhSachViTri(maKho);

        if (dsViTri.isEmpty()) {
            NhapLieu.inLoi("Không tìm thấy vị trí kệ nào thuộc kho " + maKho);
            NhapLieu.tamDung();
            return;
        }

        System.out.println("Các vị trí kệ PHÙ HỢP bảo quản (" + yeuCauBQ + "):");
        boolean coKePhuHop = false;

        for (ViTriKe v : dsViTri) {
            boolean trangThaiHopLe = "Trống".equalsIgnoreCase(v.getTrangThai())
                    || "Có hàng".equalsIgnoreCase(v.getTrangThai());
            if (trangThaiHopLe
                    && viTriKeDAO.kiemTraPhuHopBaoQuan(v.getMaViTri(), yeuCauBQ)) {
                System.out.printf("- Mã vị trí: %s | Dãy: %s | Tầng: %d | Trạng thái: %s%n",
                        v.getMaViTri(), v.getDayKe(), v.getTang(), v.getTrangThai());
                coKePhuHop = true;
            }
        }

        if (!coKePhuHop) {
            NhapLieu.inLoi("Không có vị trí kệ nào phù hợp với yêu cầu bảo quản của sản phẩm.");
            NhapLieu.tamDung();
            return;
        }

        // 3. Chọn vị trí kệ
        String maViTri = NhapLieu.docChuoiKhongRong("Chọn mã vị trí kệ");
        ViTriKe keChon = null;
        for (ViTriKe v : dsViTri) {
            if (v.getMaViTri().equalsIgnoreCase(maViTri)) {
                keChon = v;
                break;
            }
        }

        if (keChon == null) {
            NhapLieu.inLoi("Mã vị trí không hợp lệ.");
            NhapLieu.tamDung();
            return;
        }

        // 4. Kiểm tra lại lần cuối (Kịch bản 3)
        if (!"Trống".equalsIgnoreCase(keChon.getTrangThai())
                && !"Có hàng".equalsIgnoreCase(keChon.getTrangThai())) {
            NhapLieu.inLoi("Trạng thái vị trí kệ không hợp lệ!");
            NhapLieu.tamDung();
            return;
        }

        if (!viTriKeDAO.kiemTraPhuHopBaoQuan(keChon.getMaViTri(), yeuCauBQ)) {
            NhapLieu.inLoi("Vị trí kệ này KHÔNG phù hợp với điều kiện bảo quản của sản phẩm!");
            NhapLieu.tamDung();
            return;
        }

        // 5. Thực hiện sắp xếp
        NhanVienKho nvk = new NhanVienKho();
        boolean kq = nvk.sapXepHang(tkChon, keChon);

        if (kq) {
            NhapLieu.inThanhCong("Xếp hàng lên kệ THÀNH CÔNG! Trạng thái kệ đã cập nhật thành 'Có hàng'.");
        } else {
            NhapLieu.inLoi("Có lỗi xảy ra khi cập nhật CSDL.");
        }

        NhapLieu.tamDung();
    }
}