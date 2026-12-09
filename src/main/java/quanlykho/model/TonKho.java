package quanlykho.model;

import java.util.Date;

public class TonKho {
    private String maTonKho;
    private String maSanPham;
    private String maViTri;
    private int soLuong;
    private Date hanSuDung;

    public TonKho() {}

    public TonKho(String maTonKho, String maSanPham, String maViTri, int soLuong, Date hanSuDung) {
        this.maTonKho = maTonKho;
        this.maSanPham = maSanPham;
        this.maViTri = maViTri;
        this.soLuong = soLuong;
        this.hanSuDung = hanSuDung;
    }

    public String getMaTonKho() { return maTonKho; }
    public void setMaTonKho(String maTonKho) { this.maTonKho = maTonKho; }

    public String getMaSanPham() { return maSanPham; }
    public void setMaSanPham(String maSanPham) { this.maSanPham = maSanPham; }

    public String getMaViTri() { return maViTri; }
    public void setMaViTri(String maViTri) { this.maViTri = maViTri; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public Date getHanSuDung() { return hanSuDung; }
    public void setHanSuDung(Date hanSuDung) { this.hanSuDung = hanSuDung; }

    // Hàm kiểm tra hạn sử dụng (theo yêu cầu phân công)
    public boolean kiemTraHanSuDung() {
        if (this.hanSuDung == null) {
            return false; // Không có hạn thì coi như không hết hạn
        }
        java.util.Date today = new java.util.Date();
        return this.hanSuDung.before(today); // Trả về true nếu đã hết hạn
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> origin/tv3-len-ke
