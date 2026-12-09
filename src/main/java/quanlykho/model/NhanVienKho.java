
package quanlykho.model;

import java.time.LocalDate;

/**
 * Lớp đại diện cho bảng nhan_vien_kho (kế thừa từ NhanVien).
 * Người phụ trách: TV5.
 * Lưu ý: TV2, TV3, TV4 chỉ thêm phương thức của mình vào cuối lớp (trong khối ghi chú riêng).
 */
public class NhanVienKho extends NhanVien {

    private String congViecChinh;
    private String maThuKhoQuanLy;

    public NhanVienKho() {
    }

    public NhanVienKho(String maNhanVien, String hoTen, String soDienThoai,
                       LocalDate ngayVaoLam, String trangThai,
                       String congViecChinh, String maThuKhoQuanLy) {
        super(maNhanVien, hoTen, soDienThoai, ngayVaoLam, trangThai);
        this.congViecChinh = congViecChinh;
        this.maThuKhoQuanLy = maThuKhoQuanLy;
    }

    public String getCongViecChinh() {
        return congViecChinh;
    }

    public void setCongViecChinh(String congViecChinh) {
        this.congViecChinh = congViecChinh;
    }

    public String getMaThuKhoQuanLy() {
        return maThuKhoQuanLy;
    }

    public void setMaThuKhoQuanLy(String maThuKhoQuanLy) {
        this.maThuKhoQuanLy = maThuKhoQuanLy;
    }

    @Override
    public String toString() {
        return String.format("NhanVienKho{ma='%s', hoTen='%s', sdt='%s', ngayVaoLam=%s, trangThai='%s', congViec='%s', maThuKho='%s'}",
                getMaNhanVien(), getHoTen(), getSoDienThoai(), getNgayVaoLam(),
                getTrangThai(), congViecChinh, maThuKhoQuanLy);
    }

    // =========================================================================
    // VÙNG MỞ RỘNG CHO CÁC THÀNH VIÊN KHÁC (TV2, TV3, TV4)
    // =========================================================================

    // --- CODE CỦA TV3: TÍNH NĂNG 3 (LÊN KỆ) ---
    public boolean sapXepHang(TonKho tonKho, ViTriKe viTriKe) {
        try {
            quanlykho.dao.TonKhoDAO tonKhoDAO = new quanlykho.dao.TonKhoDAO();
            quanlykho.dao.ViTriKeDAO viTriKeDAO = new quanlykho.dao.ViTriKeDAO();

            // 1. Cập nhật Mã vị trí cho tồn kho
            boolean updateTonKho = tonKhoDAO.capNhatViTri(
                    tonKho.getMaTonKho(), viTriKe.getMaViTri());

            // 2. Cập nhật Trạng thái kệ thành "Có hàng"
            boolean updateKe = viTriKeDAO.capNhatTrangThai(
                    viTriKe.getMaViTri(), "Có hàng");

            return updateTonKho && updateKe;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- CODE CỦA TV2: TÍNH NĂNG NHẬP HÀNG ---
    public void tiepNhanHang(PhieuNhap phieuNhap) {
        if (phieuNhap == null) {
            throw new IllegalArgumentException(
                    "Phiếu nhập không được để trống.");
        }
        phieuNhap.xacNhanNhapKho();
    }

    // --- CODE CỦA TV4: TÍNH NĂNG 5 (XUẤT HÀNG) ---
    public boolean thucHienXuatHang(PhieuXuat phieu) {
        return new quanlykho.service.XuatHangService()
                .thucHienXuatHang(this, phieu);
    }
}
