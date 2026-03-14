import java.sql.*;

public class DataBaseController {
    private static final String BASE_URL = "jdbc:mariadb://localhost:8889/";
    private static final String DATABASE = "companyDB";
    private static final String TABLE = "clients";
    private static final String COMPLETE_URL = BASE_URL + DATABASE;
    private static final String USER = "root";
    private static final String PASS = "root";

    public void initDataBase() {
        try (Connection conn = DriverManager.getConnection(BASE_URL, USER, PASS);
                Statement stmt = conn.createStatement()) {
            // 1. Create Database
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE);
            // 2. Use the created database
            stmt.execute("USE " + DATABASE);
            // 3. Create the Table
            String createTableSQL = "CREATE TABLE IF NOT EXISTS " + TABLE + " ("
                    + "id_client INT PRIMARY KEY AUTO_INCREMENT, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "city VARCHAR(100)"
                    + ")";
            stmt.executeUpdate(createTableSQL);
            System.out.println("DataBase Initialized");
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    public void insertClient(String name, String city) {
        String sql = "INSERT INTO " + TABLE + " (name, city) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(COMPLETE_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, city);
            pstmt.executeUpdate();
            System.out.println("Client inserted correctly");
        } catch (SQLException e) {
            System.err.println("Error inserting: " + e.getMessage());
        }
    }

    public void readClients() {
        String sql = "SELECT * FROM " + TABLE;
        try (Connection conn = DriverManager.getConnection(COMPLETE_URL, USER, PASS);
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println(rs.getInt("id_client") + " " + rs.getString("name") + " " + rs.getString("city"));
            }
        } catch (SQLException e) {
            System.err.println("Error reading: " + e.getMessage());
        }
    }

    public void updateClient(int id, String name, String city) {
        String sql = "UPDATE " + TABLE + " SET name = ?, city = ? WHERE id_client = ?";
        try (Connection conn = DriverManager.getConnection(COMPLETE_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, city);
            pstmt.setInt(3, id);
            pstmt.executeUpdate();
            System.out.println("Client updated correctly");
        } catch (SQLException e) {
            System.err.println("Error updating: " + e.getMessage());
        }
    }

    public void deleteClient(int id) {
        String sql = "DELETE FROM " + TABLE + " WHERE id_client = ?";
        try (Connection conn = DriverManager.getConnection(COMPLETE_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("Client deleted correctly");
        } catch (SQLException e) {
            System.err.println("Error deleting: " + e.getMessage());
        }
    }
}