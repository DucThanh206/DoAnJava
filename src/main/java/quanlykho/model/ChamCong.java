package quanlykho.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Lớp đại diện cho bảng cham_cong.
 * Người phụ trách: TV5.
 */
public class ChamCong {

    private String maChamCong;
    private String maNhanVien;
    private LocalDate ngayLam;
    private LocalTime gioVao;
    private LocalTime gioRa;
    private String trangThai;

    public ChamCong() {
    }

    public ChamCong(String maChamCong, String maNhanVien, LocalDate ngayLam,
                    LocalTime gioVao, LocalTime gioRa, String trangThai) {
        this.maChamCong = maChamCong;
        this.maNhanVien = maNhanVien;
        this.ngayLam = ngayLam;
        this.gioVao = gioVao;
        this.gioRa = gioRa;
        this.trangThai = trangThai;
    }

    public String getMaChamCong() {
        return maChamCong;
    }

    public void setMaChamCong(String maChamCong) {
        this.maChamCong = maChamCong;
    }

    public String getMaNhanVien() {
        return maNhanVien;
    }

    public void setMaNhanVien(String maNhanVien) {
        this.maNhanVien = maNhanVien;
    }

    public LocalDate getNgayLam() {
        return ngayLam;
    }

    public void setNgayLam(LocalDate ngayLam) {
        this.ngayLam = ngayLam;
    }

    public LocalTime getGioVao() {
        return gioVao;
    }

    public void setGioVao(LocalTime gioVao) {
        this.gioVao = gioVao;
    }

    public LocalTime getGioRa() {
        return gioRa;
    }

    public void setGioRa(LocalTime gioRa) {
        this.gioRa = gioRa;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    /** Ghi nhận thông tin chấm công trong ngày (Bài 2c). */
    public void ghiNhanChamCong(LocalDate ngayLam, LocalTime gioVao, LocalTime gioRa) {
        this.ngayLam = ngayLam;
        this.gioVao = gioVao;
        this.gioRa = gioRa;
        this.trangThai = tinhTrangThai();
    }

    /** Xác định trạng thái Đúng giờ / Đi trễ / Vắng theo giờ quy định 08:00 (Bài 2c). */
    public String tinhTrangThai() {
        if (gioVao == null) {
            this.trangThai = "Vắng";
        } else if (gioVao.isAfter(LocalTime.of(8, 0))) {
            this.trangThai = "Đi trễ";
        } else {
            this.trangThai = "Đúng giờ";
        }
        return this.trangThai;
    }

    @Override
    public String toString() {
        return String.format("ChamCong{ma='%s', maNV='%s', ngayLam=%s, gioVao=%s, gioRa=%s, trangThai='%s'}",
                maChamCong, maNhanVien, ngayLam, gioVao, gioRa, trangThai);
    }
}
