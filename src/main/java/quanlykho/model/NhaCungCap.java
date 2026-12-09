package quanlykho.model;

import java.util.regex.Pattern;

public class NhaCungCap {

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern SO_DIEN_THOAI = Pattern.compile("^\\+?[0-9][0-9\\s().-]{5,13}$");

    private String maNhaCungCap;
    private String tenNhaCungCap;
    private String soDienThoai;
    private String email;
    private String diaChi;

    public NhaCungCap(String maNhaCungCap, String tenNhaCungCap, String soDienThoai,
                      String email, String diaChi) {
        this.maNhaCungCap = maNhaCungCap;
        this.tenNhaCungCap = tenNhaCungCap;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.diaChi = diaChi;
    }

    public boolean kiemTraThongTinHopLe() {
        return coNoiDung(tenNhaCungCap)
                && coNoiDung(diaChi)
                && (soDienThoai == null || soDienThoai.isBlank()
                    || SO_DIEN_THOAI.matcher(soDienThoai.trim()).matches())
                && (email == null || email.isBlank() || EMAIL.matcher(email.trim()).matches());
    }

    public void capNhatThongTin(String tenMoi, String soDienThoaiMoi, String emailMoi, String diaChiMoi) {
        NhaCungCap capNhat = new NhaCungCap(maNhaCungCap, tenMoi, soDienThoaiMoi, emailMoi, diaChiMoi);
        if (!capNhat.kiemTraThongTinHopLe()) {
            throw new IllegalArgumentException("Thông tin nhà cung cấp không hợp lệ.");
        }
        tenNhaCungCap = tenMoi.trim();
        soDienThoai = chuanHoaRong(soDienThoaiMoi);
        email = chuanHoaRong(emailMoi);
        diaChi = diaChiMoi.trim();
    }

    private static boolean coNoiDung(String giaTri) {
        return giaTri != null && !giaTri.isBlank();
    }

    private static String chuanHoaRong(String giaTri) {
        return giaTri == null || giaTri.isBlank() ? null : giaTri.trim();
    }

    public String getMaNhaCungCap() { return maNhaCungCap; }
    public void setMaNhaCungCap(String maNhaCungCap) { this.maNhaCungCap = maNhaCungCap; }
    public String getTenNhaCungCap() { return tenNhaCungCap; }
    public String getSoDienThoai() { return soDienThoai; }
    public String getEmail() { return email; }
    public String getDiaChi() { return diaChi; }
}
