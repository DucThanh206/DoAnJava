package quanlykho.model;

import quanlykho.service.XuatHangService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PhieuXuat {

    private String maPhieuXuat;
    private LocalDate ngayXuat;
    private String maNhanVienLap;
    private String nguoiNhan;
    private String trangThai;
    private final List<ChiTietPhieuXuat> danhSachChiTiet = new ArrayList<>();

    public PhieuXuat() {
    }

    public PhieuXuat(String maPhieuXuat, LocalDate ngayXuat,
                     String maNhanVienLap, String nguoiNhan, String trangThai) {
        this.maPhieuXuat = maPhieuXuat;
        this.ngayXuat = ngayXuat;
        this.maNhanVienLap = maNhanVienLap;
        this.nguoiNhan = nguoiNhan;
        this.trangThai = trangThai;
    }

    public String getMaPhieuXuat() {
        return maPhieuXuat;
    }

    public void setMaPhieuXuat(String maPhieuXuat) {
        this.maPhieuXuat = maPhieuXuat;
    }

    public LocalDate getNgayXuat() {
        return ngayXuat;
    }

    public void setNgayXuat(LocalDate ngayXuat) {
        this.ngayXuat = ngayXuat;
    }

    public String getMaNhanVienLap() {
        return maNhanVienLap;
    }

    public void setMaNhanVienLap(String maNhanVienLap) {
        this.maNhanVienLap = maNhanVienLap;
    }

    public String getNguoiNhan() {
        return nguoiNhan;
    }

    public void setNguoiNhan(String nguoiNhan) {
        this.nguoiNhan = nguoiNhan;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public List<ChiTietPhieuXuat> getDanhSachChiTiet() {
        return danhSachChiTiet;
    }

    public void themChiTiet(ChiTietPhieuXuat chiTiet) {
        if (chiTiet == null || !chiTiet.kiemTraSoLuongXuat()) {
            throw new IllegalArgumentException("Mã tồn kho hoặc số lượng xuất không hợp lệ.");
        }
        chiTiet.setMaPhieuXuat(maPhieuXuat);
        danhSachChiTiet.add(chiTiet);
    }

    public boolean kiemTraDuTonKho() {
        return new XuatHangService().kiemTraDuTonKho(this);
    }

    public boolean xacNhanXuatKho() {
        return new XuatHangService().xacNhanXuatKho(this);
    }
}
