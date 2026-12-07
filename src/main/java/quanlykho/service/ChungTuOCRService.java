package quanlykho.service;

import quanlykho.dao.ChungTuOCRDAO;
import quanlykho.model.ChungTuOCR;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Nghiệp vụ OCR mô phỏng: đọc CSV và chuyển thành nội dung nhận dạng để nhân viên kiểm tra. */
public class ChungTuOCRService {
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
            } catch (java.time.format.DateTimeParseException ex) {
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
