package quanlykho.model;

public class ChiTietPhieuXuat {

    private String maChiTiet;
    private String maPhieuXuat;
    private String maTonKho;
    private int soLuongXuat;

    public ChiTietPhieuXuat() {
    }

    public ChiTietPhieuXuat(String maChiTiet, String maPhieuXuat,
                            String maTonKho, int soLuongXuat) {
        this.maChiTiet = maChiTiet;
        this.maPhieuXuat = maPhieuXuat;
        this.maTonKho = maTonKho;
        this.soLuongXuat = soLuongXuat;
    }

    public String getMaChiTiet() {
        return maChiTiet;
    }

    public void setMaChiTiet(String maChiTiet) {
        this.maChiTiet = maChiTiet;
    }

    public String getMaPhieuXuat() {
        return maPhieuXuat;
    }

    public void setMaPhieuXuat(String maPhieuXuat) {
        this.maPhieuXuat = maPhieuXuat;
    }

    public String getMaTonKho() {
        return maTonKho;
    }

    public void setMaTonKho(String maTonKho) {
        this.maTonKho = maTonKho;
    }

    public int getSoLuongXuat() {
        return soLuongXuat;
    }

    public void setSoLuongXuat(int soLuongXuat) {
        this.soLuongXuat = soLuongXuat;
    }

    public boolean kiemTraSoLuongXuat() {
        return maTonKho != null && !maTonKho.isBlank() && soLuongXuat > 0;
    }

    public boolean truSoLuongTon() {
        return new quanlykho.dao.TonKhoDAO().capNhatSoLuong(maTonKho, -soLuongXuat);
    }

    // Dùng kết nối của transaction để tránh trừ tồn kho dở dang.
    public boolean truSoLuongTon(java.sql.Connection conn) throws java.sql.SQLException {
        String sql = "UPDATE ton_kho SET so_luong=so_luong-? "
                + "WHERE ma_ton_kho=? AND so_luong>=?";
        try (java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, soLuongXuat);
            ps.setString(2, maTonKho);
            ps.setInt(3, soLuongXuat);
            return ps.executeUpdate() > 0;
        }
    }
}
