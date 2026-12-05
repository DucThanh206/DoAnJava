package quanlykho.dao;

import quanlykho.model.ThuKho;
import quanlykho.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác với bảng thu_kho (kết hợp nhan_vien bằng transaction).
 * Người phụ trách: TV5.
 */
public class ThuKhoDAO {

    public boolean them(ThuKho tk) throws SQLException {
        String sqlNv = "INSERT INTO nhan_vien (ma_nhan_vien, ho_ten, so_dien_thoai, ngay_vao_lam, trang_thai) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlTk = "INSERT INTO thu_kho (ma_nhan_vien, ngay_bo_nhiem, ma_kho_phu_trach) "
                + "VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psNv = conn.prepareStatement(sqlNv);
                 PreparedStatement psTk = conn.prepareStatement(sqlTk)) {
                psNv.setString(1, tk.getMaNhanVien());
                psNv.setString(2, tk.getHoTen());
                psNv.setString(3, tk.getSoDienThoai());
                psNv.setDate(4, Date.valueOf(tk.getNgayVaoLam()));
                psNv.setString(5, tk.getTrangThai());
                psNv.executeUpdate();

                psTk.setString(1, tk.getMaNhanVien());
                psTk.setDate(2, Date.valueOf(tk.getNgayBoNhiem()));
                psTk.setString(3, tk.getMaKhoPhuTrach());
                psTk.executeUpdate();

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

    public List<ThuKho> layTatCa() throws SQLException {
        String sql = "SELECT nv.ma_nhan_vien, nv.ho_ten, nv.so_dien_thoai, nv.ngay_vao_lam, nv.trang_thai, "
                + "tk.ngay_bo_nhiem, tk.ma_kho_phu_trach "
                + "FROM thu_kho tk JOIN nhan_vien nv ON tk.ma_nhan_vien = nv.ma_nhan_vien "
                + "ORDER BY nv.ma_nhan_vien";
        List<ThuKho> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(mapRow(rs));
            }
        }
        return ds;
    }

    public ThuKho timTheoMa(String maNhanVien) throws SQLException {
        String sql = "SELECT nv.ma_nhan_vien, nv.ho_ten, nv.so_dien_thoai, nv.ngay_vao_lam, nv.trang_thai, "
                + "tk.ngay_bo_nhiem, tk.ma_kho_phu_trach "
                + "FROM thu_kho tk JOIN nhan_vien nv ON tk.ma_nhan_vien = nv.ma_nhan_vien "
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

    public boolean capNhat(ThuKho tk) throws SQLException {
        String sqlNv = "UPDATE nhan_vien SET ho_ten = ?, so_dien_thoai = ?, ngay_vao_lam = ?, trang_thai = ? "
                + "WHERE ma_nhan_vien = ?";
        String sqlTk = "UPDATE thu_kho SET ngay_bo_nhiem = ?, ma_kho_phu_trach = ? "
                + "WHERE ma_nhan_vien = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psNv = conn.prepareStatement(sqlNv);
                 PreparedStatement psTk = conn.prepareStatement(sqlTk)) {
                psNv.setString(1, tk.getHoTen());
                psNv.setString(2, tk.getSoDienThoai());
                psNv.setDate(3, Date.valueOf(tk.getNgayVaoLam()));
                psNv.setString(4, tk.getTrangThai());
                psNv.setString(5, tk.getMaNhanVien());
                int r1 = psNv.executeUpdate();

                psTk.setDate(1, Date.valueOf(tk.getNgayBoNhiem()));
                psTk.setString(2, tk.getMaKhoPhuTrach());
                psTk.setString(3, tk.getMaNhanVien());
                int r2 = psTk.executeUpdate();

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

    public boolean tonTai(String maNhanVien) throws SQLException {
        String sql = "SELECT 1 FROM thu_kho WHERE ma_nhan_vien = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanVien);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private ThuKho mapRow(ResultSet rs) throws SQLException {
        Date ngayVaoLam = rs.getDate("ngay_vao_lam");
        Date ngayBoNhiem = rs.getDate("ngay_bo_nhiem");
        return new ThuKho(
                rs.getString("ma_nhan_vien"),
                rs.getString("ho_ten"),
                rs.getString("so_dien_thoai"),
                ngayVaoLam != null ? ngayVaoLam.toLocalDate() : null,
                rs.getString("trang_thai"),
                ngayBoNhiem != null ? ngayBoNhiem.toLocalDate() : null,
                rs.getString("ma_kho_phu_trach")
        );
    }
}
