package quanlykho.model;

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
<<<<<<< HEAD
}
=======
}
>>>>>>> origin/tv3-len-ke
