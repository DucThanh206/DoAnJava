package quanlykho.ui;

import quanlykho.util.NhapLieu;

/** Menu chính: gọi menu của từng tính năng. Chỉ TV1 sửa file này. */
public final class MenuChinh {

    private MenuChinh() {
    }

    public static void chay() {
        while (true) {
            NhapLieu.inTieuDe("Menu chính");
            System.out.println("1. Nhập hàng từ nhà cung cấp");
            System.out.println("2. AI-OCR đọc chứng từ");
            System.out.println("3. Đưa hàng lên kệ, quản lý vị trí");
            System.out.println("4. Theo dõi và bảo quản hàng hóa");
            System.out.println("5. Xuất hàng, cập nhật tồn kho");
            System.out.println("6. Theo dõi nhân sự tại kho");
            System.out.println("0. Thoát");
            int chon = NhapLieu.docSoNguyen("Chọn chức năng", 0, 6);
            switch (chon) {
                case 1 -> NhapHangMenu.chay();
                case 2 -> ChungTuOCRMenu.chay();
                case 3 -> LenKeMenu.chay();
                case 4 -> BaoQuanMenu.chay();
                case 5 -> XuatHangMenu.chay();
                case 6 -> NhanSuMenu.chay();
                case 0 -> {
                    System.out.println("Tạm biệt!");
                    return;
                }
                default -> {
                }
            }
        }
    }
}
