import java.sql.*;

public class CheckUsers {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/revhire_maindb";
        String user = "root";
        String password = "1234";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT name, email, role FROM users");
            while (rs.next()) {
                System.out.println("User: " + rs.getString("name") + " | Email: " + rs.getString("email") + " | Role: "
                        + rs.getString("role"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
