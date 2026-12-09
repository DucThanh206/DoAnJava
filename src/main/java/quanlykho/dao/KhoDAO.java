package quanlykho.dao;

import quanlykho.model.Kho;
import quanlykho.model.ViTriKe;
import quanlykho.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhoDAO {
    public boolean capNhatThongTin(Kho kho) {
        String sql = "UPDATE kho SET ten_kho=?, dia_chi=? WHERE ma_kho=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kho.getTenKho());
            ps.setString(2, kho.getDiaChi());
            ps.setString(3, kho.getMaKho());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<ViTriKe> layDanhSachViTri(String maKho) {
        List<ViTriKe> list = new ArrayList<>();
        String sql = "SELECT * FROM vi_tri_ke WHERE ma_kho=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKho);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new ViTriKe(
                        rs.getString("ma_vi_tri"),
                        rs.getString("ma_kho"),
                        rs.getString("day_ke"),
                        rs.getInt("tang"),
                        rs.getString("loai_bao_quan"),
                        rs.getString("trang_thai")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> origin/tv3-len-ke
