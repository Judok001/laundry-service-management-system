package database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Database access for the laundry management screens. */
public final class LaundryRepository {
    private static final String DEFAULT_URL =
            "jdbc:mariadb://127.0.0.1:3306/laundry_service";
    private final String url;
    private final String user;
    private final String password;

    public LaundryRepository() {
        url = environmentValue("LAUNDRY_DB_URL", DEFAULT_URL);
        user = environmentValue("LAUNDRY_DB_USER", "root");
        password = environmentValue("LAUNDRY_DB_PASSWORD", "");
    }

    private static String environmentValue(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null ? defaultValue : value;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public List<Object[]> loadCustomers() throws SQLException {
        List<Object[]> rows = new ArrayList<Object[]>();
        String sql = "SELECT customer_id, full_name, contact_number, address "
                + "FROM customers WHERE is_active = 1 ORDER BY customer_id";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                rows.add(new Object[] {
                    formatCode("C", result.getLong("customer_id")),
                    result.getString("full_name"),
                    result.getString("contact_number"),
                    result.getString("address")
                });
            }
        }
        return rows;
    }

    public List<Object[]> loadServices() throws SQLException {
        List<Object[]> rows = new ArrayList<Object[]>();
        String sql = "SELECT service_id, service_name, rate_per_kg "
                + "FROM services ORDER BY service_id";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                rows.add(new Object[] {
                    formatCode("S", result.getLong("service_id")),
                    result.getString("service_name"),
                    result.getBigDecimal("rate_per_kg").toPlainString()
                });
            }
        }
        return rows;
    }

    public List<Object[]> loadOrders() throws SQLException {
        List<Object[]> rows = new ArrayList<Object[]>();
        String sql = "SELECT order_number, customer_name, service_name, "
                + "CAST(weight_kg AS CHAR) AS weight_kg, "
                + "CAST(total_amount AS CHAR) AS total_amount, order_status, "
                + "payment_status, DATE_FORMAT(created_at, '%Y-%m-%d') AS order_date "
                + "FROM v_order_details ORDER BY order_id";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                rows.add(new Object[] {
                    result.getString("order_number"),
                    result.getString("customer_name"),
                    result.getString("service_name"),
                    result.getString("weight_kg"),
                    result.getString("total_amount"),
                    toDisplayStatus(result.getString("order_status")),
                    result.getString("payment_status"),
                    result.getString("order_date")
                });
            }
        }
        return rows;
    }

    public void createCustomer(String name, String contact, String address)
            throws SQLException {
        String sql = "INSERT INTO customers (full_name, contact_number, address) "
                + "VALUES (?, ?, ?)";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, contact);
            statement.setString(3, address);
            statement.executeUpdate();
        }
    }

    public void updateCustomer(String customerCode, String name, String contact,
            String address) throws SQLException {
        String sql = "UPDATE customers SET full_name = ?, contact_number = ?, "
                + "address = ? WHERE customer_id = ?";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, contact);
            statement.setString(3, address);
            statement.setLong(4, parseCode(customerCode, "C"));
            requireUpdated(statement.executeUpdate(), "Customer");
        }
    }

    public boolean deleteCustomer(String customerCode) throws SQLException {
        long customerId = parseCode(customerCode, "C");
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                String archiveSql = "UPDATE customers SET is_active = 0 "
                        + "WHERE customer_id = ? AND is_active = 1 "
                        + "AND EXISTS (SELECT 1 FROM laundry_orders WHERE customer_id = ?)";
                try (PreparedStatement statement = connection.prepareStatement(archiveSql)) {
                    statement.setLong(1, customerId);
                    statement.setLong(2, customerId);
                    if (statement.executeUpdate() == 1) {
                        connection.commit();
                        return true;
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM customers WHERE customer_id = ? AND is_active = 1")) {
                    statement.setLong(1, customerId);
                    requireUpdated(statement.executeUpdate(), "Customer");
                }
                connection.commit();
                return false;
            } catch (SQLException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        }
    }

    public void createService(String name, double rate) throws SQLException {
        String sql = "INSERT INTO services (service_name, rate_per_kg) VALUES (?, ?)";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setBigDecimal(2, BigDecimal.valueOf(rate));
            statement.executeUpdate();
        }
    }

    public void updateService(String serviceCode, String name, double rate)
            throws SQLException {
        String sql = "UPDATE services SET service_name = ?, rate_per_kg = ? "
                + "WHERE service_id = ?";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setBigDecimal(2, BigDecimal.valueOf(rate));
            statement.setLong(3, parseCode(serviceCode, "S"));
            requireUpdated(statement.executeUpdate(), "Service");
        }
    }

    public void deleteService(String serviceCode) throws SQLException {
        String sql = "DELETE FROM services WHERE service_id = ?";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, parseCode(serviceCode, "S"));
            requireUpdated(statement.executeUpdate(), "Service");
        }
    }

    public String createOrder(String customerCode, String serviceCode, double weight,
            boolean rush) throws SQLException {
        long customerId = parseCode(customerCode, "C");
        long serviceId = parseCode(serviceCode, "S");
        String sql = "INSERT INTO laundry_orders "
                + "(customer_id, service_id, weight_kg, is_rush) VALUES (?, ?, ?, ?)";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, customerId);
            statement.setLong(2, serviceId);
            statement.setBigDecimal(3, BigDecimal.valueOf(weight));
            statement.setBoolean(4, rush);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The database did not return the new order ID.");
                }
                return formatCode("O", keys.getLong(1));
            }
        }
    }

    public void updateOrderStatus(String orderNumber, String displayStatus)
            throws SQLException {
        String status = toDatabaseStatus(displayStatus);
        String sql = "UPDATE laundry_orders SET order_status = ? WHERE order_id = ?";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setLong(2, parseCode(orderNumber, "O"));
            requireUpdated(statement.executeUpdate(), "Order");
        }
    }

    public void recordPayment(String orderNumber, double amount) throws SQLException {
        String sql = "INSERT INTO payments (order_id, amount_tendered) VALUES (?, ?)";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, parseCode(orderNumber, "O"));
            statement.setBigDecimal(2, BigDecimal.valueOf(amount));
            statement.executeUpdate();
        }
    }

    public Double loadPaymentAmount(String orderNumber) throws SQLException {
        String sql = "SELECT amount_tendered FROM payments WHERE order_id = ?";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, parseCode(orderNumber, "O"));
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Double.valueOf(result.getDouble(1)) : null;
            }
        }
    }

    private static void requireUpdated(int count, String recordType) throws SQLException {
        if (count != 1) {
            throw new SQLException(recordType + " was not found.");
        }
    }

    private static long parseCode(String code, String prefix) throws SQLException {
        if (code == null || !code.matches(prefix + "[0-9]+")) {
            throw new SQLException("Invalid " + prefix + " record ID.");
        }
        try {
            return Long.parseLong(code.substring(1));
        } catch (NumberFormatException exception) {
            throw new SQLException("Invalid " + prefix + " record ID.", exception);
        }
    }

    private static String formatCode(String prefix, long id) {
        return String.format(Locale.ROOT, "%s%03d", prefix, Long.valueOf(id));
    }

    private static String toDisplayStatus(String status) throws SQLException {
        switch (status) {
            case "RECEIVED": return "Received";
            case "WASHING": return "Washing";
            case "READY_FOR_PICKUP": return "Ready for Pickup";
            case "RELEASED": return "Released";
            case "CANCELLED": return "Cancelled";
            default: throw new SQLException("Unknown order status from database: " + status);
        }
    }

    private static String toDatabaseStatus(String status) throws SQLException {
        switch (status) {
            case "Washing": return "WASHING";
            case "Ready for Pickup": return "READY_FOR_PICKUP";
            case "Released": return "RELEASED";
            case "Cancelled": return "CANCELLED";
            default: throw new SQLException("Invalid order status: " + status);
        }
    }
}
