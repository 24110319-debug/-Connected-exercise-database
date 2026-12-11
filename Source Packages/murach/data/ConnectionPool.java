package murach.data;

import java.net.URI;
import java.net.URISyntaxException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class ConnectionPool {
    private static ConnectionPool pool = null;
    private static DataSource dataSource = null;
    private String envJdbcUrl = null;
    private String envUser = null;
    private String envPassword = null;
    private Exception lastError = null;

    private ConnectionPool() {
        if (initFromEnvironment()) {
            return;
        }
        try {
            InitialContext ic = new InitialContext();
            dataSource = (DataSource) ic.lookup("java:/comp/env/jdbc/sqlgateway");
        } catch (NamingException e) {
            lastError = e;
            System.err.println("Cannot find JNDI data source jdbc/sqlgateway: " + e);
        }
    }

    private boolean initFromEnvironment() {
        String dbUrl = System.getenv("DB_URL");
        if (dbUrl != null && !dbUrl.isBlank()) {
            envJdbcUrl = dbUrl.trim();
            envUser = System.getenv("DB_USER");
            envPassword = System.getenv("DB_PASSWORD");
            loadPostgresDriver();
            return true;
        }

        String databaseUrl = System.getenv("DATABASE_URL");
        if (databaseUrl != null && !databaseUrl.isBlank()) {
            try {
                URI uri = new URI(databaseUrl.trim());
                String userInfo = uri.getUserInfo();
                if (userInfo != null) {
                    String[] parts = userInfo.split(":", 2);
                    envUser = parts[0];
                    envPassword = parts.length > 1 ? parts[1] : "";
                }
                int port = uri.getPort();
                String portPart = port > 0 ? ":" + port : "";
                String queryPart = uri.getQuery() != null ? "?" + uri.getQuery() : "";
                envJdbcUrl = "jdbc:postgresql://" + uri.getHost() + portPart + uri.getPath() + queryPart;
                loadPostgresDriver();
                return true;
            } catch (URISyntaxException e) {
                lastError = e;
                System.err.println("Invalid DATABASE_URL: " + e);
            }
        }
        return false;
    }

    private void loadPostgresDriver() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            lastError = e;
            System.err.println("PostgreSQL JDBC driver not found: " + e);
        }
    }

    public static synchronized ConnectionPool getInstance() {
        if (pool == null) {
            pool = new ConnectionPool();
        }
        return pool;
    }

    public Connection getConnection() {
        if (envJdbcUrl != null) {
            lastError = null;
            try {
                return DriverManager.getConnection(envJdbcUrl, envUser, envPassword);
            } catch (SQLException e) {
                lastError = e;
                System.err.println("Cannot connect to PostgreSQL via environment config: " + e);
                return null;
            }
        }
        if (System.getenv("RENDER") != null || System.getenv("RENDER_SERVICE_ID") != null) {
            lastError = new SQLException("DATABASE_URL environment variable is not set on Render.");
            System.err.println(lastError.getMessage());
            return null;
        }
        if (dataSource != null) {
            lastError = null;
            try {
                return dataSource.getConnection();
            } catch (SQLException e) {
                lastError = e;
                System.err.println("JNDI connection failed, trying direct local PostgreSQL fallback: " + e);
            }
        }
        loadPostgresDriver();
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/sqlgateway", "postgres", "12345");
            lastError = null;
            return conn;
        } catch (SQLException e) {
            lastError = e;
            System.err.println("Cannot connect to local PostgreSQL: " + e);
            return null;
        }
    }

    public String getLastError() {
        return lastError != null ? lastError.getMessage() : null;
    }

    public void freeConnection(Connection c) {
        try {
            if (c != null) {
                c.close();
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
    }
}