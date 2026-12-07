package quanlykho.dao;

import quanlykho.model.Kho;
import quanlykho.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Truy vấn dữ liệu phục vụ báo cáo theo dõi và bảo quản hàng hóa. */
public class BaoQuanDAO {
    public record TonKhoBaoQuan(String maTonKho, String maSanPham, String tenSanPham,
                                String maViTri, String maKho, String tenKho,
                                int soLuong, LocalDate hanSuDung,
                                String yeuCauBaoQuan, String loaiBaoQuan) {}
    public record SanPhamTonKho(String maSanPham, String tenSanPham, String donViTinh,
                                int mucTonToiThieu, String yeuCauBaoQuan, long tongSoLuongTon) {}

    public List<Kho> layDanhSachKho() throws SQLException {
        List<Kho> ds = new ArrayList<>();
        String sql = "SELECT ma_kho, ten_kho, dia_chi FROM kho ORDER BY ma_kho";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(new Kho(rs.getString("ma_kho"), rs.getString("ten_kho"), rs.getString("dia_chi")));
        }
        return ds;
    }

    /** Chỉ lấy lô hàng đã gắn vào kệ thuộc kho được chọn. */
    public List<TonKhoBaoQuan> layTonKhoTheoKho(String maKho) throws SQLException {
        String sql = "SELECT tk.ma_ton_kho, tk.ma_san_pham, sp.ten_san_pham, tk.ma_vi_tri, "
                + "v.ma_kho, k.ten_kho, tk.so_luong, tk.han_su_dung, sp.yeu_cau_bao_quan, v.loai_bao_quan "
                + "FROM ton_kho tk JOIN san_pham sp ON sp.ma_san_pham = tk.ma_san_pham "
                + "JOIN vi_tri_ke v ON v.ma_vi_tri = tk.ma_vi_tri "
                + "JOIN kho k ON k.ma_kho = v.ma_kho "
                + "WHERE v.ma_kho = ? AND tk.so_luong > 0 ORDER BY tk.han_su_dung, tk.ma_ton_kho";
        List<TonKhoBaoQuan> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKho);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date date = rs.getDate("han_su_dung");
                    ds.add(new TonKhoBaoQuan(rs.getString("ma_ton_kho"), rs.getString("ma_san_pham"),
                            rs.getString("ten_san_pham"), rs.getString("ma_vi_tri"), rs.getString("ma_kho"),
                            rs.getString("ten_kho"), rs.getInt("so_luong"), date == null ? null : date.toLocalDate(),
                            rs.getString("yeu_cau_bao_quan"), rs.getString("loai_bao_quan")));
                }
            }
        }
        return ds;
    }

    /** Lấy sản phẩm đang có trong kho chọn và tổng tồn của sản phẩm trên toàn hệ thống. */
    public List<SanPhamTonKho> laySanPhamVaTongTonTheoKho(String maKho) throws SQLException {
        String sql = "SELECT DISTINCT sp.ma_san_pham, sp.ten_san_pham, sp.don_vi_tinh, "
                + "sp.muc_ton_toi_thieu, sp.yeu_cau_bao_quan, "
                + "COALESCE((SELECT SUM(t2.so_luong) FROM ton_kho t2 WHERE t2.ma_san_pham = sp.ma_san_pham), 0) tong_ton "
                + "FROM san_pham sp JOIN ton_kho tk ON tk.ma_san_pham = sp.ma_san_pham "
                + "JOIN vi_tri_ke v ON v.ma_vi_tri = tk.ma_vi_tri "
                + "WHERE v.ma_kho = ? AND tk.so_luong > 0 ORDER BY sp.ma_san_pham";
        List<SanPhamTonKho> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKho);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(new SanPhamTonKho(rs.getString("ma_san_pham"),
                        rs.getString("ten_san_pham"), rs.getString("don_vi_tinh"),
                        rs.getInt("muc_ton_toi_thieu"), rs.getString("yeu_cau_bao_quan"),
                        rs.getLong("tong_ton")));
            }
        }
        return ds;
    }

    public int demSoLuongConLaiTaiViTri(String maViTri) throws SQLException {
        String sql = "SELECT COALESCE(SUM(so_luong), 0) FROM ton_kho WHERE ma_vi_tri = ? AND so_luong > 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maViTri);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    public boolean capNhatTrangThaiKe(String maViTri, String trangThai) throws SQLException {
        String sql = "UPDATE vi_tri_ke SET trang_thai = ? WHERE ma_vi_tri = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai); ps.setString(2, maViTri);
            return ps.executeUpdate() == 1;
        }
    }
}
