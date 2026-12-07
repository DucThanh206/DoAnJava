package quanlykho.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PhieuNhap {

    public static final String CHO_DUYET = "Chờ duyệt";
    public static final String DA_DUYET = "Đã duyệt";
    public static final String DA_HOAN_TAT = "Đã hoàn tất";

    private String maPhieuNhap;
    private LocalDate ngayNhap;
    private String maNhaCungCap;
    private String maNhanVienLap;
    private String maChungTu;
    private String trangThai;
    private final List<ChiTietPhieuNhap> chiTiet = new ArrayList<>();

    public PhieuNhap(String maPhieuNhap, LocalDate ngayNhap, String maNhaCungCap,
                     String maNhanVienLap, String maChungTu, String trangThai) {
        this.maPhieuNhap = maPhieuNhap;
        this.ngayNhap = ngayNhap;
        this.maNhaCungCap = maNhaCungCap;
        this.maNhanVienLap = maNhanVienLap;
        this.maChungTu = maChungTu;
        this.trangThai = trangThai;
    }

    public void themChiTiet(ChiTietPhieuNhap chiTietPhieuNhap) {
        if (chiTietPhieuNhap == null || !chiTietPhieuNhap.kiemTraSoLuongVaDonGia()) {
            throw new IllegalArgumentException("Chi tiết phiếu nhập không hợp lệ.");
        }
        chiTietPhieuNhap.setMaPhieuNhap(maPhieuNhap);
        chiTiet.add(chiTietPhieuNhap);
    }

    public int tinhTongSoLuong() {
        return chiTiet.stream().mapToInt(ChiTietPhieuNhap::getSoLuongNhap).sum();
    }

    public void xacNhanNhapKho() {
        if (!DA_DUYET.equals(trangThai)) {
            throw new IllegalStateException("Chỉ phiếu đã duyệt mới được xác nhận nhập kho.");
        }
        trangThai = DA_HOAN_TAT;
    }

    public void duyet() {
        if (!CHO_DUYET.equals(trangThai)) {
            throw new IllegalStateException("Chỉ phiếu đang chờ duyệt mới được duyệt.");
        }
        trangThai = DA_DUYET;
    }

    public String getMaPhieuNhap() { return maPhieuNhap; }
    public void setMaPhieuNhap(String maPhieuNhap) { this.maPhieuNhap = maPhieuNhap; }
    public LocalDate getNgayNhap() { return ngayNhap; }
    public String getMaNhaCungCap() { return maNhaCungCap; }
    public String getMaNhanVienLap() { return maNhanVienLap; }
    public String getMaChungTu() { return maChungTu; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public List<ChiTietPhieuNhap> getChiTiet() { return Collections.unmodifiableList(chiTiet); }
}
