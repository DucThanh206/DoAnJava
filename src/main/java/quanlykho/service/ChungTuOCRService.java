package quanlykho.service;

import quanlykho.dao.ChungTuOCRDAO;
import quanlykho.model.ChungTuOCR;
import quanlykho.util.NhapLieu;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Nghiệp vụ OCR mô phỏng: đọc CSV và chuyển thành nội dung nhận dạng để nhân viên kiểm tra. */
public class ChungTuOCRService {
    public record DongOCR(String maSanPham, String tenSanPham, int soLuong,
                          double donGia, LocalDate hanSuDung) {}
    public record DuLieuOCR(String maNhaCungCap, String tenNhaCungCap,
                            List<DongOCR> danhSachHang, List<String> canhBao) {}

    private final ChungTuOCRDAO dao;

    public ChungTuOCRService() { this(new ChungTuOCRDAO()); }
    public ChungTuOCRService(ChungTuOCRDAO dao) { this.dao = dao; }

    public ChungTuOCR docChungTu(Path fileCsv) throws IOException, java.sql.SQLException {
        if (fileCsv == null || !Files.isRegularFile(fileCsv)) {
            throw new IOException("Không tìm thấy file: " + fileCsv);
        }
        List<String> lines = Files.readAllLines(fileCsv, StandardCharsets.UTF_8);
        if (lines.size() < 2) throw new IOException("File CSV không có dòng dữ liệu.");

        List<String> header = parseCsvLine(lines.get(0));
        int idxNcc = index(header, "ma_nha_cung_cap");
        int idxTenNcc = index(header, "ten_nha_cung_cap");
        int idxMaSp = index(header, "ma_san_pham");
        int idxTenSp = index(header, "ten_san_pham");
        int idxSoLuong = index(header, "so_luong");
        int idxDonGia = index(header, "don_gia");
        int idxHsd = index(header, "han_su_dung");
        if (idxNcc < 0 || idxMaSp < 0 || idxTenSp < 0 || idxSoLuong < 0
                || idxDonGia < 0 || idxHsd < 0) {
            throw new IOException("CSV thiếu cột bắt buộc. Xem file data/chung_tu_mau.csv.");
        }

        StringBuilder noiDung = new StringBuilder("KẾT QUẢ NHẬN DẠNG (MÔ PHỎNG CSV)\n");
        String maNcc = null;
        String tenNcc = null;
        int soDong = 0;
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            List<String> cells = parseCsvLine(lines.get(i));
            int max = Math.max(Math.max(idxNcc, idxTenNcc),
                    Math.max(idxMaSp, Math.max(idxTenSp, Math.max(idxSoLuong, Math.max(idxDonGia, idxHsd)))));
            if (cells.size() <= max) throw new IOException("Dòng CSV " + (i + 1) + " thiếu dữ liệu.");
            String maNccDong = cell(cells, idxNcc);
            String tenNccDong = idxTenNcc >= 0 ? cell(cells, idxTenNcc) : "";
            if (maNccDong.isBlank() || cell(cells, idxMaSp).isBlank() || cell(cells, idxTenSp).isBlank()) {
                throw new IOException("Mã nhà cung cấp, mã sản phẩm và tên sản phẩm không được để trống (dòng " + (i + 1) + ").");
            }
            if (maNcc == null) { maNcc = maNccDong; tenNcc = tenNccDong; }
            else if (!maNcc.equals(maNccDong)) throw new IOException("Một file chứng từ chỉ nên chứa một nhà cung cấp.");
            int soLuong;
            double donGia;
            try {
                soLuong = Integer.parseInt(cell(cells, idxSoLuong));
                donGia = Double.parseDouble(cell(cells, idxDonGia).replace(",", "."));
            } catch (NumberFormatException ex) {
                throw new IOException("Số lượng hoặc đơn giá không hợp lệ tại dòng " + (i + 1) + ".");
            }
            if (soLuong <= 0 || donGia < 0) throw new IOException("Số lượng phải > 0 và đơn giá không âm (dòng " + (i + 1) + ").");
            try {
                LocalDate.parse(cell(cells, idxHsd));
            } catch (DateTimeParseException ex) {
                throw new IOException("Hạn sử dụng phải theo định dạng yyyy-MM-dd tại dòng " + (i + 1) + ".");
            }
            if (soDong == 0) {
                noiDung.append("Nhà cung cấp: ").append(maNcc).append(" - ").append(tenNcc).append('\n');
                noiDung.append("Các mặt hàng:\n");
            }
            noiDung.append("- Mã SP: ").append(cell(cells, idxMaSp))
                    .append(" | Tên: ").append(cell(cells, idxTenSp))
                    .append(" | Số lượng: ").append(soLuong)
                    .append(" | Đơn giá: ").append(donGia)
                    .append(" | Hạn sử dụng: ").append(cell(cells, idxHsd)).append('\n');
            soDong++;
        }
        if (soDong == 0) throw new IOException("CSV không có dòng mặt hàng hợp lệ.");
        noiDung.append("Ghi chú: Đây là dữ liệu mô phỏng OCR; nhân viên phải kiểm tra trước khi xác nhận.");

        ChungTuOCR chungTu = new ChungTuOCR(dao.taoMaChungTu(), fileCsv.getFileName().toString(),
                LocalDateTime.now(), noiDung.toString(), ChungTuOCR.CHO_XAC_NHAN);
        if (!dao.them(chungTu)) throw new java.sql.SQLException("Không lưu được chứng từ OCR.");
        return chungTu;
    }

    /** Phân tích nội dung nhận dạng đã xác nhận để hỗ trợ điền Phiếu nhập (Bước 8 TN2). */
    public DuLieuOCR phanTichNoiDung(String noiDungNhanDang) {
        String maNcc = null;
        String tenNcc = "";
        List<DongOCR> danhSachHang = new ArrayList<>();
        List<String> canhBao = new ArrayList<>();
        if (noiDungNhanDang == null || noiDungNhanDang.isBlank()) {
            canhBao.add("Nội dung nhận dạng đang trống.");
            return new DuLieuOCR(null, "", danhSachHang, canhBao);
        }

        String[] rawLines = noiDungNhanDang.split("\\r?\\n");
        for (int i = 0; i < rawLines.length; i++) {
            String line = rawLines[i].trim();
            if (line.isEmpty()) continue;

            if (line.startsWith("Nhà cung cấp:")) {
                String phanNcc = line.substring("Nhà cung cấp:".length()).trim();
                int idxDash = phanNcc.indexOf('-');
                if (idxDash >= 0) {
                    maNcc = phanNcc.substring(0, idxDash).trim();
                    tenNcc = phanNcc.substring(idxDash + 1).trim();
                } else {
                    maNcc = phanNcc;
                }
                continue;
            }

            if (line.contains("Mã SP:")) {
                String[] subLines = line.split(";");
                for (String sub : subLines) {
                    String itemLine = sub.trim();
                    if (itemLine.startsWith("-")) {
                        itemLine = itemLine.substring(1).trim();
                    }
                    if (itemLine.isEmpty()) continue;
                    try {
                        danhSachHang.add(parseDongMatHang(itemLine));
                    } catch (IllegalArgumentException ex) {
                        canhBao.add("Dòng " + (i + 1) + " không đọc được tự động (" + ex.getMessage() + "): " + itemLine);
                    }
                }
            } else if (maNcc == null && line.contains("-") && !line.startsWith("KẾT QUẢ") && !line.startsWith("Ghi chú")) {
                int idxDash = line.indexOf('-');
                String candidate = line.substring(0, idxDash).trim();
                if (!candidate.isEmpty() && !candidate.contains(" ")) {
                    maNcc = candidate;
                    tenNcc = line.substring(idxDash + 1).trim();
                }
            }
        }
        return new DuLieuOCR(maNcc, tenNcc, danhSachHang, canhBao);
    }

    private static DongOCR parseDongMatHang(String itemLine) {
        String maSp = null;
        String tenSp = "";
        Integer soLuong = null;
        Double donGia = null;
        LocalDate hanSuDung = null;

        String[] parts = itemLine.split("\\|");
        for (String part : parts) {
            String p = part.trim();
            if (p.startsWith("Mã SP:")) {
                maSp = p.substring("Mã SP:".length()).trim();
            } else if (p.startsWith("Tên:")) {
                tenSp = p.substring("Tên:".length()).trim();
            } else if (p.startsWith("Số lượng:")) {
                String val = p.substring("Số lượng:".length()).trim();
                try {
                    soLuong = Integer.parseInt(val);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("số lượng không hợp lệ");
                }
            } else if (p.startsWith("Đơn giá:")) {
                String val = p.substring("Đơn giá:".length()).trim().replace(",", ".");
                try {
                    donGia = Double.parseDouble(val);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("đơn giá không hợp lệ");
                }
            } else if (p.startsWith("Hạn sử dụng:")) {
                String val = p.substring("Hạn sử dụng:".length()).trim();
                try {
                    hanSuDung = LocalDate.parse(val);
                } catch (DateTimeParseException e) {
                    try {
                        hanSuDung = LocalDate.parse(val, NhapLieu.DINH_DANG_NGAY);
                    } catch (DateTimeParseException e2) {
                        throw new IllegalArgumentException("hạn sử dụng không đúng định dạng");
                    }
                }
            }
        }

        if (maSp == null || maSp.isBlank()) {
            throw new IllegalArgumentException("thiếu mã sản phẩm");
        }
        if (soLuong == null || soLuong <= 0) {
            throw new IllegalArgumentException("số lượng phải > 0");
        }
        if (donGia == null || donGia < 0) {
            throw new IllegalArgumentException("đơn giá không hợp lệ");
        }
        if (hanSuDung == null) {
            throw new IllegalArgumentException("thiếu hạn sử dụng");
        }
        return new DongOCR(maSp, tenSp, soLuong, donGia, hanSuDung);
    }

    public boolean capNhatNoiDung(String maChungTu, String noiDung) throws java.sql.SQLException {
        if (noiDung == null || noiDung.isBlank()) throw new IllegalArgumentException("Nội dung không được để trống.");
        return dao.capNhatNoiDung(maChungTu, noiDung.trim());
    }

    public boolean xacNhanNoiDung(String maChungTu) throws java.sql.SQLException {
        ChungTuOCR chungTu = dao.timTheoMa(maChungTu);
        if (chungTu == null) throw new IllegalArgumentException("Không tìm thấy chứng từ.");
        if (!ChungTuOCR.CHO_XAC_NHAN.equals(chungTu.getTrangThai())) {
            throw new IllegalStateException("Chứng từ không còn ở trạng thái Chờ xác nhận.");
        }
        if (!chungTu.xacNhanNoiDung()) throw new IllegalStateException("Nội dung nhận dạng đang trống.");
        return dao.capNhatTrangThai(maChungTu, ChungTuOCR.DA_XAC_NHAN);
    }

    public List<ChungTuOCR> layDanhSach() throws java.sql.SQLException { return dao.layTatCa(); }
    public ChungTuOCR timTheoMa(String ma) throws java.sql.SQLException { return dao.timTheoMa(ma); }

    private static int index(List<String> header, String name) {
        for (int i = 0; i < header.size(); i++) if (header.get(i).trim().equalsIgnoreCase(name)) return i;
        return -1;
    }
    private static String cell(List<String> cells, int index) { return cells.get(index).trim(); }

    /** CSV parser nhỏ hỗ trợ dấu phẩy trong ô được đặt trong dấu ngoặc kép. */
    private static List<String> parseCsvLine(String line) throws IOException {
        List<String> result = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') { value.append('"'); i++; }
                else quoted = !quoted;
            } else if (c == ',' && !quoted) {
                result.add(value.toString()); value.setLength(0);
            } else value.append(c);
        }
        if (quoted) throw new IOException("Dòng CSV có dấu ngoặc kép chưa đóng.");
        result.add(value.toString());
        return result;
    }
}