
// DatabaseConnection.java
import java.sql.*;
import java.util.Vector;
import javax.swing.*;

public class DatabaseConnection {
    // Update these constants to match your MySQL server credentials
    String URL = "jdbc:mysql://localhost:3306/employee_management?useSSL=false&allowPublicKeyRetrieval=false&serverTimezone=UTC";

    private static final String USER = "root"; // <-- change if needed
    private static final String PASSWORD = "Sql@1234"; // <-- change if needed

    public DatabaseConnection() {
        createDatabaseIfNotExists();
        createTableIfNotExists();
    }

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-java to classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private void createDatabaseIfNotExists() {
        String createDbSql = "CREATE DATABASE IF NOT EXISTS employee_management";
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC", USER, PASSWORD);
                Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createDbSql);
        } catch (SQLException e) {
            System.err.println("Warning: couldn't create DB automatically: " + e.getMessage());
        }
    }

    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS employees (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(100) NOT NULL," +
                "email VARCHAR(100) UNIQUE NOT NULL," +
                "phone VARCHAR(20)," +
                "department VARCHAR(50) NOT NULL," +
                "salary DECIMAL(10,2) NOT NULL" +
                ")";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database error: " + ex.getMessage(), "DB Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean addEmployee(Employee emp) {
        String sql = "INSERT INTO employees (name, email, phone, department, salary) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, emp.getName());
            pstmt.setString(2, emp.getEmail());
            pstmt.setString(3, emp.getPhone());
            pstmt.setString(4, emp.getDepartment());
            pstmt.setDouble(5, emp.getSalary());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean updateEmployee(Employee emp) {
        String sql = "UPDATE employees SET name=?, email=?, phone=?, department=?, salary=? WHERE id=?";
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, emp.getName());
            pstmt.setString(2, emp.getEmail());
            pstmt.setString(3, emp.getPhone());
            pstmt.setString(4, emp.getDepartment());
            pstmt.setDouble(5, emp.getSalary());
            pstmt.setInt(6, emp.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public boolean deleteEmployee(int id) {
        String sql = "DELETE FROM employees WHERE id=?";
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public Vector<Employee> getAllEmployees() {
        Vector<Employee> employees = new Vector<>();
        String sql = "SELECT * FROM employees ORDER BY id";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                employees.add(new Employee(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("department"),
                        rs.getDouble("salary")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return employees;
    }

    public Vector<Employee> searchEmployees(String searchTerm) {
        Vector<Employee> employees = new Vector<>();
        String sql = "SELECT * FROM employees WHERE name LIKE ? OR id = ? ORDER BY id";
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + searchTerm + "%");
            try {
                pstmt.setInt(2, Integer.parseInt(searchTerm));
            } catch (NumberFormatException ex) {
                pstmt.setInt(2, -1);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    employees.add(new Employee(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("department"),
                            rs.getDouble("salary")));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return employees;
    }
}
