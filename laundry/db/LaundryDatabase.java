package laundry.db;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class LaundryDatabase {
    private final String url;
    private final String user;
    private final String password;

    public LaundryDatabase(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static LaundryDatabase localConfiguration() {
        var environment = System.getenv();
        return new LaundryDatabase(
                environment.getOrDefault("LAUNDRY_DB_URL",
                        "jdbc:mariadb://127.0.0.1:3306/laundry_service?connectTimeout=3000&socketTimeout=5000"),
                environment.getOrDefault("LAUNDRY_DB_USER", "root"),
                environment.getOrDefault("LAUNDRY_DB_PASSWORD", ""));
    }

    public record Customer(long id, String name, String contact, String address) {
        public String code() { return "C" + String.format(java.util.Locale.ROOT, "%03d", id); }
    }

    public record Service(long id, String name, BigDecimal rate) {
        public String code() { return "S" + String.format(java.util.Locale.ROOT, "%03d", id); }
    }

    public record Order(String number, String customer, String service, BigDecimal weight,
            BigDecimal total, String status, String payment, LocalDate date, BigDecimal tendered) {}

    public record DailySummary(int received, int released, int pending, BigDecimal collected) {}

    public List<Customer> customers() throws SQLException {
        return query("SELECT customer_id, full_name, contact_number, address FROM customers ORDER BY customer_id",
                row -> new Customer(row.getLong(1), row.getString(2), row.getString(3), row.getString(4)));
    }

    public List<Service> services() throws SQLException {
        return query("SELECT service_id, service_name, rate_per_kg FROM services ORDER BY service_id",
                row -> new Service(row.getLong(1), row.getString(2), row.getBigDecimal(3)));
    }

    public List<Order> orders() throws SQLException {
        return orderRows("ORDER BY order_id DESC");
    }

    public List<Order> recentOrders() throws SQLException {
        return orderRows("ORDER BY order_id DESC LIMIT 5");
    }

    public List<Order> pendingOrders() throws SQLException {
        return orderRows("""
                WHERE order_status IN ('RECEIVED', 'WASHING', 'READY_FOR_PICKUP')
                ORDER BY order_id
                """);
    }

    private List<Order> orderRows(String filter) throws SQLException {
        return query("""
                SELECT order_number, customer_name, service_name, weight_kg, total_amount,
                       order_status, payment_status, DATE(created_at), amount_tendered
                FROM v_order_details
                """ + filter, row -> new Order(row.getString(1), row.getString(2), row.getString(3),
                        row.getBigDecimal(4), row.getBigDecimal(5), row.getString(6),
                        row.getString(7), row.getDate(8).toLocalDate(), row.getBigDecimal(9)));
    }

    public void addCustomer(String name, String contact, String address) throws SQLException {
        update("INSERT INTO customers (full_name, contact_number, address) VALUES (?, ?, ?)",
                name, contact, address);
    }

    public void updateCustomer(long id, String name, String contact, String address) throws SQLException {
        update("UPDATE customers SET full_name = ?, contact_number = ?, address = ? WHERE customer_id = ?",
                name, contact, address, id);
    }

    public void deleteCustomer(long id) throws SQLException {
        update("DELETE FROM customers WHERE customer_id = ?", id);
    }

    public void addService(String name, BigDecimal rate) throws SQLException {
        update("INSERT INTO services (service_name, rate_per_kg) VALUES (?, ?)", name, rate);
    }

    public void updateService(long id, String name, BigDecimal rate) throws SQLException {
        update("UPDATE services SET service_name = ?, rate_per_kg = ? WHERE service_id = ?", name, rate, id);
    }

    public void deleteService(long id) throws SQLException {
        update("DELETE FROM services WHERE service_id = ?", id);
    }

    public String createOrder(long customerId, long serviceId, BigDecimal weight, boolean rush) throws SQLException {
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO laundry_orders (customer_id, service_id, weight_kg, is_rush) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, customerId, serviceId, weight, rush);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Order was saved, but its number was unavailable. Reopen Orders.");
                }
                return "O" + keys.getLong(1);
            }
        }
    }

    public void changeStatus(String orderNumber, String current, String next) throws SQLException {
        int updated = update("UPDATE laundry_orders SET order_status = ? WHERE order_id = ? AND order_status = ?",
                next, orderId(orderNumber), current);
        if (updated != 1) {
            throw new SQLException("This order changed since it was loaded. Reopen Orders and try again.");
        }
    }

    public void pay(String orderNumber, BigDecimal amount) throws SQLException {
        update("INSERT INTO payments (order_id, amount_tendered) VALUES (?, ?)", orderId(orderNumber), amount);
    }

    public DailySummary summary(LocalDate day) throws SQLException {
        var start = day.atStartOfDay();
        var end = day.plusDays(1).atStartOfDay();
        return query("""
                SELECT
                    (SELECT COUNT(*) FROM laundry_orders WHERE created_at >= ? AND created_at < ?),
                    (SELECT COUNT(*) FROM laundry_orders WHERE released_at >= ? AND released_at < ?),
                    (SELECT COUNT(*) FROM laundry_orders
                     WHERE order_status IN ('RECEIVED', 'WASHING', 'READY_FOR_PICKUP')),
                    (SELECT COALESCE(SUM(o.total_amount), 0) FROM payments p
                     JOIN laundry_orders o ON o.order_id = p.order_id WHERE p.paid_at >= ? AND p.paid_at < ?)
                """, row -> new DailySummary(row.getInt(1), row.getInt(2), row.getInt(3), row.getBigDecimal(4)),
                start, end, start, end, start, end).get(0);
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static long orderId(String orderNumber) {
        return Long.parseLong(orderNumber.substring(1));
    }

    private int update(String sql, Object... arguments) throws SQLException {
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, arguments);
            return statement.executeUpdate();
        }
    }

    private <T> List<T> query(String sql, RowReader<T> reader, Object... arguments) throws SQLException {
        List<T> results = new ArrayList<>();
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, arguments);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    results.add(reader.read(rows));
                }
            }
        }
        return results;
    }

    private static void bind(PreparedStatement statement, Object... arguments) throws SQLException {
        for (int index = 0; index < arguments.length; index++) {
            statement.setObject(index + 1, arguments[index]);
        }
    }

    @FunctionalInterface
    private interface RowReader<T> {
        T read(ResultSet row) throws SQLException;
    }
}
