package quanlykho.model;

import quanlykho.dao.KhoDAO;

import java.util.List;

public class Kho {
    private String maKho;
    private String tenKho;
    private String diaChi;

    public Kho() {}

    public Kho(String maKho, String tenKho, String diaChi) {
        this.maKho = maKho;
        this.tenKho = tenKho;
        this.diaChi = diaChi;
    }

    /** Cập nhật tên hoặc địa chỉ kho (Bài 2c). */
    public boolean capNhatThongTin() {
        if (maKho == null || maKho.isBlank()
                || tenKho == null || tenKho.isBlank()
                || diaChi == null || diaChi.isBlank()) {
            throw new IllegalArgumentException("Mã kho, tên kho và địa chỉ không được để trống.");
        }
        return new KhoDAO().capNhatThongTin(this);
    }

    public boolean capNhatThongTin(String tenKhoMoi, String diaChiMoi) {
        if (tenKhoMoi == null || tenKhoMoi.isBlank() || diaChiMoi == null || diaChiMoi.isBlank()) {
            throw new IllegalArgumentException("Tên kho và địa chỉ không được để trống.");
        }
        this.tenKho = tenKhoMoi.trim();
        this.diaChi = diaChiMoi.trim();
        return capNhatThongTin();
    }

    /** Lấy danh sách vị trí kệ thuộc kho (Bài 2c). */
    public List<ViTriKe> layDanhSachViTri() {
        return new KhoDAO().layDanhSachViTri(this.maKho);
    }

    public String getMaKho() { return maKho; }
    public void setMaKho(String maKho) { this.maKho = maKho; }

    public String getTenKho() { return tenKho; }
    public void setTenKho(String tenKho) { this.tenKho = tenKho; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
}