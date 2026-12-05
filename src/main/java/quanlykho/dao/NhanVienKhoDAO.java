package quanlykho.dao;

import quanlykho.model.NhanVienKho;
import quanlykho.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác với bảng nhan_vien_kho (kết hợp nhan_vien bằng transaction).
 * Người phụ trách: TV5.
 */
public class NhanVienKhoDAO {

    public boolean them(NhanVienKho nvk) throws SQLException {
        String sqlNv = "INSERT INTO nhan_vien (ma_nhan_vien, ho_ten, so_dien_thoai, ngay_vao_lam, trang_thai) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlNvk = "INSERT INTO nhan_vien_kho (ma_nhan_vien, cong_viec_chinh, ma_thu_kho_quan_ly) "
                + "VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psNv = conn.prepareStatement(sqlNv);
                 PreparedStatement psNvk = conn.prepareStatement(sqlNvk)) {
                psNv.setString(1, nvk.getMaNhanVien());
                psNv.setString(2, nvk.getHoTen());
                psNv.setString(3, nvk.getSoDienThoai());
                psNv.setDate(4, Date.valueOf(nvk.getNgayVaoLam()));
                psNv.setString(5, nvk.getTrangThai());
                psNv.executeUpdate();

                psNvk.setString(1, nvk.getMaNhanVien());
                psNvk.setString(2, nvk.getCongViecChinh());
                psNvk.setString(3, nvk.getMaThuKhoQuanLy());
                psNvk.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<NhanVienKho> layTatCa() throws SQLException {
        String sql = "SELECT nv.ma_nhan_vien, nv.ho_ten, nv.so_dien_thoai, nv.ngay_vao_lam, nv.trang_thai, "
                + "nvk.cong_viec_chinh, nvk.ma_thu_kho_quan_ly "
                + "FROM nhan_vien_kho nvk JOIN nhan_vien nv ON nvk.ma_nhan_vien = nv.ma_nhan_vien "
                + "ORDER BY nv.ma_nhan_vien";
        List<NhanVienKho> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(mapRow(rs));
            }
        }
        return ds;
    }

    public List<NhanVienKho> layTheoThuKho(String maThuKhoQuanLy) throws SQLException {
        String sql = "SELECT nv.ma_nhan_vien, nv.ho_ten, nv.so_dien_thoai, nv.ngay_vao_lam, nv.trang_thai, "
                + "nvk.cong_viec_chinh, nvk.ma_thu_kho_quan_ly "
                + "FROM nhan_vien_kho nvk JOIN nhan_vien nv ON nvk.ma_nhan_vien = nv.ma_nhan_vien "
                + "WHERE nvk.ma_thu_kho_quan_ly = ? ORDER BY nv.ma_nhan_vien";
        List<NhanVienKho> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maThuKhoQuanLy);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(mapRow(rs));
                }
            }
        }
        return ds;
    }

    public NhanVienKho timTheoMa(String maNhanVien) throws SQLException {
        String sql = "SELECT nv.ma_nhan_vien, nv.ho_ten, nv.so_dien_thoai, nv.ngay_vao_lam, nv.trang_thai, "
                + "nvk.cong_viec_chinh, nvk.ma_thu_kho_quan_ly "
                + "FROM nhan_vien_kho nvk JOIN nhan_vien nv ON nvk.ma_nhan_vien = nv.ma_nhan_vien "
                + "WHERE nv.ma_nhan_vien = ?";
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

    public boolean capNhat(NhanVienKho nvk) throws SQLException {
        String sqlNv = "UPDATE nhan_vien SET ho_ten = ?, so_dien_thoai = ?, ngay_vao_lam = ?, trang_thai = ? "
                + "WHERE ma_nhan_vien = ?";
        String sqlNvk = "UPDATE nhan_vien_kho SET cong_viec_chinh = ?, ma_thu_kho_quan_ly = ? "
                + "WHERE ma_nhan_vien = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psNv = conn.prepareStatement(sqlNv);
                 PreparedStatement psNvk = conn.prepareStatement(sqlNvk)) {
                psNv.setString(1, nvk.getHoTen());
                psNv.setString(2, nvk.getSoDienThoai());
                psNv.setDate(3, Date.valueOf(nvk.getNgayVaoLam()));
                psNv.setString(4, nvk.getTrangThai());
                psNv.setString(5, nvk.getMaNhanVien());
                int r1 = psNv.executeUpdate();

                psNvk.setString(1, nvk.getCongViecChinh());
                psNvk.setString(2, nvk.getMaThuKhoQuanLy());
                psNvk.setString(3, nvk.getMaNhanVien());
                int r2 = psNvk.executeUpdate();

                conn.commit();
                return r1 > 0 && r2 > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private NhanVienKho mapRow(ResultSet rs) throws SQLException {
        Date ngayVaoLam = rs.getDate("ngay_vao_lam");
        return new NhanVienKho(
                rs.getString("ma_nhan_vien"),
                rs.getString("ho_ten"),
                rs.getString("so_dien_thoai"),
                ngayVaoLam != null ? ngayVaoLam.toLocalDate() : null,
                rs.getString("trang_thai"),
                rs.getString("cong_viec_chinh"),
                rs.getString("ma_thu_kho_quan_ly")
        );
    }
}
