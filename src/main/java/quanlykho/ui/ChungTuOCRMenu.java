package quanlykho.ui;

import quanlykho.model.ChungTuOCR;
import quanlykho.service.ChungTuOCRService;
import quanlykho.util.NhapLieu;

import java.nio.file.Path;
import java.util.List;

/** Menu tính năng 2: đọc, kiểm tra và xác nhận chứng từ OCR mô phỏng. */
public final class ChungTuOCRMenu {
    private ChungTuOCRMenu() {}

    public static void chay() {
        ChungTuOCRService service = new ChungTuOCRService();
        while (true) {
            NhapLieu.inTieuDe("AI-OCR đọc chứng từ (mô phỏng CSV)");
            System.out.println("1. Đọc chứng từ từ file CSV");
            System.out.println("2. Xem danh sách chứng từ");
            System.out.println("3. Xem nội dung một chứng từ");
            System.out.println("4. Chỉnh sửa nội dung nhận dạng");
            System.out.println("5. Xác nhận nội dung chứng từ");
            System.out.println("0. Quay lại menu chính");
            int chon = NhapLieu.docSoNguyen("Chọn chức năng", 0, 5);
            try {
                switch (chon) {
                    case 1 -> doc(service);
                    case 2 -> hienThiDanhSach(service.layDanhSach());
                    case 3 -> xem(service);
                    case 4 -> sua(service);
                    case 5 -> xacNhan(service);
                    case 0 -> { return; }
                }
            } catch (Exception e) {
                NhapLieu.inLoi(e.getMessage() == null ? "Có lỗi khi xử lý chứng từ." : e.getMessage());
            }
            NhapLieu.tamDung();
        }
    }

    private static void doc(ChungTuOCRService service) throws Exception {
        String macDinh = "data/chung_tu_mau.csv";
        String duongDan = NhapLieu.docChuoi("Đường dẫn file CSV (Enter dùng " + macDinh + ")");
        if (duongDan.isBlank()) duongDan = macDinh;
        ChungTuOCR ct = service.docChungTu(Path.of(duongDan));
        NhapLieu.inThanhCong("Đã đọc và lưu chứng từ. Mã chứng từ: " + ct.getMaChungTu());
        hienThi(ct);
    }

    private static void hienThiDanhSach(List<ChungTuOCR> ds) {
        if (ds.isEmpty()) { System.out.println("Chưa có chứng từ OCR."); return; }
        System.out.printf("%-22s %-28s %-22s %-20s%n", "Mã chứng từ", "Tên file", "Ngày tải lên", "Trạng thái");
        for (ChungTuOCR ct : ds) {
            System.out.printf("%-22s %-28s %-22s %-20s%n", ct.getMaChungTu(), ct.getTenFileAnh(),
                    ct.getNgayTaiLen(), ct.getTrangThai());
        }
    }

    private static void xem(ChungTuOCRService service) throws Exception {
        String ma = NhapLieu.docChuoiKhongRong("Nhập mã chứng từ");
        ChungTuOCR ct = service.timTheoMa(ma);
        if (ct == null) { NhapLieu.inLoi("Không tìm thấy chứng từ."); return; }
        hienThi(ct);
    }

    private static void sua(ChungTuOCRService service) throws Exception {
        String ma = NhapLieu.docChuoiKhongRong("Nhập mã chứng từ cần sửa");
        ChungTuOCR ct = service.timTheoMa(ma);
        if (ct == null) { NhapLieu.inLoi("Không tìm thấy chứng từ."); return; }
        if (!ChungTuOCR.CHO_XAC_NHAN.equals(ct.getTrangThai())) {
            NhapLieu.inLoi("Chỉ được sửa chứng từ đang Chờ xác nhận."); return;
        }
        hienThi(ct);
        System.out.println("Nhập nội dung mới trên một dòng. Có thể dùng dấu | để phân tách các trường.");
        String noiDung = NhapLieu.docChuoiKhongRong("Nội dung nhận dạng mới");
        if (service.capNhatNoiDung(ma, noiDung)) NhapLieu.inThanhCong("Đã cập nhật nội dung.");
        else NhapLieu.inLoi("Không cập nhật được (có thể chứng từ đã được xác nhận).");
    }

    private static void xacNhan(ChungTuOCRService service) throws Exception {
        String ma = NhapLieu.docChuoiKhongRong("Nhập mã chứng từ cần xác nhận");
        ChungTuOCR ct = service.timTheoMa(ma);
        if (ct == null) { NhapLieu.inLoi("Không tìm thấy chứng từ."); return; }
        hienThi(ct);
        if (!ChungTuOCR.CHO_XAC_NHAN.equals(ct.getTrangThai())) {
            NhapLieu.inLoi("Chứng từ này đã được xác nhận hoặc không ở trạng thái chờ."); return;
        }
        if (!NhapLieu.xacNhan("Bạn đã kiểm tra và xác nhận nội dung này?")) return;
        if (service.xacNhanNoiDung(ma)) NhapLieu.inThanhCong("Xác nhận thành công. Trạng thái: Đã xác nhận.");
        else NhapLieu.inLoi("Không cập nhật được trạng thái chứng từ.");
    }

    private static void hienThi(ChungTuOCR ct) {
        System.out.println("Mã chứng từ: " + ct.getMaChungTu());
        System.out.println("Tên file: " + ct.getTenFileAnh());
        System.out.println("Ngày tải lên: " + ct.getNgayTaiLen());
        System.out.println("Trạng thái: " + ct.getTrangThai());
        System.out.println("----- Nội dung nhận dạng -----");
        System.out.println(ct.getNoiDungNhanDang());
        System.out.println("------------------------------");
    }
}
