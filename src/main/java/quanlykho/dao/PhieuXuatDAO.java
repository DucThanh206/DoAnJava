package quanlykho.dao;

import quanlykho.model.ChiTietPhieuXuat;
import quanlykho.model.PhieuXuat;
import quanlykho.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PhieuXuatDAO {

    public void them(PhieuXuat phieu) throws SQLException {
        String sqlPhieu = "INSERT INTO phieu_xuat "
                + "(ma_phieu_xuat, ngay_xuat, ma_nhan_vien_lap, nguoi_nhan, trang_thai) "
                + "VALUES (?, ?, ?, ?, 'Chờ duyệt')";
        String sqlChiTiet = "INSERT INTO chi_tiet_phieu_xuat "
                + "(ma_chi_tiet, ma_phieu_xuat, ma_ton_kho, so_luong_xuat) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psPhieu = conn.prepareStatement(sqlPhieu);
                 PreparedStatement psChiTiet = conn.prepareStatement(sqlChiTiet)) {
                psPhieu.setString(1, phieu.getMaPhieuXuat());
                psPhieu.setDate(2, Date.valueOf(phieu.getNgayXuat()));
                psPhieu.setString(3, phieu.getMaNhanVienLap());
                psPhieu.setString(4, phieu.getNguoiNhan());
                psPhieu.executeUpdate();

                for (ChiTietPhieuXuat ct : phieu.getDanhSachChiTiet()) {
                    psChiTiet.setString(1, "CTPX" + UUID.randomUUID().toString().substring(0, 8));
                    psChiTiet.setString(2, phieu.getMaPhieuXuat());
                    psChiTiet.setString(3, ct.getMaTonKho());
                    psChiTiet.setInt(4, ct.getSoLuongXuat());
                    psChiTiet.addBatch();
                }
                psChiTiet.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean laThuKho(String maNhanVien) throws SQLException {
        String sql = "SELECT 1 FROM thu_kho WHERE ma_nhan_vien=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanVien);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean laNhanVienKho(String maNhanVien) throws SQLException {
        String sql = "SELECT 1 FROM nhan_vien_kho WHERE ma_nhan_vien=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanVien);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean duyetPhieuXuat(String maPhieuXuat) throws SQLException {
        String sql = "UPDATE phieu_xuat SET trang_thai='Đã duyệt' "
                + "WHERE ma_phieu_xuat=? AND trang_thai='Chờ duyệt'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhieuXuat);
            return ps.executeUpdate() > 0;
        }
    }

    public List<String[]> layTonKhoCoHang() throws SQLException {
        String sql = "SELECT tk.ma_ton_kho, tk.ma_san_pham, sp.ten_san_pham, "
                + "tk.ma_vi_tri, tk.so_luong, tk.han_su_dung "
                + "FROM ton_kho tk JOIN san_pham sp ON tk.ma_san_pham=sp.ma_san_pham "
                + "WHERE tk.so_luong > 0 ORDER BY tk.ma_ton_kho";
        List<String[]> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new String[]{
                        rs.getString("ma_ton_kho"),
                        rs.getString("ma_san_pham"),
                        rs.getString("ten_san_pham"),
                        rs.getString("ma_vi_tri"),
                        String.valueOf(rs.getInt("so_luong")),
                        rs.getDate("han_su_dung") == null ? "-" : rs.getDate("han_su_dung").toString()
                });
            }
        }
        return ds;
    }

    public List<PhieuXuat> layTatCa() throws SQLException {
        String sql = "SELECT ma_phieu_xuat, ngay_xuat, ma_nhan_vien_lap, nguoi_nhan, trang_thai "
                + "FROM phieu_xuat ORDER BY ngay_xuat DESC";
        List<PhieuXuat> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Date ngay = rs.getDate("ngay_xuat");
                ds.add(new PhieuXuat(
                        rs.getString("ma_phieu_xuat"),
                        ngay == null ? null : ngay.toLocalDate(),
                        rs.getString("ma_nhan_vien_lap"),
                        rs.getString("nguoi_nhan"),
                        rs.getString("trang_thai")
                ));
            }
        }
        return ds;
    }

    public List<ChiTietPhieuXuat> layChiTiet(String maPhieuXuat) throws SQLException {
        String sql = "SELECT ma_chi_tiet, ma_phieu_xuat, ma_ton_kho, so_luong_xuat "
                + "FROM chi_tiet_phieu_xuat WHERE ma_phieu_xuat=?";
        List<ChiTietPhieuXuat> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhieuXuat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new ChiTietPhieuXuat(
                            rs.getString("ma_chi_tiet"),
                            rs.getString("ma_phieu_xuat"),
                            rs.getString("ma_ton_kho"),
                            rs.getInt("so_luong_xuat")
                    ));
                }
            }
        }
        return ds;
    }

    public boolean xacNhanXuatKho(String maPhieuXuat) throws SQLException {
        String sqlPhieu = "SELECT trang_thai FROM phieu_xuat WHERE ma_phieu_xuat=? FOR UPDATE";
        String sqlChiTiet = "SELECT ma_ton_kho, SUM(so_luong_xuat) AS tong_xuat "
                + "FROM chi_tiet_phieu_xuat WHERE ma_phieu_xuat=? GROUP BY ma_ton_kho";
        String sqlTonKho = "SELECT ma_vi_tri, so_luong FROM ton_kho WHERE ma_ton_kho=? FOR UPDATE";
        String sqlCapNhatKe = "UPDATE vi_tri_ke SET trang_thai = "
                + "CASE WHEN EXISTS (SELECT 1 FROM ton_kho WHERE ma_vi_tri=? AND so_luong>0) "
                + "THEN 'Có hàng' ELSE 'Trống' END WHERE ma_vi_tri=?";
        String sqlHoanTat = "UPDATE phieu_xuat SET trang_thai='Đã hoàn tất' "
                + "WHERE ma_phieu_xuat=? AND trang_thai='Đã duyệt'";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String trangThai;
                try (PreparedStatement ps = conn.prepareStatement(sqlPhieu)) {
                    ps.setString(1, maPhieuXuat);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Không tìm thấy phiếu xuất.");
                        }
                        trangThai = rs.getString("trang_thai");
                    }
                }
                if (!"Đã duyệt".equalsIgnoreCase(trangThai)) {
                    throw new SQLException("Phiếu xuất chưa được thủ kho duyệt.");
                }

                Map<String, Integer> tongTheoTon = new LinkedHashMap<>();
                try (PreparedStatement ps = conn.prepareStatement(sqlChiTiet)) {
                    ps.setString(1, maPhieuXuat);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            tongTheoTon.put(rs.getString("ma_ton_kho"), rs.getInt("tong_xuat"));
                        }
                    }
                }
                if (tongTheoTon.isEmpty()) {
                    throw new SQLException("Phiếu xuất chưa có chi tiết.");
                }

                Map<String, String> viTriTheoTon = new LinkedHashMap<>();
                for (Map.Entry<String, Integer> item : tongTheoTon.entrySet()) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlTonKho)) {
                        ps.setString(1, item.getKey());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Không tìm thấy mã tồn kho " + item.getKey());
                            }
                            int soLuongTon = rs.getInt("so_luong");
                            if (soLuongTon < item.getValue()) {
                                throw new SQLException("Mã tồn kho " + item.getKey()
                                        + " không đủ hàng. Tồn: " + soLuongTon
                                        + ", cần xuất: " + item.getValue());
                            }
                            viTriTheoTon.put(item.getKey(), rs.getString("ma_vi_tri"));
                        }
                    }
                }

                for (Map.Entry<String, Integer> item : tongTheoTon.entrySet()) {
                    ChiTietPhieuXuat dongXuat = new ChiTietPhieuXuat(
                            null, maPhieuXuat, item.getKey(), item.getValue());
                    if (!dongXuat.truSoLuongTon(conn)) {
                        throw new SQLException("Không thể cập nhật tồn kho " + item.getKey());
                    }
                }

                for (String maViTri : viTriTheoTon.values()) {
                    if (maViTri == null) {
                        continue;
                    }
                    try (PreparedStatement ps = conn.prepareStatement(sqlCapNhatKe)) {
                        ps.setString(1, maViTri);
                        ps.setString(2, maViTri);
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlHoanTat)) {
                    ps.setString(1, maPhieuXuat);
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Không thể cập nhật trạng thái phiếu xuất.");
                    }
                }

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

    public boolean kiemTraDuTonKho(PhieuXuat phieu) throws SQLException {
        String sql = "SELECT so_luong FROM ton_kho WHERE ma_ton_kho=?";
        Map<String, Integer> tongTheoTon = new LinkedHashMap<>();
        for (ChiTietPhieuXuat ct : phieu.getDanhSachChiTiet()) {
            if (!ct.kiemTraSoLuongXuat()) {
                return false;
            }
            tongTheoTon.merge(ct.getMaTonKho(), ct.getSoLuongXuat(), Integer::sum);
        }

        try (Connection conn = DBConnection.getConnection()) {
            for (Map.Entry<String, Integer> item : tongTheoTon.entrySet()) {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, item.getKey());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || rs.getInt("so_luong") < item.getValue()) {
                            return false;
                        }
                    }
                }
            }
        }
        return !tongTheoTon.isEmpty();
    }
}
