import java.sql.*;

public class DataBaseController {
    private static final String BASE_URL = "jdbc:mariadb://localhost:8889/";
    private static final String DATABASE = "shopDB";
    private static final String TABLE_PRODUCTS = "products";
    private static final String TABLE_SALES = "sales";
    private static final String COMPLETE_URL = BASE_URL + DATABASE;
    private static final String USER = "root";
    private static final String PASS = "root";
    private static Connection conn;

    public DataBaseController() {
        initDataBase();

        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(COMPLETE_URL, USER, PASS);
                System.out.println("Connection established to " + DATABASE);
            }
            insertInitialProducts();
        } catch (SQLException e) {
            System.err.println("Error establishing the connection: " + e.getMessage());
        }
    }

    private void initDataBase() {
        try (Connection conn = DriverManager.getConnection(BASE_URL, USER, PASS);
                Statement stmt = conn.createStatement()) {
            // 1. Create Database
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE);
            // 2. Use the created database
            stmt.execute("USE " + DATABASE);
            // 3. Create the Table Products
            String createTableProductsSQL = "CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCTS + " ("
                    + "id_product INT PRIMARY KEY AUTO_INCREMENT, "
                    + "name VARCHAR(100), "
                    + "stock INT"
                    + ")";
            stmt.executeUpdate(createTableProductsSQL);

            // 4. Create the Table Sales
            String createTableSalesSQL = "CREATE TABLE IF NOT EXISTS " + TABLE_SALES + " ("
                    + "id_sales INT PRIMARY KEY AUTO_INCREMENT, "
                    + "id_product INT, "
                    + "units INT, "
                    + "date DATE, "
                    + "FOREIGN KEY (id_product) REFERENCES " + TABLE_PRODUCTS + "(id_product))";
            stmt.executeUpdate(createTableSalesSQL);

            System.out.println("DataBase Initialized");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    public void showProducts() {
        String selectSql = "SELECT * FROM " + TABLE_PRODUCTS;
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(selectSql)) {
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id_product") + ", Name: " + rs.getString("name") + ", Stock: "
                        + rs.getInt("stock"));
            }
        } catch (SQLException e) {
            System.err.println("Error showing products: " + e.getMessage());
        }
    }

    private void insertInitialProducts() {
        String countSql = "SELECT COUNT(*) FROM " + TABLE_PRODUCTS;
        String insertSql = "INSERT INTO " + TABLE_PRODUCTS + " (name, stock) VALUES (?, ?)";

        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(countSql)) {

            if (rs.next() && rs.getInt(1) == 0) {
                // Table is empty, let's insert some default products
                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    // Product 1
                    pstmt.setString(1, "Laptop");
                    pstmt.setInt(2, 50);
                    pstmt.addBatch();

                    // Product 2
                    pstmt.setString(1, "Smartphone");
                    pstmt.setInt(2, 100);
                    pstmt.addBatch();

                    // Product 3
                    pstmt.setString(1, "Headphones");
                    pstmt.setInt(2, 200);
                    pstmt.addBatch();

                    pstmt.executeBatch();
                    System.out.println("Initial products inserted into the database.");
                }
            } else {
                System.out.println("Products already exist. Skipping initial insertion.");
            }

        } catch (SQLException e) {
            System.err.println("Error inserting initial products: " + e.getMessage());
        }
    }

    // ACTIVITY 2
    public void transactionSale(int idProduct, int units) {
        String sqlCheckStock = "SELECT stock FROM " + TABLE_PRODUCTS + " WHERE id_product = ?";
        String sqlInsert = "INSERT INTO " + TABLE_SALES
                + " (id_product, units, date) VALUES (?, ?, CURDATE())";
        String sqlUpdate = "UPDATE " + TABLE_PRODUCTS + " SET stock = stock - ? WHERE id_product = ?";

        try {
            // Disable auto-commit
            conn.setAutoCommit(false);

            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckStock);
                    PreparedStatement psSale = conn.prepareStatement(sqlInsert);
                    PreparedStatement psStock = conn.prepareStatement(sqlUpdate)) {

                // 0. Check if there is enough stock first
                psCheck.setInt(1, idProduct);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        int currentStock = rs.getInt("stock");
                        if (currentStock < units) {
                            throw new SQLException("Insufficient stock. Available: " + currentStock + ", Requested: "
                                    + units + ". Aborting.");
                        }
                    } else {
                        throw new SQLException("Product not found. Aborting.");
                    }
                }

                // 1. Register the sale
                psSale.setInt(1, idProduct);
                psSale.setInt(2, units);
                psSale.executeUpdate();

                // 2. Update the stock
                psStock.setInt(1, units);
                psStock.setInt(2, idProduct);
                int filas = psStock.executeUpdate();

                if (filas == 0)
                    throw new SQLException("Product not found. Aborting.");

                // if it goes well commit
                conn.commit();
                System.out.println("Transaction successful: Sale registered and stock updated.");

            } catch (SQLException e) {
                // if something goes wrong, rollback
                if (conn != null)
                    conn.rollback();
                System.err.println("Transaction Reverted (Rollback): " + e.getMessage());
            }

        } catch (SQLException e) {
            System.err.println("Connection Error: " + e.getMessage());
        }
    }

    public void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("Global connection closed successfully.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}