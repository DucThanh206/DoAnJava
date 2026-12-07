package quanlykho.service;

import quanlykho.dao.PhieuNhapDAO;
import quanlykho.model.PhieuNhap;

import java.sql.SQLException;

public class PhieuNhapService {

    private final PhieuNhapDAO phieuNhapDAO;

    public PhieuNhapService() {
        this(new PhieuNhapDAO());
    }

    public PhieuNhapService(PhieuNhapDAO phieuNhapDAO) {
        this.phieuNhapDAO = phieuNhapDAO;
    }

    public String taoPhieuNhap(PhieuNhap phieuNhap) throws SQLException {
        return phieuNhapDAO.taoPhieuNhap(phieuNhap);
    }

    public void duyetPhieuNhap(String maPhieuNhap) throws SQLException {
        if (!phieuNhapDAO.duyetPhieuNhap(maPhieuNhap)) {
            throw new IllegalStateException("Không tìm thấy phiếu đang chờ duyệt với mã " + maPhieuNhap + ".");
        }
    }

    public void tiepNhanHang(String maPhieuNhap) throws SQLException {
        phieuNhapDAO.xacNhanNhapKho(maPhieuNhap);
    }
}
