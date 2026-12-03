package quanlykho;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import quanlykho.ui.MenuChinh;
import quanlykho.util.DBConnection;

/** Điểm khởi động chương trình. Chỉ TV1 sửa file này. */
public class Main {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        System.out.println("HỆ THỐNG QUẢN LÝ KHO HÀNG");
        if (DBConnection.kiemTraKetNoi()) {
            System.out.println("Đã kết nối CSDL.");
        } else {
            System.out.println("Chưa kết nối được CSDL (xem README, mục Cấu hình). Các chức năng cần CSDL sẽ lỗi.");
        }
        MenuChinh.chay();
    }
}
