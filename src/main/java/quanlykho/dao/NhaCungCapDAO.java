package quanlykho.dao;

import quanlykho.model.NhaCungCap;
import quanlykho.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NhaCungCapDAO {

    public List<NhaCungCap> layDanhSach() throws SQLException {
        String sql = """
                SELECT ma_nha_cung_cap, ten_nha_cung_cap, so_dien_thoai, email, dia_chi
                FROM nha_cung_cap
                ORDER BY ten_nha_cung_cap
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<NhaCungCap> danhSach = new ArrayList<>();
            while (rs.next()) {
                danhSach.add(docNhaCungCap(rs));
            }
            return danhSach;
        }
    }

    public Optional<NhaCungCap> timTheoMa(String maNhaCungCap) throws SQLException {
        String sql = """
                SELECT ma_nha_cung_cap, ten_nha_cung_cap, so_dien_thoai, email, dia_chi
                FROM nha_cung_cap
                WHERE ma_nha_cung_cap = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhaCungCap);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(docNhaCungCap(rs)) : Optional.empty();
            }
        }
    }

    public String them(NhaCungCap nhaCungCap) throws SQLException {
        kiemTra(nhaCungCap);
        String sql = """
                INSERT INTO nha_cung_cap (ma_nha_cung_cap, ten_nha_cung_cap, so_dien_thoai, email, dia_chi)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maBatBuoc(nhaCungCap.getMaNhaCungCap(), "Mã nhà cung cấp"));
            ps.setString(2, nhaCungCap.getTenNhaCungCap().trim());
            ps.setString(3, chuanHoa(nhaCungCap.getSoDienThoai()));
            ps.setString(4, chuanHoa(nhaCungCap.getEmail()));
            ps.setString(5, nhaCungCap.getDiaChi().trim());
            ps.executeUpdate();
            return nhaCungCap.getMaNhaCungCap().trim();
        }
    }

    public boolean capNhat(NhaCungCap nhaCungCap) throws SQLException {
        kiemTra(nhaCungCap);
        if (nhaCungCap.getMaNhaCungCap() == null || nhaCungCap.getMaNhaCungCap().isBlank()) {
            throw new IllegalArgumentException("Thiếu mã nhà cung cấp.");
        }
        String sql = """
                UPDATE nha_cung_cap
                SET ten_nha_cung_cap = ?, so_dien_thoai = ?, email = ?, dia_chi = ?
                WHERE ma_nha_cung_cap = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nhaCungCap.getTenNhaCungCap().trim());
            ps.setString(2, chuanHoa(nhaCungCap.getSoDienThoai()));
            ps.setString(3, chuanHoa(nhaCungCap.getEmail()));
            ps.setString(4, nhaCungCap.getDiaChi().trim());
            ps.setString(5, nhaCungCap.getMaNhaCungCap());
            return ps.executeUpdate() == 1;
        }
    }

    private static NhaCungCap docNhaCungCap(ResultSet rs) throws SQLException {
        return new NhaCungCap(
                rs.getString("ma_nha_cung_cap"),
                rs.getString("ten_nha_cung_cap"),
                rs.getString("so_dien_thoai"),
                rs.getString("email"),
                rs.getString("dia_chi"));
    }

    private static void kiemTra(NhaCungCap nhaCungCap) {
        if (nhaCungCap == null || !nhaCungCap.kiemTraThongTinHopLe()) {
            throw new IllegalArgumentException("Thông tin nhà cung cấp không hợp lệ.");
        }
    }

    private static String maBatBuoc(String ma, String tenTruong) {
        if (ma == null || ma.isBlank()) {
            throw new IllegalArgumentException(tenTruong + " không được để trống.");
        }
        return ma.trim();
    }

    private static String chuanHoa(String giaTri) {
        return giaTri == null || giaTri.isBlank() ? null : giaTri.trim();
    }
}
