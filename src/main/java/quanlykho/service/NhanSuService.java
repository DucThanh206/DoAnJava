package quanlykho.service;

import quanlykho.dao.ChamCongDAO;
import quanlykho.dao.NhanVienDAO;
import quanlykho.dao.NhanVienKhoDAO;
import quanlykho.dao.ThuKhoDAO;
import quanlykho.model.ChamCong;
import quanlykho.model.NhanVien;
import quanlykho.model.NhanVienKho;
import quanlykho.model.ThuKho;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Xử lý nghiệp vụ quản lý nhân sự tại kho và chấm công.
 * Người phụ trách: TV5.
 */
public class NhanSuService {

    private static final LocalTime GIO_CHUAN_VAO = LocalTime.of(8, 0);
    private static final LocalTime GIO_CHUAN_RA = LocalTime.of(17, 0);

    private final NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private final ThuKhoDAO thuKhoDAO = new ThuKhoDAO();
    private final NhanVienKhoDAO nhanVienKhoDAO = new NhanVienKhoDAO();
    private final ChamCongDAO chamCongDAO = new ChamCongDAO();

    public List<NhanVien> layTatCaNhanVien() throws SQLException {
        return nhanVienDAO.layTatCa();
    }

    public List<ThuKho> layTatCaThuKho() throws SQLException {
        return thuKhoDAO.layTatCa();
    }

    public List<NhanVienKho> layTatCaNhanVienKho() throws SQLException {
        return nhanVienKhoDAO.layTatCa();
    }

    public List<NhanVienKho> layNhanVienKhoTheoThuKho(String maThuKho) throws SQLException {
        return nhanVienKhoDAO.layTheoThuKho(maThuKho);
    }

    public NhanVien timNhanVienTheoMa(String maNhanVien) throws SQLException {
        return nhanVienDAO.timTheoMa(maNhanVien);
    }

    public ThuKho timThuKhoTheoMa(String maNhanVien) throws SQLException {
        return thuKhoDAO.timTheoMa(maNhanVien);
    }

    public NhanVienKho timNhanVienKhoTheoMa(String maNhanVien) throws SQLException {
        return nhanVienKhoDAO.timTheoMa(maNhanVien);
    }

    public List<NhanVien> timKiemNhanVien(String tuKhoa) throws SQLException {
        return nhanVienDAO.timKiem(tuKhoa);
    }

    public void themThuKho(ThuKho tk) throws SQLException {
        if (nhanVienDAO.tonTai(tk.getMaNhanVien())) {
            throw new IllegalArgumentException("Mã nhân viên '" + tk.getMaNhanVien() + "' đã tồn tại.");
        }
        if (!nhanVienDAO.tonTaiKho(tk.getMaKhoPhuTrach())) {
            throw new IllegalArgumentException("Mã kho '" + tk.getMaKhoPhuTrach() + "' không tồn tại trong hệ thống.");
        }
        if (tk.getNgayBoNhiem().isBefore(tk.getNgayVaoLam())) {
            throw new IllegalArgumentException("Ngày bổ nhiệm không thể trước ngày vào làm.");
        }
        thuKhoDAO.them(tk);
    }

    public void themNhanVienKho(NhanVienKho nvk) throws SQLException {
        if (nhanVienDAO.tonTai(nvk.getMaNhanVien())) {
            throw new IllegalArgumentException("Mã nhân viên '" + nvk.getMaNhanVien() + "' đã tồn tại.");
        }
        if (!thuKhoDAO.tonTai(nvk.getMaThuKhoQuanLy())) {
            throw new IllegalArgumentException("Mã thủ kho quản lý '" + nvk.getMaThuKhoQuanLy() + "' không tồn tại.");
        }
        nhanVienKhoDAO.them(nvk);
    }

    public void capNhatThuKho(ThuKho tk) throws SQLException {
        if (!thuKhoDAO.tonTai(tk.getMaNhanVien())) {
            throw new IllegalArgumentException("Không tìm thấy thủ kho '" + tk.getMaNhanVien() + "'.");
        }
        if (!nhanVienDAO.tonTaiKho(tk.getMaKhoPhuTrach())) {
            throw new IllegalArgumentException("Mã kho '" + tk.getMaKhoPhuTrach() + "' không tồn tại.");
        }
        if (tk.getNgayBoNhiem().isBefore(tk.getNgayVaoLam())) {
            throw new IllegalArgumentException("Ngày bổ nhiệm không thể trước ngày vào làm.");
        }
        thuKhoDAO.capNhat(tk);
    }

    public void capNhatNhanVienKho(NhanVienKho nvk) throws SQLException {
        if (nhanVienKhoDAO.timTheoMa(nvk.getMaNhanVien()) == null) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên kho '" + nvk.getMaNhanVien() + "'.");
        }
        if (!thuKhoDAO.tonTai(nvk.getMaThuKhoQuanLy())) {
            throw new IllegalArgumentException("Mã thủ kho quản lý '" + nvk.getMaThuKhoQuanLy() + "' không tồn tại.");
        }
        nhanVienKhoDAO.capNhat(nvk);
    }

    public boolean capNhatTrangThaiNhanVien(String maNhanVien, String trangThaiMoi) throws SQLException {
        if (!nhanVienDAO.tonTai(maNhanVien)) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên '" + maNhanVien + "'.");
        }
        return nhanVienDAO.capNhatTrangThai(maNhanVien, trangThaiMoi);
    }

    /**
     * Thủ kho phân công công việc chính (Nhập hàng / Xuất hàng / Sắp xếp kệ) cho Nhân viên kho.
     */
    public NhanVienKho phanCongCongViec(String maThuKho, String maNhanVienKho, String congViecChinh)
            throws SQLException {
        ThuKho tk = thuKhoDAO.timTheoMa(maThuKho);
        if (tk == null) {
            throw new IllegalArgumentException("Không tìm thấy thủ kho '" + maThuKho + "'.");
        }
        NhanVienKho nvk = nhanVienKhoDAO.timTheoMa(maNhanVienKho);
        if (nvk == null) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên kho '" + maNhanVienKho + "'.");
        }
        tk.phanCongCongViec(nvk, congViecChinh);
        nhanVienKhoDAO.capNhat(nvk);
        return nvk;
    }

    public ChamCong chamCongVao(String maChamCong, String maNhanVien, LocalDate ngayLam, LocalTime gioVao)
            throws SQLException {
        NhanVien nv = nhanVienDAO.timTheoMa(maNhanVien);
        if (nv == null) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên '" + maNhanVien + "'.");
        }
        if ("Nghỉ việc".equalsIgnoreCase(nv.getTrangThai()) || "Đã nghỉ".equalsIgnoreCase(nv.getTrangThai())) {
            throw new IllegalArgumentException("Nhân viên '" + maNhanVien + "' đã nghỉ việc, không thể chấm công.");
        }
        if (chamCongDAO.timTheoMa(maChamCong) != null) {
            throw new IllegalArgumentException("Mã chấm công '" + maChamCong + "' đã tồn tại.");
        }
        if (chamCongDAO.timTheoNhanVienVaNgay(maNhanVien, ngayLam) != null) {
            throw new IllegalArgumentException("Nhân viên '" + maNhanVien + "' đã chấm công vào ngày " + ngayLam + ".");
        }
        ChamCong cc = new ChamCong(maChamCong, maNhanVien, ngayLam, gioVao, null, null);
        cc.tinhTrangThai();
        chamCongDAO.them(cc);
        return cc;
    }

    public ChamCong chamCongRa(String maNhanVien, LocalDate ngayLam, LocalTime gioRa) throws SQLException {
        ChamCong cc = chamCongDAO.timTheoNhanVienVaNgay(maNhanVien, ngayLam);
        if (cc == null) {
            throw new IllegalArgumentException("Chưa có bản ghi chấm công vào cho nhân viên '"
                    + maNhanVien + "' ngày " + ngayLam + ".");
        }
        if (cc.getGioVao() != null && gioRa.isBefore(cc.getGioVao())) {
            throw new IllegalArgumentException("Giờ ra (" + gioRa + ") không thể trước giờ vào (" + cc.getGioVao() + ").");
        }
        boolean diTre = cc.getGioVao() != null && cc.getGioVao().isAfter(GIO_CHUAN_VAO);
        boolean veSom = gioRa.isBefore(GIO_CHUAN_RA);
        String trangThai;
        if (diTre && veSom) {
            trangThai = "Đi trễ - Về sớm";
        } else if (diTre) {
            trangThai = "Đi trễ";
        } else if (veSom) {
            trangThai = "Về sớm";
        } else {
            trangThai = "Đúng giờ";
        }
        chamCongDAO.capNhatGioRa(cc.getMaChamCong(), gioRa, trangThai);
        cc.setGioRa(gioRa);
        cc.setTrangThai(trangThai);
        return cc;
    }

    public List<ChamCong> layChamCongTheoNhanVien(String maNhanVien) throws SQLException {
        return chamCongDAO.layTheoNhanVien(maNhanVien);
    }

    public List<ChamCong> layChamCongTheoNgay(LocalDate ngayLam) throws SQLException {
        List<ChamCong> dsTrongNgay = chamCongDAO.layTheoNgay(ngayLam);
        Map<String, ChamCong> theoMaNv = new HashMap<>();
        for (ChamCong cc : dsTrongNgay) {
            theoMaNv.put(cc.getMaNhanVien(), cc);
        }
        List<ChamCong> ketQua = new ArrayList<>();
        for (NhanVien nv : nhanVienDAO.layTatCa()) {
            if ("Nghỉ việc".equalsIgnoreCase(nv.getTrangThai()) || "Đã nghỉ".equalsIgnoreCase(nv.getTrangThai())) {
                continue;
            }
            ChamCong cc = theoMaNv.get(nv.getMaNhanVien());
            if (cc != null) {
                ketQua.add(cc);
            } else {
                ketQua.add(new ChamCong("-", nv.getMaNhanVien(), ngayLam, null, null, "Vắng"));
            }
        }
        return ketQua;
    }

    public List<ChamCong> layChamCongTheoThang(int thang, int nam) throws SQLException {
        return chamCongDAO.layTheoThang(thang, nam);
    }

    /**
     * Tổng hợp số ngày làm, số lần đi muộn/về sớm và tổng số giờ làm theo từng nhân viên trong tháng.
     */
    public Map<String, ThongKeNhanVien> thongKeTheoThang(int thang, int nam) throws SQLException {
        List<ChamCong> ds = chamCongDAO.layTheoThang(thang, nam);
        Map<String, ThongKeNhanVien> ketQua = new LinkedHashMap<>();
        for (ChamCong cc : ds) {
            ThongKeNhanVien tk = ketQua.computeIfAbsent(cc.getMaNhanVien(), ThongKeNhanVien::new);
            tk.soNgayCong++;
            String tt = cc.getTrangThai() != null ? cc.getTrangThai() : "";
            if (tt.contains("Đi trễ") || tt.contains("Đi muộn")) {
                tk.soLanDiMuon++;
            }
            if (tt.contains("Về sớm")) {
                tk.soLanVeSom++;
            }
            if (cc.getGioVao() != null && cc.getGioRa() != null) {
                long phut = Duration.between(cc.getGioVao(), cc.getGioRa()).toMinutes();
                if (phut > 0) {
                    tk.tongPhutLam += phut;
                }
            }
        }
        return ketQua;
    }

    public static class ThongKeNhanVien {
        public final String maNhanVien;
        public int soNgayCong;
        public int soLanDiMuon;
        public int soLanVeSom;
        public long tongPhutLam;

        public ThongKeNhanVien(String maNhanVien) {
            this.maNhanVien = maNhanVien;
        }

        public double getTongGioLam() {
            return tongPhutLam / 60.0;
        }
    }
}
