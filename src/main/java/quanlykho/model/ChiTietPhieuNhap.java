package quanlykho.model;

import quanlykho.dao.ChiTietPhieuNhapDAO;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public class ChiTietPhieuNhap {

    private String maChiTiet;
    private String maPhieuNhap;
    private String maSanPham;
    private int soLuongNhap;
    private double donGiaNhap;
    private LocalDate hanSuDung;

    public ChiTietPhieuNhap(String maChiTiet, String maPhieuNhap, String maSanPham,
                            int soLuongNhap, double donGiaNhap, LocalDate hanSuDung) {
        this.maChiTiet = maChiTiet;
        this.maPhieuNhap = maPhieuNhap;
        this.maSanPham = maSanPham;
        this.soLuongNhap = soLuongNhap;
        this.donGiaNhap = donGiaNhap;
        this.hanSuDung = hanSuDung;
    }

    public boolean kiemTraSoLuongVaDonGia() {
        return maSanPham != null && !maSanPham.isBlank()
                && soLuongNhap > 0
                && Double.isFinite(donGiaNhap) && donGiaNhap >= 0
                && hanSuDung != null;
    }

    /** Tạo mới hoặc cộng dồn tồn kho theo Sản phẩm và Hạn sử dụng (Bài 2c). */
    public void taoHoacCapNhatTonKho() throws SQLException {
        ChiTietPhieuNhapDAO.taoHoacCapNhatTonKho(this);
    }

    /** Phiên bản dùng chung Connection trong transaction nhập kho. */
    public void taoHoacCapNhatTonKho(Connection conn) throws SQLException {
        ChiTietPhieuNhapDAO.taoHoacCapNhatTonKho(conn, this);
    }

    public String getMaChiTiet() { return maChiTiet; }
    public void setMaChiTiet(String maChiTiet) { this.maChiTiet = maChiTiet; }
    public String getMaPhieuNhap() { return maPhieuNhap; }
    public void setMaPhieuNhap(String maPhieuNhap) { this.maPhieuNhap = maPhieuNhap; }
    public String getMaSanPham() { return maSanPham; }
    public int getSoLuongNhap() { return soLuongNhap; }
    public double getDonGiaNhap() { return donGiaNhap; }
    public LocalDate getHanSuDung() { return hanSuDung; }
}