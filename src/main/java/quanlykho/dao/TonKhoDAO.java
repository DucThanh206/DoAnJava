package quanlykho.dao;

import quanlykho.model.TonKho;
import quanlykho.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TonKhoDAO {

    // 1. Tìm theo sản phẩm và hạn sử dụng
    public TonKho timTheoSanPhamVaHan(String maSanPham, java.util.Date hanSuDung) {
        String sql = "SELECT * FROM ton_kho WHERE ma_san_pham = ? AND han_su_dung = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham);
            ps.setDate(2, hanSuDung != null ? new java.sql.Date(hanSuDung.getTime()) : null);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToTonKho(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // 2. Tạo mới tồn kho
    public boolean taoMoi(TonKho tk) {
        String sql = "INSERT INTO ton_kho (ma_ton_kho, ma_san_pham, ma_vi_tri, so_luong, han_su_dung) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tk.getMaTonKho());
            ps.setString(2, tk.getMaSanPham());
            ps.setString(3, tk.getMaViTri()); // Có thể null
            ps.setInt(4, tk.getSoLuong());
            ps.setDate(5, tk.getHanSuDung() != null ? new java.sql.Date(tk.getHanSuDung().getTime()) : null);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 3. Cộng/trừ số lượng (chặn âm)
    public boolean capNhatSoLuong(String maTonKho, int delta) {
        String sql = "UPDATE ton_kho SET so_luong = so_luong + ? WHERE ma_ton_kho = ? AND so_luong + ? >= 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setString(2, maTonKho);
            ps.setInt(3, delta);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. Cập nhật vị trí
    public boolean capNhatViTri(String maTonKho, String maViTri) {
        String sql = "UPDATE ton_kho SET ma_vi_tri = ? WHERE ma_ton_kho = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maViTri);
            ps.setString(2, maTonKho);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 5. Đếm hàng còn tại một vị trí
    public int demHangTaiViTri(String maViTri) {
        String sql = "SELECT SUM(so_luong) FROM ton_kho WHERE ma_vi_tri = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maViTri);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 6. Tổng số lượng theo sản phẩm
    public int tongSoLuongTheoSanPham(String maSanPham) {
        String sql = "SELECT SUM(so_luong) FROM ton_kho WHERE ma_san_pham = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 7. Danh sách tồn theo kho và vị trí
    public List<TonKho> layDanhSachTonTheoKho(String maKho) {
        List<TonKho> list = new ArrayList<>();
        String sql = "SELECT tk.* FROM ton_kho tk JOIN vi_tri_ke v ON tk.ma_vi_tri = v.ma_vi_tri WHERE v.ma_kho = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKho);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToTonKho(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 8. Tồn sắp hết hạn (trong vòng 30 ngày)
    public List<TonKho> layTonSapHetHan() {
        List<TonKho> list = new ArrayList<>();
        String sql = "SELECT * FROM ton_kho WHERE han_su_dung BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToTonKho(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 9. Tồn đã hết hạn
    public List<TonKho> layTonDaHetHan() {
        List<TonKho> list = new ArrayList<>();
        String sql = "SELECT * FROM ton_kho WHERE han_su_dung < CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToTonKho(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Hàm phụ trợ map dữ liệu (viết 1 lần dùng cho nhiều hàm)
    private TonKho mapResultSetToTonKho(ResultSet rs) throws SQLException {
        return new TonKho(
                rs.getString("ma_ton_kho"),
                rs.getString("ma_san_pham"),
                rs.getString("ma_vi_tri"),
                rs.getInt("so_luong"),
                rs.getDate("han_su_dung")
        );
    }
}