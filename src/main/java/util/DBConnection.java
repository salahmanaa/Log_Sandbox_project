package util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class DBConnection {
    private static HikariDataSource dataSource;

    static {
        // Initialize pool skeleton
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:postgresql://localhost:5432/logsandbox");
            config.setUsername("postgres");
            config.setPassword("anass");
            config.setMaximumPoolSize(10);
            config.setDriverClassName("org.postgresql.Driver");
            
            dataSource = new HikariDataSource(config);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        }
        throw new SQLException("DataSource not initialized");
    }

    public static void shutdown() {
        if (dataSource != null) {
            dataSource.close();
        }
    }
}
