package quanlykho.dao;

import quanlykho.model.ChiTietPhieuNhap;
import quanlykho.model.PhieuNhap;
import quanlykho.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PhieuNhapDAO {

    public String taoPhieuNhap(PhieuNhap phieuNhap) throws SQLException {
        kiemTraPhieuNhapMoi(phieuNhap);
        String sql = """
                INSERT INTO phieu_nhap
                    (ma_phieu_nhap, ngay_nhap, ma_nha_cung_cap, ma_nhan_vien_lap, ma_chung_tu, trang_thai)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String maPhieuNhap = phieuNhap.getMaPhieuNhap().trim();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, maPhieuNhap);
                    ps.setDate(2, java.sql.Date.valueOf(phieuNhap.getNgayNhap()));
                    ps.setString(3, phieuNhap.getMaNhaCungCap());
                    ps.setString(4, phieuNhap.getMaNhanVienLap());
                    ps.setString(5, phieuNhap.getMaChungTu());
                    ps.setString(6, PhieuNhap.CHO_DUYET);
                    ps.executeUpdate();
                }

                for (ChiTietPhieuNhap chiTiet : phieuNhap.getChiTiet()) {
                    chiTiet.setMaPhieuNhap(maPhieuNhap);
                    ChiTietPhieuNhapDAO.them(conn, chiTiet);
                }
                conn.commit();
                return maPhieuNhap;
            } catch (SQLException | RuntimeException e) {
                rollback(conn, e);
                throw e;
            }
        }
    }

    public List<PhieuNhap> layDanhSach() throws SQLException {
        String sql = """
                SELECT ma_phieu_nhap, ngay_nhap, ma_nha_cung_cap, ma_nhan_vien_lap, ma_chung_tu, trang_thai
                FROM phieu_nhap
                ORDER BY ngay_nhap DESC, ma_phieu_nhap DESC
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<PhieuNhap> danhSach = new ArrayList<>();
            while (rs.next()) {
                danhSach.add(docPhieuNhap(rs));
            }
            return danhSach;
        }
    }

    public Optional<PhieuNhap> timTheoMa(String maPhieuNhap) throws SQLException {
        String sql = """
                SELECT ma_phieu_nhap, ngay_nhap, ma_nha_cung_cap, ma_nhan_vien_lap, ma_chung_tu, trang_thai
                FROM phieu_nhap
                WHERE ma_phieu_nhap = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhieuNhap);
            PhieuNhap phieuNhap;
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                phieuNhap = docPhieuNhap(rs);
            }
            for (ChiTietPhieuNhap chiTiet : ChiTietPhieuNhapDAO.layTheoPhieuNhap(conn, maPhieuNhap)) {
                phieuNhap.themChiTiet(chiTiet);
            }
            return Optional.of(phieuNhap);
        }
    }

    public boolean duyetPhieuNhap(String maPhieuNhap) throws SQLException {
        String sql = """
                UPDATE phieu_nhap
                SET trang_thai = ?
                WHERE ma_phieu_nhap = ? AND trang_thai = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PhieuNhap.DA_DUYET);
            ps.setString(2, maPhieuNhap);
            ps.setString(3, PhieuNhap.CHO_DUYET);
            return ps.executeUpdate() == 1;
        }
    }

    public void xacNhanNhapKho(String maPhieuNhap) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String trangThai;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT trang_thai FROM phieu_nhap WHERE ma_phieu_nhap = ? FOR UPDATE")) {
                    ps.setString(1, maPhieuNhap);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Không tìm thấy phiếu nhập mã " + maPhieuNhap + ".");
                        }
                        trangThai = rs.getString("trang_thai");
                    }
                }
                if (!PhieuNhap.DA_DUYET.equals(trangThai)) {
                    throw new IllegalStateException("Chỉ phiếu đã duyệt mới được xác nhận nhập kho.");
                }

                List<ChiTietPhieuNhap> chiTiet = ChiTietPhieuNhapDAO.layTheoPhieuNhap(conn, maPhieuNhap);
                if (chiTiet.isEmpty()) {
                    throw new IllegalStateException("Phiếu nhập không có chi tiết hàng hóa.");
                }
                for (ChiTietPhieuNhap dong : chiTiet) {
                    if (!dong.kiemTraSoLuongVaDonGia()) {
                        throw new IllegalStateException("Phiếu nhập có chi tiết không hợp lệ.");
                    }
                }
                List<String> maSanPhamCanKhoa = chiTiet.stream()
                        .map(ChiTietPhieuNhap::getMaSanPham)
                        .distinct()
                        .sorted()
                        .toList();
                for (String maSanPham : maSanPhamCanKhoa) {
                    ChiTietPhieuNhapDAO.khoaSanPham(conn, maSanPham);
                }
                for (ChiTietPhieuNhap dong : chiTiet) {
                    ChiTietPhieuNhapDAO.taoHoacCapNhatTonKho(conn, dong);
                }

                try (PreparedStatement ps = conn.prepareStatement("""
                        UPDATE phieu_nhap
                        SET trang_thai = ?
                        WHERE ma_phieu_nhap = ? AND trang_thai = ?
                        """)) {
                    ps.setString(1, PhieuNhap.DA_HOAN_TAT);
                    ps.setString(2, maPhieuNhap);
                    ps.setString(3, PhieuNhap.DA_DUYET);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Trạng thái phiếu nhập đã thay đổi; không thể xác nhận.");
                    }
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(conn, e);
                throw e;
            }
        }
    }

    private static void kiemTraPhieuNhapMoi(PhieuNhap phieuNhap) {
        if (phieuNhap == null || phieuNhap.getNgayNhap() == null
                || phieuNhap.getMaPhieuNhap() == null || phieuNhap.getMaPhieuNhap().isBlank()
                || phieuNhap.getMaNhaCungCap() == null || phieuNhap.getMaNhaCungCap().isBlank()
                || phieuNhap.getMaNhanVienLap() == null || phieuNhap.getMaNhanVienLap().isBlank()
                || phieuNhap.getChiTiet().isEmpty()) {
            throw new IllegalArgumentException("Phiếu nhập phải có ngày, nhà cung cấp, nhân viên lập và ít nhất một dòng hàng.");
        }
        if (phieuNhap.getTrangThai() != null
                && !PhieuNhap.CHO_DUYET.equals(phieuNhap.getTrangThai())) {
            throw new IllegalArgumentException("Phiếu mới phải ở trạng thái Chờ duyệt.");
        }
        for (ChiTietPhieuNhap chiTiet : phieuNhap.getChiTiet()) {
            if (!chiTiet.kiemTraSoLuongVaDonGia()) {
                throw new IllegalArgumentException("Chi tiết phiếu nhập không hợp lệ.");
            }
        }
    }

    private static PhieuNhap docPhieuNhap(ResultSet rs) throws SQLException {
        java.sql.Date ngayNhap = rs.getDate("ngay_nhap");
        return new PhieuNhap(
                rs.getString("ma_phieu_nhap"),
                ngayNhap == null ? null : ngayNhap.toLocalDate(),
                rs.getString("ma_nha_cung_cap"),
                rs.getString("ma_nhan_vien_lap"),
                rs.getString("ma_chung_tu"),
                rs.getString("trang_thai"));
    }

    private static void rollback(Connection conn, Exception original) {
        try {
            conn.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }

}
