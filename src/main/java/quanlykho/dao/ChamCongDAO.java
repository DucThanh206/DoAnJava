package quanlykho.dao;

import quanlykho.model.ChamCong;
import quanlykho.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác với bảng cham_cong.
 * Người phụ trách: TV5.
 */
public class ChamCongDAO {

    public boolean them(ChamCong cc) throws SQLException {
        String sql = "INSERT INTO cham_cong (ma_cham_cong, ma_nhan_vien, ngay_lam, gio_vao, gio_ra, trang_thai) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cc.getMaChamCong());
            ps.setString(2, cc.getMaNhanVien());
            ps.setDate(3, Date.valueOf(cc.getNgayLam()));
            ps.setTime(4, cc.getGioVao() != null ? Time.valueOf(cc.getGioVao()) : null);
            ps.setTime(5, cc.getGioRa() != null ? Time.valueOf(cc.getGioRa()) : null);
            ps.setString(6, cc.getTrangThai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean capNhatGioRa(String maChamCong, java.time.LocalTime gioRa, String trangThai) throws SQLException {
        String sql = "UPDATE cham_cong SET gio_ra = ?, trang_thai = ? WHERE ma_cham_cong = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTime(1, gioRa != null ? Time.valueOf(gioRa) : null);
            ps.setString(2, trangThai);
            ps.setString(3, maChamCong);
            return ps.executeUpdate() > 0;
        }
    }

    public ChamCong timTheoMa(String maChamCong) throws SQLException {
        String sql = "SELECT ma_cham_cong, ma_nhan_vien, ngay_lam, gio_vao, gio_ra, trang_thai "
                + "FROM cham_cong WHERE ma_cham_cong = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maChamCong);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public ChamCong timTheoNhanVienVaNgay(String maNhanVien, LocalDate ngayLam) throws SQLException {
        String sql = "SELECT ma_cham_cong, ma_nhan_vien, ngay_lam, gio_vao, gio_ra, trang_thai "
                + "FROM cham_cong WHERE ma_nhan_vien = ? AND ngay_lam = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanVien);
            ps.setDate(2, Date.valueOf(ngayLam));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<ChamCong> layTheoNhanVien(String maNhanVien) throws SQLException {
        String sql = "SELECT ma_cham_cong, ma_nhan_vien, ngay_lam, gio_vao, gio_ra, trang_thai "
                + "FROM cham_cong WHERE ma_nhan_vien = ? ORDER BY ngay_lam DESC, gio_vao DESC";
        List<ChamCong> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanVien);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(mapRow(rs));
                }
            }
        }
        return ds;
    }

    public List<ChamCong> layTheoNgay(LocalDate ngayLam) throws SQLException {
        String sql = "SELECT ma_cham_cong, ma_nhan_vien, ngay_lam, gio_vao, gio_ra, trang_thai "
                + "FROM cham_cong WHERE ngay_lam = ? ORDER BY ma_nhan_vien";
        List<ChamCong> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(ngayLam));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(mapRow(rs));
                }
            }
        }
        return ds;
    }

    public List<ChamCong> layTheoThang(int thang, int nam) throws SQLException {
        String sql = "SELECT ma_cham_cong, ma_nhan_vien, ngay_lam, gio_vao, gio_ra, trang_thai "
                + "FROM cham_cong WHERE MONTH(ngay_lam) = ? AND YEAR(ngay_lam) = ? "
                + "ORDER BY ngay_lam DESC, ma_nhan_vien";
        List<ChamCong> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(mapRow(rs));
                }
            }
        }
        return ds;
    }

    private ChamCong mapRow(ResultSet rs) throws SQLException {
        Date ngayLam = rs.getDate("ngay_lam");
        Time gioVao = rs.getTime("gio_vao");
        Time gioRa = rs.getTime("gio_ra");
        return new ChamCong(
                rs.getString("ma_cham_cong"),
                rs.getString("ma_nhan_vien"),
                ngayLam != null ? ngayLam.toLocalDate() : null,
                gioVao != null ? gioVao.toLocalTime() : null,
                gioRa != null ? gioRa.toLocalTime() : null,
                rs.getString("trang_thai")
        );
    }
}
