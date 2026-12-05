package quanlykho.model;

public class SanPham {

    private String maSanPham;
    private String tenSanPham;
    private String donViTinh;
    private int mucTonToiThieu;
    private String yeuCauBaoQuan;

    public SanPham(String maSanPham, String tenSanPham, String donViTinh,
                   int mucTonToiThieu, String yeuCauBaoQuan) {
        this.maSanPham = maSanPham;
        this.tenSanPham = tenSanPham;
        this.donViTinh = donViTinh;
        this.mucTonToiThieu = mucTonToiThieu;
        this.yeuCauBaoQuan = yeuCauBaoQuan;
    }

    public boolean kiemTraThongTinHopLe() {
        return tenSanPham != null && !tenSanPham.isBlank()
                && donViTinh != null && !donViTinh.isBlank()
                && mucTonToiThieu >= 0
                && yeuCauBaoQuan != null && !yeuCauBaoQuan.isBlank();
    }

    public void capNhatThongTin(String tenMoi, String donViTinhMoi, int mucTonToiThieuMoi,
                                String yeuCauBaoQuanMoi) {
        SanPham capNhat = new SanPham(maSanPham, tenMoi, donViTinhMoi,
                mucTonToiThieuMoi, yeuCauBaoQuanMoi);
        if (!capNhat.kiemTraThongTinHopLe()) {
            throw new IllegalArgumentException("Thông tin sản phẩm không hợp lệ.");
        }
        tenSanPham = tenMoi.trim();
        donViTinh = donViTinhMoi.trim();
        mucTonToiThieu = mucTonToiThieuMoi;
        yeuCauBaoQuan = yeuCauBaoQuanMoi.trim();
    }

    public boolean kiemTraTonToiThieu(long tongSoLuongTon) {
        return tongSoLuongTon < mucTonToiThieu;
    }

    public String getMaSanPham() { return maSanPham; }
    public void setMaSanPham(String maSanPham) { this.maSanPham = maSanPham; }
    public String getTenSanPham() { return tenSanPham; }
    public String getDonViTinh() { return donViTinh; }
    public int getMucTonToiThieu() { return mucTonToiThieu; }
    public String getYeuCauBaoQuan() { return yeuCauBaoQuan; }
}
