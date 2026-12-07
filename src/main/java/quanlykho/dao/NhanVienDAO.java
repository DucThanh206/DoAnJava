package quanlykho.dao;

import quanlykho.model.NhanVien;
import quanlykho.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác với bảng nhan_vien (và kiểm tra khóa ngoại liên quan).
 * Người phụ trách: TV5.
 */
public class NhanVienDAO {

    public List<NhanVien> layTatCa() throws SQLException {
        String sql = "SELECT ma_nhan_vien, ho_ten, so_dien_thoai, ngay_vao_lam, trang_thai "
                + "FROM nhan_vien ORDER BY ma_nhan_vien";
        List<NhanVien> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(mapRow(rs));
            }
        }
        return ds;
    }

    public NhanVien timTheoMa(String maNhanVien) throws SQLException {
        String sql = "SELECT ma_nhan_vien, ho_ten, so_dien_thoai, ngay_vao_lam, trang_thai "
                + "FROM nhan_vien WHERE ma_nhan_vien = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanVien);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<NhanVien> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT ma_nhan_vien, ho_ten, so_dien_thoai, ngay_vao_lam, trang_thai "
                + "FROM nhan_vien WHERE ma_nhan_vien LIKE ? OR ho_ten LIKE ? ORDER BY ma_nhan_vien";
        List<NhanVien> ds = new ArrayList<>();
        String pattern = "%" + tuKhoa + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(mapRow(rs));
                }
            }
        }
        return ds;
    }

    public boolean tonTai(String maNhanVien) throws SQLException {
        String sql = "SELECT 1 FROM nhan_vien WHERE ma_nhan_vien = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanVien);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean tonTaiKho(String maKho) throws SQLException {
        String sql = "SELECT 1 FROM kho WHERE ma_kho = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKho);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean capNhat(NhanVien nv) throws SQLException {
        String sql = "UPDATE nhan_vien SET ho_ten = ?, so_dien_thoai = ?, ngay_vao_lam = ?, trang_thai = ? "
                + "WHERE ma_nhan_vien = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nv.getHoTen());
            ps.setString(2, nv.getSoDienThoai());
            ps.setDate(3, nv.getNgayVaoLam() != null ? Date.valueOf(nv.getNgayVaoLam()) : null);
            ps.setString(4, nv.getTrangThai());
            ps.setString(5, nv.getMaNhanVien());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean capNhatTrangThai(String maNhanVien, String trangThai) throws SQLException {
        String sql = "UPDATE nhan_vien SET trang_thai = ? WHERE ma_nhan_vien = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setString(2, maNhanVien);
            return ps.executeUpdate() > 0;
        }
    }

    static NhanVien mapRow(ResultSet rs) throws SQLException {
        Date ngayVaoLam = rs.getDate("ngay_vao_lam");
        return new NhanVien(
                rs.getString("ma_nhan_vien"),
                rs.getString("ho_ten"),
                rs.getString("so_dien_thoai"),
                ngayVaoLam != null ? ngayVaoLam.toLocalDate() : null,
                rs.getString("trang_thai")
        );
    }
}
