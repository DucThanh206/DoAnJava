package quanlykho.dao;

import quanlykho.model.ChiTietPhieuNhap;
import quanlykho.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ChiTietPhieuNhapDAO {

    public List<ChiTietPhieuNhap> layTheoPhieuNhap(String maPhieuNhap) throws SQLException {
        String sql = """
                SELECT ma_chi_tiet, ma_phieu_nhap, ma_san_pham, so_luong_nhap, don_gia_nhap, han_su_dung
                FROM chi_tiet_phieu_nhap
                WHERE ma_phieu_nhap = ?
                ORDER BY ma_chi_tiet
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhieuNhap);
            try (ResultSet rs = ps.executeQuery()) {
                List<ChiTietPhieuNhap> danhSach = new ArrayList<>();
                while (rs.next()) {
                    danhSach.add(docChiTiet(rs));
                }
                return danhSach;
            }
        }
    }

    static void them(Connection conn, ChiTietPhieuNhap chiTiet) throws SQLException {
        if (!chiTiet.kiemTraSoLuongVaDonGia()) {
            throw new IllegalArgumentException("Chi tiết phiếu nhập không hợp lệ.");
        }
        String sql = """
                INSERT INTO chi_tiet_phieu_nhap
                    (ma_chi_tiet, ma_phieu_nhap, ma_san_pham, so_luong_nhap, don_gia_nhap, han_su_dung)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (chiTiet.getMaChiTiet() == null || chiTiet.getMaChiTiet().isBlank()) {
                throw new IllegalArgumentException("Mã chi tiết phiếu nhập không được để trống.");
            }
            ps.setString(1, chiTiet.getMaChiTiet().trim());
            ps.setString(2, chiTiet.getMaPhieuNhap());
            ps.setString(3, chiTiet.getMaSanPham());
            ps.setInt(4, chiTiet.getSoLuongNhap());
            ps.setDouble(5, chiTiet.getDonGiaNhap());
            ps.setDate(6, java.sql.Date.valueOf(chiTiet.getHanSuDung()));
            ps.executeUpdate();
        }
    }

    static List<ChiTietPhieuNhap> layTheoPhieuNhap(Connection conn, String maPhieuNhap)
            throws SQLException {
        String sql = """
                SELECT ma_chi_tiet, ma_phieu_nhap, ma_san_pham, so_luong_nhap, don_gia_nhap, han_su_dung
                FROM chi_tiet_phieu_nhap
                WHERE ma_phieu_nhap = ?
                ORDER BY ma_chi_tiet
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhieuNhap);
            try (ResultSet rs = ps.executeQuery()) {
                List<ChiTietPhieuNhap> danhSach = new ArrayList<>();
                while (rs.next()) {
                    danhSach.add(docChiTiet(rs));
                }
                return danhSach;
            }
        }
    }

    public static void taoHoacCapNhatTonKho(ChiTietPhieuNhap chiTiet) throws SQLException {
        if (chiTiet == null || !chiTiet.kiemTraSoLuongVaDonGia()) {
            throw new IllegalArgumentException("Chi tiết phiếu nhập không hợp lệ.");
        }
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                khoaSanPham(conn, chiTiet.getMaSanPham());
                taoHoacCapNhatTonKho(conn, chiTiet);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static void taoHoacCapNhatTonKho(Connection conn, ChiTietPhieuNhap chiTiet) throws SQLException {
        if (!chiTiet.kiemTraSoLuongVaDonGia()) {
            throw new IllegalArgumentException("Chi tiết phiếu nhập không hợp lệ.");
        }
        String maTonKho = null;
        try (PreparedStatement ps = conn.prepareStatement("""
                SELECT ma_ton_kho
                FROM ton_kho
                WHERE ma_san_pham = ? AND han_su_dung <=> ?
                ORDER BY ma_ton_kho
                LIMIT 1
                FOR UPDATE
                """)) {
            ps.setString(1, chiTiet.getMaSanPham());
            ps.setDate(2, java.sql.Date.valueOf(chiTiet.getHanSuDung()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    maTonKho = rs.getString("ma_ton_kho");
                }
            }
        }

        if (maTonKho != null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE ton_kho SET so_luong = so_luong + ? WHERE ma_ton_kho = ?")) {
                ps.setInt(1, chiTiet.getSoLuongNhap());
                ps.setString(2, maTonKho);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Không cập nhật được tồn kho " + maTonKho + ".");
                }
            }
        } else {
            String maMoi = "TK" + java.util.UUID.randomUUID().toString()
                    .replace("-", "").substring(0, 18).toUpperCase(java.util.Locale.ROOT);
            try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO ton_kho (ma_ton_kho, ma_san_pham, ma_vi_tri, so_luong, han_su_dung)
                    VALUES (?, ?, NULL, ?, ?)
                    """)) {
                ps.setString(1, maMoi);
                ps.setString(2, chiTiet.getMaSanPham());
                ps.setInt(3, chiTiet.getSoLuongNhap());
                ps.setDate(4, java.sql.Date.valueOf(chiTiet.getHanSuDung()));
                ps.executeUpdate();
            }
        }
    }

    static void khoaSanPham(Connection conn, String maSanPham) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT ma_san_pham FROM san_pham WHERE ma_san_pham = ? FOR UPDATE")) {
            ps.setString(1, maSanPham);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Không tìm thấy sản phẩm mã " + maSanPham + ".");
                }
            }
        }
    }

    private static ChiTietPhieuNhap docChiTiet(ResultSet rs) throws SQLException {
        java.sql.Date hanSuDung = rs.getDate("han_su_dung");
        return new ChiTietPhieuNhap(
                rs.getString("ma_chi_tiet"),
                rs.getString("ma_phieu_nhap"),
                rs.getString("ma_san_pham"),
                rs.getInt("so_luong_nhap"),
                rs.getDouble("don_gia_nhap"),
                hanSuDung == null ? null : hanSuDung.toLocalDate());
    }
}