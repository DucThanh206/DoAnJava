package quanlykho.dao;

import quanlykho.model.SanPham;
import quanlykho.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SanPhamDAO {

    public List<SanPham> layDanhSach() throws SQLException {
        String sql = """
                SELECT ma_san_pham, ten_san_pham, don_vi_tinh, muc_ton_toi_thieu, yeu_cau_bao_quan
                FROM san_pham
                ORDER BY ten_san_pham
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<SanPham> danhSach = new ArrayList<>();
            while (rs.next()) {
                danhSach.add(docSanPham(rs));
            }
            return danhSach;
        }
    }

    public Optional<SanPham> timTheoMa(String maSanPham) throws SQLException {
        String sql = """
                SELECT ma_san_pham, ten_san_pham, don_vi_tinh, muc_ton_toi_thieu, yeu_cau_bao_quan
                FROM san_pham
                WHERE ma_san_pham = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(docSanPham(rs)) : Optional.empty();
            }
        }
    }

    public String them(SanPham sanPham) throws SQLException {
        kiemTra(sanPham);
        String sql = """
                INSERT INTO san_pham
                    (ma_san_pham, ten_san_pham, don_vi_tinh, muc_ton_toi_thieu, yeu_cau_bao_quan)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (sanPham.getMaSanPham() == null || sanPham.getMaSanPham().isBlank()) {
                throw new IllegalArgumentException("Mã sản phẩm không được để trống.");
            }
            ps.setString(1, sanPham.getMaSanPham().trim());
            setThongTin(ps, sanPham, 2);
            ps.executeUpdate();
            return sanPham.getMaSanPham().trim();
        }
    }

    public boolean capNhat(SanPham sanPham) throws SQLException {
        kiemTra(sanPham);
        if (sanPham.getMaSanPham() == null || sanPham.getMaSanPham().isBlank()) {
            throw new IllegalArgumentException("Thiếu mã sản phẩm.");
        }
        String sql = """
                UPDATE san_pham
                SET ten_san_pham = ?, don_vi_tinh = ?, muc_ton_toi_thieu = ?, yeu_cau_bao_quan = ?
                WHERE ma_san_pham = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setThongTin(ps, sanPham, 1);
            ps.setString(5, sanPham.getMaSanPham());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean kiemTraTonToiThieu(String maSanPham) throws SQLException {
        String sql = """
                SELECT s.ma_san_pham, s.ten_san_pham, s.don_vi_tinh, s.muc_ton_toi_thieu,
                       s.yeu_cau_bao_quan, COALESCE(SUM(t.so_luong), 0) AS tong_so_luong_ton
                FROM san_pham s
                LEFT JOIN ton_kho t ON t.ma_san_pham = s.ma_san_pham
                WHERE s.ma_san_pham = ?
                GROUP BY s.ma_san_pham, s.ten_san_pham, s.don_vi_tinh,
                         s.muc_ton_toi_thieu, s.yeu_cau_bao_quan
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Không tìm thấy sản phẩm mã " + maSanPham + ".");
                }
                SanPham sanPham = docSanPham(rs);
                return sanPham.kiemTraTonToiThieu(rs.getLong("tong_so_luong_ton"));
            }
        }
    }

    private static void setThongTin(PreparedStatement ps, SanPham sanPham, int viTriBatDau)
            throws SQLException {
        ps.setString(viTriBatDau, sanPham.getTenSanPham().trim());
        ps.setString(viTriBatDau + 1, sanPham.getDonViTinh().trim());
        ps.setInt(viTriBatDau + 2, sanPham.getMucTonToiThieu());
        ps.setString(viTriBatDau + 3, sanPham.getYeuCauBaoQuan().trim());
    }

    private static SanPham docSanPham(ResultSet rs) throws SQLException {
        return new SanPham(
                rs.getString("ma_san_pham"),
                rs.getString("ten_san_pham"),
                rs.getString("don_vi_tinh"),
                rs.getInt("muc_ton_toi_thieu"),
                rs.getString("yeu_cau_bao_quan"));
    }

    private static void kiemTra(SanPham sanPham) {
        if (sanPham == null || !sanPham.kiemTraThongTinHopLe()) {
            throw new IllegalArgumentException("Thông tin sản phẩm không hợp lệ.");
        }
    }
}
