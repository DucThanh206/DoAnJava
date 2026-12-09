package quanlykho.model;

import quanlykho.service.ChungTuOCRService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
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

    public ChungTuOCR() {
    }

    public ChungTuOCR(String maChungTu, String tenFileAnh, LocalDateTime ngayTaiLen,
                      String noiDungNhanDang, String trangThai) {
        this.maChungTu = maChungTu;
        this.tenFileAnh = tenFileAnh;
        this.ngayTaiLen = ngayTaiLen;
        this.noiDungNhanDang = noiDungNhanDang;
        this.trangThai = trangThai;
    }

    /** Nhận dạng nội dung từ file chứng từ CSV mô phỏng và lưu kết quả (Bài 2c). */
    public ChungTuOCR docChungTu() throws IOException, SQLException {
        if (tenFileAnh == null || tenFileAnh.isBlank()) {
            throw new IllegalStateException("Chưa có tên file chứng từ để đọc.");
        }
        Path path = Path.of(tenFileAnh);
        if (!Files.isRegularFile(path)) {
            path = Path.of("data", tenFileAnh);
        }
        return docChungTu(path);
    }

    public ChungTuOCR docChungTu(Path fileCsv) throws IOException, SQLException {
        ChungTuOCR ketQua = new ChungTuOCRService().docChungTu(fileCsv);
        this.maChungTu = ketQua.getMaChungTu();
        this.tenFileAnh = ketQua.getTenFileAnh();
        this.ngayTaiLen = ketQua.getNgayTaiLen();
        this.noiDungNhanDang = ketQua.getNoiDungNhanDang();
        this.trangThai = ketQua.getTrangThai();
        return ketQua;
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
    public void setTenFileAnh(String tenFileAnh) { this.tenFileAnh = tenFileAnh; }
    public void setNoiDungNhanDang(String noiDungNhanDang) { this.noiDungNhanDang = noiDungNhanDang; }
}