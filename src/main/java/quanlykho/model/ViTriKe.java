package quanlykho.model;

import quanlykho.dao.TonKhoDAO;
import quanlykho.dao.ViTriKeDAO;

import java.text.Normalizer;
import java.util.Locale;

public class ViTriKe {
    private String maViTri;
    private String maKho;
    private String dayKe;
    private int tang;
    private String loaiBaoQuan;
    private String trangThai;

    public ViTriKe() {}

    public ViTriKe(String maViTri, String maKho, String dayKe, int tang, String loaiBaoQuan, String trangThai) {
        this.maViTri = maViTri;
        this.maKho = maKho;
        this.dayKe = dayKe;
        this.tang = tang;
        this.loaiBaoQuan = loaiBaoQuan;
        this.trangThai = trangThai;
    }

    /**
     * Cập nhật trạng thái Trống hoặc Có hàng; chỉ chuyển sang Trống khi không còn
     * hàng nào có số lượng > 0 tại vị trí đó (Bài 2c).
     */
    public boolean capNhatTrangThai() {
        int soLuongConLai = new TonKhoDAO().demHangTaiViTri(this.maViTri);
        String trangThaiMoi = soLuongConLai > 0 ? "Có hàng" : "Trống";
        this.trangThai = trangThaiMoi;
        return new ViTriKeDAO().capNhatTrangThai(this.maViTri, trangThaiMoi);
    }

    /** Kiểm tra loại bảo quản của vị trí có phù hợp với yêu cầu của sản phẩm (Bài 2c). */
    public boolean kiemTraPhuHopBaoQuan(SanPham sanPham) {
        if (sanPham == null) {
            return false;
        }
        return cungLoaiBaoQuan(sanPham.getYeuCauBaoQuan(), this.loaiBaoQuan);
    }

    /** Chuẩn hóa điều kiện bảo quản về 3 nhóm chuẩn: Thường / Mát / Lạnh. */
    public static boolean cungLoaiBaoQuan(String yeuCau, String loaiKe) {
        String a = nhomBaoQuan(yeuCau);
        String b = nhomBaoQuan(loaiKe);
        return a != null && a.equals(b);
    }

    private static String nhomBaoQuan(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String s = Normalizer.normalize(text.toLowerCase(Locale.ROOT).replace('đ', 'd'), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        if (s.contains("lanh") || s.contains("dong") || s.contains("-18")) {
            return "LANH";
        }
        if (s.contains("kho rao") || s.contains("thoang mat") || s.contains("tranh anh sang")
                || s.contains("thuong") || s.contains("nhiet do thuong")) {
            return "THUONG";
        }
        if (s.contains("mat") || s.contains("2-8") || s.contains("cool")) {
            return "MAT";
        }
        return s.trim();
    }

    public String getMaViTri() { return maViTri; }
    public void setMaViTri(String maViTri) { this.maViTri = maViTri; }

    public String getMaKho() { return maKho; }
    public void setMaKho(String maKho) { this.maKho = maKho; }

    public String getDayKe() { return dayKe; }
    public void setDayKe(String dayKe) { this.dayKe = dayKe; }

    public int getTang() { return tang; }
    public void setTang(int tang) { this.tang = tang; }

    public String getLoaiBaoQuan() { return loaiBaoQuan; }
    public void setLoaiBaoQuan(String loaiBaoQuan) { this.loaiBaoQuan = loaiBaoQuan; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}