package quanlykho.model;

import java.time.LocalDateTime;

/** Thông tin chứng từ được đọc mô phỏng bằng dữ liệu CSV. */
public class ChungTuOCR {
    public static final String CHO_XAC_NHAN = "Chờ xác nhận";
    public static final String DA_XAC_NHAN = "Đã xác nhận";

    private String maChungTu;
    private String tenFileAnh;
    private LocalDateTime ngayTaiLen;
    private String noiDungNhanDang;
    private String trangThai;

    public ChungTuOCR(String maChungTu, String tenFileAnh, LocalDateTime ngayTaiLen,
                      String noiDungNhanDang, String trangThai) {
        this.maChungTu = maChungTu;
        this.tenFileAnh = tenFileAnh;
        this.ngayTaiLen = ngayTaiLen;
        this.noiDungNhanDang = noiDungNhanDang;
        this.trangThai = trangThai;
    }

    public boolean xacNhanNoiDung() {
        return noiDungNhanDang != null && !noiDungNhanDang.isBlank();
    }

    public void capNhatTrangThai(String trangThaiMoi) {
        if (!CHO_XAC_NHAN.equals(trangThaiMoi) && !DA_XAC_NHAN.equals(trangThaiMoi)) {
            throw new IllegalArgumentException("Trạng thái chứng từ không hợp lệ.");
        }
        this.trangThai = trangThaiMoi;
    }

    public String getMaChungTu() { return maChungTu; }
    public String getTenFileAnh() { return tenFileAnh; }
    public LocalDateTime getNgayTaiLen() { return ngayTaiLen; }
    public String getNoiDungNhanDang() { return noiDungNhanDang; }
    public String getTrangThai() { return trangThai; }
    public void setNoiDungNhanDang(String noiDungNhanDang) { this.noiDungNhanDang = noiDungNhanDang; }
}
