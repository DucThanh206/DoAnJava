package quanlykho.dao;

import quanlykho.model.ChungTuOCR;
import quanlykho.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** DAO cho bảng chung_tu_ocr. */
public class ChungTuOCRDAO {
    public String taoMaChungTu() {
        return "OCR" + UUID.randomUUID().toString().replace("-", "").substring(0, 17).toUpperCase();
    }

    public boolean them(ChungTuOCR chungTu) throws SQLException {
        String sql = "INSERT INTO chung_tu_ocr "
                + "(ma_chung_tu, ten_file_anh, ngay_tai_len, noi_dung_nhan_dang, trang_thai) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, chungTu.getMaChungTu());
            ps.setString(2, chungTu.getTenFileAnh());
            ps.setTimestamp(3, Timestamp.valueOf(chungTu.getNgayTaiLen()));
            ps.setString(4, chungTu.getNoiDungNhanDang());
            ps.setString(5, chungTu.getTrangThai());
            return ps.executeUpdate() == 1;
        }
    }

    public ChungTuOCR timTheoMa(String maChungTu) throws SQLException {
        String sql = "SELECT * FROM chung_tu_ocr WHERE ma_chung_tu = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maChungTu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<ChungTuOCR> layTatCa() throws SQLException {
        String sql = "SELECT * FROM chung_tu_ocr ORDER BY ngay_tai_len DESC";
        List<ChungTuOCR> ds = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(map(rs));
        }
        return ds;
    }

    public boolean capNhatNoiDung(String maChungTu, String noiDung) throws SQLException {
        String sql = "UPDATE chung_tu_ocr SET noi_dung_nhan_dang = ? WHERE ma_chung_tu = ? "
                + "AND trang_thai = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noiDung);
            ps.setString(2, maChungTu);
            ps.setString(3, ChungTuOCR.CHO_XAC_NHAN);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean capNhatTrangThai(String maChungTu, String trangThaiMoi) throws SQLException {
        String sql = "UPDATE chung_tu_ocr SET trang_thai = ? WHERE ma_chung_tu = ? "
                + "AND trang_thai = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThaiMoi);
            ps.setString(2, maChungTu);
            ps.setString(3, ChungTuOCR.CHO_XAC_NHAN);
            return ps.executeUpdate() == 1;
        }
    }

    private ChungTuOCR map(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("ngay_tai_len");
        LocalDateTime ngay = ts == null ? null : ts.toLocalDateTime();
        return new ChungTuOCR(rs.getString("ma_chung_tu"), rs.getString("ten_file_anh"),
                ngay, rs.getString("noi_dung_nhan_dang"), rs.getString("trang_thai"));
    }
}
