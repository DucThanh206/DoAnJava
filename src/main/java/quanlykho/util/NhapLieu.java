package quanlykho.util;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Tiện ích nhập liệu từ bàn phím cho cả nhóm dùng chung (nhập sai thì hỏi lại).
 * Ngày nhập theo dạng dd/MM/yyyy, giờ nhập theo dạng HH:mm.
 * Luôn dùng lớp này, không tạo Scanner(System.in) riêng ở nơi khác.
 */
public final class NhapLieu {

    public static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DINH_DANG_GIO = DateTimeFormatter.ofPattern("HH:mm");

    private static final Scanner SC = new Scanner(System.in, StandardCharsets.UTF_8);

    private NhapLieu() {
    }

    private static String docDong(String nhan) {
        System.out.print(nhan + ": ");
        if (!SC.hasNextLine()) {
            throw new IllegalStateException("Hết dữ liệu nhập.");
        }
        return SC.nextLine().trim();
    }

    /** Đọc một chuỗi, cho phép để trống. */
    public static String docChuoi(String nhan) {
        return docDong(nhan);
    }

    /** Đọc một chuỗi, không cho để trống. */
    public static String docChuoiKhongRong(String nhan) {
        while (true) {
            String s = docDong(nhan);
            if (!s.isEmpty()) {
                return s;
            }
            inLoi("Không được để trống.");
        }
    }

    public static int docSoNguyen(String nhan) {
        return docSoNguyen(nhan, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    /** Đọc số nguyên trong khoảng [min, max]. */
    public static int docSoNguyen(String nhan, int min, int max) {
        while (true) {
            String s = docDong(nhan);
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) {
                    return v;
                }
                inLoi("Giá trị phải trong khoảng " + min + " đến " + max + ".");
            } catch (NumberFormatException e) {
                inLoi("Vui lòng nhập một số nguyên.");
            }
        }
    }

    /** Đọc số thực (dùng cho đơn giá...), giá trị phải >= min. */
    public static double docSoThuc(String nhan, double min) {
        while (true) {
            String s = docDong(nhan).replace(',', '.');
            try {
                double v = Double.parseDouble(s);
                if (v >= min) {
                    return v;
                }
                inLoi("Giá trị phải >= " + min + ".");
            } catch (NumberFormatException e) {
                inLoi("Vui lòng nhập một số.");
            }
        }
    }

    /** Đọc ngày dd/MM/yyyy (bắt buộc). */
    public static LocalDate docNgay(String nhan) {
        while (true) {
            String s = docDong(nhan + " (dd/MM/yyyy)");
            try {
                return LocalDate.parse(s, DINH_DANG_NGAY);
            } catch (DateTimeParseException e) {
                inLoi("Ngày không hợp lệ, ví dụ: 31/12/2026.");
            }
        }
    }

    /** Đọc ngày dd/MM/yyyy, để trống thì trả về null (dùng cho trường không bắt buộc). */
    public static LocalDate docNgayHoacTrong(String nhan) {
        while (true) {
            String s = docDong(nhan + " (dd/MM/yyyy, Enter để bỏ qua)");
            if (s.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(s, DINH_DANG_NGAY);
            } catch (DateTimeParseException e) {
                inLoi("Ngày không hợp lệ, ví dụ: 31/12/2026.");
            }
        }
    }

    /** Đọc giờ HH:mm. */
    public static LocalTime docGio(String nhan) {
        while (true) {
            String s = docDong(nhan + " (HH:mm)");
            try {
                return LocalTime.parse(s, DINH_DANG_GIO);
            } catch (DateTimeParseException e) {
                inLoi("Giờ không hợp lệ, ví dụ: 08:30.");
            }
        }
    }

    /** Hỏi có/không. Trả về true nếu nhập y, yes, c hoặc co. */
    public static boolean xacNhan(String nhan) {
        while (true) {
            String s = docDong(nhan + " (y/n)").toLowerCase();
            if (s.equals("y") || s.equals("yes") || s.equals("c") || s.equals("co")) {
                return true;
            }
            if (s.equals("n") || s.equals("no") || s.equals("k") || s.equals("khong")) {
                return false;
            }
            inLoi("Vui lòng nhập y hoặc n.");
        }
    }

    public static void tamDung() {
        docDong("Nhấn Enter để tiếp tục");
    }

    public static void inTieuDe(String tieuDe) {
        String vien = "=".repeat(Math.max(tieuDe.length() + 8, 30));
        System.out.println();
        System.out.println(vien);
        System.out.println("    " + tieuDe.toUpperCase());
        System.out.println(vien);
    }

    public static void inLoi(String thongBao) {
        System.out.println("[LỖI] " + thongBao);
    }

    public static void inThanhCong(String thongBao) {
        System.out.println("[OK] " + thongBao);
    }
}
