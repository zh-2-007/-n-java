package connect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KetNoiSQL {
    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=QuanLySinhVien;"
            + "encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASS = "123";

    public static Connection open() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Thiếu thư viện mssql-jdbc (.jar) trong project.", e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static String checkConnection() {
        try (Connection cn = open()) {
            if (cn != null && !cn.isClosed()) {
                return "Kết nối thành công tới CSDL QuanLySinhVien!";
            }
        } catch (SQLException e) {
            return "Không thể kết nối SQL Server: " + e.getMessage();
        }
        return "Kết nối không thành công.";
    }
}
