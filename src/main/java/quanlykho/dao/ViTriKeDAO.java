package quanlykho.dao;

import quanlykho.util.DBConnection;
import java.sql.*;

public class ViTriKeDAO {
    public boolean capNhatTrangThai(String maViTri, String trangThai) {
        String sql = "UPDATE vi_tri_ke SET trang_thai=? WHERE ma_vi_tri=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setString(2, maViTri);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean kiemTraPhuHopBaoQuan(String maViTri, String yeuCauBaoQuan) {
        String sql = "SELECT loai_bao_quan FROM vi_tri_ke WHERE ma_vi_tri=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maViTri);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String loaiKe = rs.getString("loai_bao_quan");
                return loaiKe != null && loaiKe.equalsIgnoreCase(yeuCauBaoQuan);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> origin/tv3-len-ke
