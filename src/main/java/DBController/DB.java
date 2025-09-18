package DBController;

import java.sql.*;

public class DB {

    // Gợi ý: thêm useUnicode & characterEncoding để tránh lỗi font
    private static final String URL =
            "jdbc:mysql://localhost:3306/mydb?useSSL=false&useUnicode=true&characterEncoding=UTF-8";
    private static final String USER = "user";
    private static final String PASSWORD = "pass123";

    public static Connection getConnection() throws SQLException {
        // Kể từ JDBC 4, không cần Class.forName, nhưng giữ lại cũng không sao
        try { Class.forName("com.mysql.cj.jdbc.Driver"); } 
        catch (ClassNotFoundException e) { throw new SQLException("MySQL Driver not found", e); }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        String sql = "SELECT id, username, password, email, full_name, phone FROM users";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("Kết nối MySQL thành công!");
            System.out.println("Danh sách users:");

            boolean empty = true;
            while (rs.next()) {
                empty = false;
                int id = rs.getInt("id");
                String username = rs.getString("username");
                String password = rs.getString("password"); // nhớ chỉ in khi lab/test
                String email = rs.getString("email");
                String fullName = rs.getString("full_name");
                String phone = rs.getString("phone");

                System.out.printf("ID: %d | Username: %s | Password: %s | Email: %s | Fullname: %s | Phone: %s%n",
                        id, username, password, email, fullName, phone);
            }
            if (empty) System.out.println("(Bảng users đang trống)");

        } catch (SQLException e) {
            System.out.println("Kết nối MySQL thất bại!");
            e.printStackTrace();
        }
    }
}
