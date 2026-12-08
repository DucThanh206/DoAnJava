package quanlykho.service;

import quanlykho.dao.PhieuXuatDAO;
import quanlykho.model.NhanVienKho;
import quanlykho.model.PhieuXuat;
import quanlykho.model.ThuKho;

import java.sql.SQLException;

public class XuatHangService {

    private final PhieuXuatDAO phieuXuatDAO = new PhieuXuatDAO();

    public void taoPhieuXuat(PhieuXuat phieu) throws SQLException {
        if (phieu.getMaPhieuXuat() == null || phieu.getMaPhieuXuat().isBlank()
                || phieu.getNgayXuat() == null
                || phieu.getMaNhanVienLap() == null || phieu.getMaNhanVienLap().isBlank()
                || phieu.getNguoiNhan() == null || phieu.getNguoiNhan().isBlank()) {
            throw new IllegalArgumentException("Thông tin phiếu xuất không được để trống.");
        }
        if (phieu.getDanhSachChiTiet().isEmpty()) {
            throw new IllegalArgumentException("Phiếu xuất phải có ít nhất một dòng hàng.");
        }
        if (!phieu.kiemTraDuTonKho()) {
            throw new IllegalArgumentException("Số lượng xuất không hợp lệ hoặc tồn kho không đủ.");
        }
        phieuXuatDAO.them(phieu);
    }

    public boolean duyetPhieuXuat(ThuKho thuKho, PhieuXuat phieu) {
        if (thuKho == null || phieu == null || thuKho.getMaNhanVien() == null) {
            return false;
        }
        try {
            if (!phieuXuatDAO.laThuKho(thuKho.getMaNhanVien())) {
                return false;
            }
            return phieuXuatDAO.duyetPhieuXuat(phieu.getMaPhieuXuat());
        } catch (SQLException e) {
            System.err.println("Lỗi duyệt phiếu: " + e.getMessage());
            return false;
        }
    }

    public boolean thucHienXuatHang(NhanVienKho nhanVienKho, PhieuXuat phieu) {
        if (nhanVienKho == null || phieu == null
                || !"Đã duyệt".equalsIgnoreCase(phieu.getTrangThai())) {
            return false;
        }
        try {
            return phieuXuatDAO.laNhanVienKho(nhanVienKho.getMaNhanVien());
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean kiemTraDuTonKho(PhieuXuat phieu) {
        try {
            return phieu != null && phieuXuatDAO.kiemTraDuTonKho(phieu);
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean xacNhanXuatKho(PhieuXuat phieu) {
        try {
            return phieu != null && phieuXuatDAO.xacNhanXuatKho(phieu.getMaPhieuXuat());
        } catch (SQLException e) {
            System.err.println("Lỗi xác nhận xuất kho: " + e.getMessage());
            return false;
        }
    }
}
