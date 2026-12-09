package quanlykho.service;

import quanlykho.dao.BaoQuanDAO;
import quanlykho.dao.KhoDAO;
import quanlykho.dao.TonKhoDAO;
import quanlykho.model.NhanVienKho;
import quanlykho.model.SanPham;
import quanlykho.model.TonKho;
import quanlykho.model.ViTriKe;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Nghiệp vụ cảnh báo hạn sử dụng, tồn tối thiểu và điều kiện bảo quản. */
public class BaoQuanService {
    public record BaoCao(List<String> sapHetHan, List<String> daHetHan,
                         List<String> duoiMucToiThieu, List<String> saiBaoQuan) {}

    private final BaoQuanDAO baoQuanDAO;
    private final KhoDAO khoDAO;
    private final TonKhoDAO tonKhoDAO;

    public BaoQuanService() { this(new BaoQuanDAO(), new KhoDAO(), new TonKhoDAO()); }
    public BaoQuanService(BaoQuanDAO baoQuanDAO, KhoDAO khoDAO, TonKhoDAO tonKhoDAO) {
        this.baoQuanDAO = baoQuanDAO; this.khoDAO = khoDAO; this.tonKhoDAO = tonKhoDAO;
    }

    public BaoCao taoBaoCao(String maKho) throws SQLException {
        LocalDate homNay = LocalDate.now();
        List<String> sapHet = new ArrayList<>();
        List<String> hetHan = new ArrayList<>();
        List<String> saiBaoQuan = new ArrayList<>();
        for (BaoQuanDAO.TonKhoBaoQuan tk : baoQuanDAO.layTonKhoTheoKho(maKho)) {
            String moTa = moTa(tk);
            if (tk.hanSuDung() != null) {
                if (tk.hanSuDung().isBefore(homNay)) hetHan.add(moTa + " | Đã hết hạn");
                else if (!tk.hanSuDung().isAfter(homNay.plusDays(30))) sapHet.add(moTa + " | Sắp hết hạn trong 30 ngày");
            }
            if (!cungLoaiBaoQuan(tk.yeuCauBaoQuan(), tk.loaiBaoQuan())) {
                saiBaoQuan.add(moTa + " | Yêu cầu: " + tk.yeuCauBaoQuan() + " | Kệ: " + tk.loaiBaoQuan());
            }
        }
        List<String> duoiMuc = new ArrayList<>();
        for (BaoQuanDAO.SanPhamTonKho row : baoQuanDAO.laySanPhamVaTongTonTheoKho(maKho)) {
            SanPham sanPham = new SanPham(row.maSanPham(), row.tenSanPham(), row.donViTinh(),
                    row.mucTonToiThieu(), row.yeuCauBaoQuan());
            if (sanPham.kiemTraTonToiThieu(row.tongSoLuongTon())) {
                duoiMuc.add(String.format("%s - %s | Tổng tồn: %d | Mức tối thiểu: %d",
                        row.maSanPham(), row.tenSanPham(), row.tongSoLuongTon(), row.mucTonToiThieu()));
            }
        }
        return new BaoCao(sapHet, hetHan, duoiMuc, saiBaoQuan);
    }

    public List<quanlykho.model.Kho> layDanhSachKho() throws SQLException { return baoQuanDAO.layDanhSachKho(); }

    public List<BaoQuanDAO.TonKhoBaoQuan> layTonKhoTheoKho(String maKho) throws SQLException {
        return baoQuanDAO.layTonKhoTheoKho(maKho);
    }

    /** Di chuyển lô hàng sang kệ phù hợp (Trống hoặc Có hàng) cùng kho và đúng điều kiện bảo quản. */
    public boolean diChuyenHang(String maKho, String maTonKho, String maViTriMoi) throws SQLException {
        BaoQuanDAO.TonKhoBaoQuan ton = null;
        for (BaoQuanDAO.TonKhoBaoQuan item : baoQuanDAO.layTonKhoTheoKho(maKho)) {
            if (item.maTonKho().equalsIgnoreCase(maTonKho)) { ton = item; break; }
        }
        if (ton == null) throw new IllegalArgumentException("Không tìm thấy tồn kho trong kho đã chọn.");

        ViTriKe keMoi = null;
        for (ViTriKe ke : khoDAO.layDanhSachViTri(maKho)) {
            if (ke.getMaViTri().equalsIgnoreCase(maViTriMoi)) { keMoi = ke; break; }
        }
        if (keMoi == null) throw new IllegalArgumentException("Vị trí mới không thuộc kho đã chọn.");
        if (keMoi.getMaViTri().equalsIgnoreCase(ton.maViTri())) throw new IllegalArgumentException("Đây đã là vị trí hiện tại.");
        if (!"Trống".equalsIgnoreCase(keMoi.getTrangThai())
                && !"Có hàng".equalsIgnoreCase(keMoi.getTrangThai())) {
            throw new IllegalArgumentException("Trạng thái kệ đích không hợp lệ.");
        }
        if (!cungLoaiBaoQuan(ton.yeuCauBaoQuan(), keMoi.getLoaiBaoQuan())) {
            throw new IllegalArgumentException("Kệ đích không phù hợp yêu cầu bảo quản.");
        }

        TonKho model = new TonKho(ton.maTonKho(), ton.maSanPham(), ton.maViTri(), ton.soLuong(),
                ton.hanSuDung() == null ? null : java.sql.Date.valueOf(ton.hanSuDung()));
        NhanVienKho nhanVienKho = new NhanVienKho();
        if (!nhanVienKho.sapXepHang(model, keMoi)) {
            throw new SQLException("Không thể cập nhật vị trí tồn kho và trạng thái kệ.");
        }
        return true;
    }

    /** Chuẩn hóa điều kiện bảo quản về 3 nhóm Thường / Mát / Lạnh. */
    public static boolean cungLoaiBaoQuan(String yeuCau, String loaiKe) {
        return ViTriKe.cungLoaiBaoQuan(yeuCau, loaiKe);
    }

    private static String moTa(BaoQuanDAO.TonKhoBaoQuan tk) {
        return String.format("%s | %s | SL: %d | Kệ: %s | HSD: %s",
                tk.maTonKho(), tk.maSanPham() + " - " + tk.tenSanPham(), tk.soLuong(),
                tk.maViTri(), tk.hanSuDung() == null ? "Không có" : tk.hanSuDung());
    }
}