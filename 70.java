import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class EmployeeSearchProgram {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/mydb";
    private static final String DB_USERNAME = "myuser";
    private static final String DB_PASSWORD = "mypassword";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter employee name (or press Enter to skip): ");
        String name = scanner.nextLine();

        System.out.print("Enter employee department (or press Enter to skip): ");
        String department = scanner.nextLine();

        System.out.print("Enter page number (default is 1): ");
        int pageNumber = scanner.hasNextInt() ? scanner.nextInt() : 1;

        System.out.print("Enter page size (default is 10): ");
        int pageSize = scanner.hasNextInt() ? scanner.nextInt() : 10;

        List<Employee> employees = searchEmployees(name, department, pageNumber, pageSize);

        for (Employee employee : employees) {
            System.out.println(employee);
        }
    }

    private static List<Employee> searchEmployees(String name, String department, int pageNumber, int pageSize) {
        List<Employee> employees = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD)) {
            String sql = "SELECT * FROM employees WHERE 1 = 1";

            if (name != null && !name.isEmpty()) {
                sql += " AND name LIKE ?";
            }

            if (department != null && !department.isEmpty()) {
                sql += " AND department LIKE ?";
            }

            sql += " LIMIT ? OFFSET ?";

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                int parameterIndex = 1;

                if (name != null && !name.isEmpty()) {
                    statement.setString(parameterIndex++, "%" + name + "%");
                }

                if (department != null && !department.isEmpty()) {
                    statement.setString(parameterIndex++, "%" + department + "%");
                }

                statement.setInt(parameterIndex++, pageSize);
                statement.setInt(parameterIndex++, (pageNumber - 1) * pageSize);

                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        Employee employee = new Employee(
                                resultSet.getInt("id"),
                                resultSet.getString("name"),
                                resultSet.getString("department")
                        );

                        employees.add(employee);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error occurred while searching employees: " + e.getMessage());
        }

        return employees;
    }

    private static class Employee {
        private int id;
        private String name;
        private String department;

        public Employee(int id, String name, String department) {
            this.id = id;
            this.name = name;
            this.department = department;
        }

        @Override
        public String toString() {
            return "Employee{" +
                    "id=" + id +
                    ", name='" + name + '\'' +
                    ", department='" + department + '\'' +
                    '}';
        }
    }
}