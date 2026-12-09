package quanlykho.model;

import java.time.LocalDate;

/**
 * Lớp đại diện cho bảng thu_kho (kế thừa từ NhanVien).
 * Người phụ trách: TV5.
 * Lưu ý: TV2, TV3, TV4 chỉ thêm phương thức của mình vào cuối lớp (trong khối ghi chú riêng).
 */
public class ThuKho extends NhanVien {

    private LocalDate ngayBoNhiem;
    private String maKhoPhuTrach;

    public ThuKho() {
    }

    public ThuKho(String maNhanVien, String hoTen, String soDienThoai,
                  LocalDate ngayVaoLam, String trangThai,
                  LocalDate ngayBoNhiem, String maKhoPhuTrach) {
        super(maNhanVien, hoTen, soDienThoai, ngayVaoLam, trangThai);
        this.ngayBoNhiem = ngayBoNhiem;
        this.maKhoPhuTrach = maKhoPhuTrach;
    }

    public LocalDate getNgayBoNhiem() {
        return ngayBoNhiem;
    }

    public void setNgayBoNhiem(LocalDate ngayBoNhiem) {
        this.ngayBoNhiem = ngayBoNhiem;
    }

    public String getMaKhoPhuTrach() {
        return maKhoPhuTrach;
    }

    public void setMaKhoPhuTrach(String maKhoPhuTrach) {
        this.maKhoPhuTrach = maKhoPhuTrach;
    }

    // TV5 - Phân công công việc cho nhân viên kho
    /** Giao công việc chính cho nhân viên kho thuộc quyền quản lý của thủ kho. */
    public void phanCongCongViec(NhanVienKho nhanVienKho, String congViecChinh) {
        if (nhanVienKho == null) {
            throw new IllegalArgumentException("Nhân viên kho không được để trống.");
        }
        if (getMaNhanVien() != null && nhanVienKho.getMaThuKhoQuanLy() != null
                && !getMaNhanVien().equalsIgnoreCase(nhanVienKho.getMaThuKhoQuanLy())) {
            throw new IllegalArgumentException("Nhân viên kho '" + nhanVienKho.getMaNhanVien()
                    + "' không thuộc quyền quản lý của thủ kho '" + getMaNhanVien() + "'.");
        }
        nhanVienKho.setCongViecChinh(congViecChinh);
    }

    @Override
    public String toString() {
        return String.format("ThuKho{ma='%s', hoTen='%s', sdt='%s', ngayVaoLam=%s, trangThai='%s', ngayBoNhiem=%s, maKho='%s'}",
                getMaNhanVien(), getHoTen(), getSoDienThoai(), getNgayVaoLam(),
                getTrangThai(), ngayBoNhiem, maKhoPhuTrach);
    }

    // =========================================================================
    // VÙNG MỞ RỘNG CHO CÁC THÀNH VIÊN KHÁC (TV2, TV3, TV4)
    // Chỉ thêm phương thức mới bên dưới dòng này, không sửa phần của TV5 ở trên.
    // =========================================================================

    // TV2 - Tính năng nhập hàng
    public void duyetPhieuNhap(PhieuNhap phieuNhap) {
        if (phieuNhap == null) {
            throw new IllegalArgumentException("Phiếu nhập không được để trống.");
        }
        phieuNhap.duyet();
    }

    // --- CODE CỦA TV4: TÍNH NĂNG 5 (XUẤT HÀNG) ---
    public boolean duyetPhieuXuat(PhieuXuat phieu) {
        return new quanlykho.service.XuatHangService().duyetPhieuXuat(this, phieu);
    }
}