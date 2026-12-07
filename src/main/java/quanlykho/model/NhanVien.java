package quanlykho.model;

import java.time.LocalDate;

/**
 * Lớp cơ sở đại diện cho bảng nhan_vien.
 * Người phụ trách: TV5.
 */
public class NhanVien {

    private String maNhanVien;
    private String hoTen;
    private String soDienThoai;
    private LocalDate ngayVaoLam;
    private String trangThai;

    public NhanVien() {
    }

    public NhanVien(String maNhanVien, String hoTen, String soDienThoai,
                    LocalDate ngayVaoLam, String trangThai) {
        this.maNhanVien = maNhanVien;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.ngayVaoLam = ngayVaoLam;
        this.trangThai = trangThai;
    }

    public String getMaNhanVien() {
        return maNhanVien;
    }

    public void setMaNhanVien(String maNhanVien) {
        this.maNhanVien = maNhanVien;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public LocalDate getNgayVaoLam() {
        return ngayVaoLam;
    }

    public void setNgayVaoLam(LocalDate ngayVaoLam) {
        this.ngayVaoLam = ngayVaoLam;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    /** Cập nhật thông tin chung của nhân viên (Bài 2c). */
    public void capNhatThongTin(String hoTen, String soDienThoai) {
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
    }

    /** Cập nhật trạng thái làm việc của nhân viên (Bài 2c). */
    public void capNhatTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    @Override
    public String toString() {
        return String.format("NhanVien{ma='%s', hoTen='%s', sdt='%s', ngayVaoLam=%s, trangThai='%s'}",
                maNhanVien, hoTen, soDienThoai, ngayVaoLam, trangThai);
    }
}
