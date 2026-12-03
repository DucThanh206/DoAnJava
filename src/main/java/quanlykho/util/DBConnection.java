package quanlykho.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Kết nối CSDL MySQL cho cả nhóm dùng chung.
 * Thông tin kết nối đọc từ file db.properties (ở thư mục gốc dự án, không đưa lên Git).
 *
 * Cách dùng trong DAO:
 *   try (Connection conn = DBConnection.getConnection();
 *        PreparedStatement ps = conn.prepareStatement("SELECT ...")) {
 *       ...
 *   }
 *
 * Thao tác ghi nhiều bảng: dùng transaction
 *   conn.setAutoCommit(false); ... conn.commit();  (có lỗi thì conn.rollback())
 */
public final class DBConnection {

    private static final String FILE_CAU_HINH = "db.properties";
    private static Properties cauHinh;

    private DBConnection() {
    }

    private static synchronized Properties taiCauHinh() {
        if (cauHinh != null) {
            return cauHinh;
        }
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(FILE_CAU_HINH);
             InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            p.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Không đọc được file " + FILE_CAU_HINH
                    + " ở thư mục gốc dự án. Hãy copy db.properties.example thành db.properties và sửa lại.", e);
        }
        cauHinh = p;
        return p;
    }

    /** Mở một kết nối mới. Người gọi tự đóng (dùng try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = taiCauHinh();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password", ""));
    }

    /** Kiểm tra nhanh kết nối được hay không (in lý do nếu lỗi). */
    public static boolean kiemTraKetNoi() {
        try (Connection conn = getConnection()) {
            return conn.isValid(3);
        } catch (Exception e) {
            System.err.println("Lỗi kết nối CSDL: " + e.getMessage());
            return false;
        }
    }
}
