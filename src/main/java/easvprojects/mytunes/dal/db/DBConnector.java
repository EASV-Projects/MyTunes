package easvprojects.mytunes.dal.db;

import easvprojects.mytunes.dal.IDBConnector;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnector implements IDBConnector {
    private final Properties credentials = new Properties();

    private final String url;

    /** Connects to the existing SQL Server database using local settings. */
    public DBConnector() throws Exception {
        Properties settings = new Properties();
        Path config = Path.of("db.properties");
        if (!Files.exists(config)) {
            throw new IllegalStateException("Create db.properties in the project directory with url, user and password settings.");
        }
        try (var reader = Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
            settings.load(reader);
        }
        url = settings.getProperty("url", "").trim();
        String user = settings.getProperty("user", "").trim();
        String password = settings.getProperty("password", "");
        if (!url.startsWith("jdbc:sqlserver://") || user.isEmpty() || password.isEmpty()) {
            throw new IllegalStateException("Set the SQL Server URL, user and password in db.properties.");
        }
        credentials.setProperty("user", user);
        credentials.setProperty("password", password);
    }

    /**
     * Connects to the database at the given JDBC URL.
     * Used by the tests to work on a throwaway database instead of the real one.
     *
     * @param url a JDBC URL, for example {@code jdbc:sqlite:C:/temp/test.db}
     */
    public DBConnector(String url) throws Exception {
        this.url = url;
        createTables();
    }

    /**
     * Runs schema.sql on the given connection.
     * Package-private and static so the test's InMemoryDBConnector can build the same tables.
     */
    static void createTables(Connection c) throws Exception {
        String sql;

        try (InputStream in = DBConnector.class.getResourceAsStream("schema.sql")) {
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        try (Statement s = c.createStatement()) {
            for (String stmt : sql.split(";")) {
                if (!stmt.isBlank()) s.execute(stmt);
            }
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(url, credentials);
        if (url.startsWith("jdbc:sqlite:")) {
            try (Statement s = c.createStatement()) {
                s.execute("PRAGMA foreign_keys = ON");
            } catch (SQLException e) {
                c.close();
                throw e;
            }
        }
        return c;
    }

    public void createTables() throws Exception {
        if (!url.startsWith("jdbc:sqlite:")) {
            throw new IllegalStateException("SQL Server schema is managed separately.");
        }
        try (Connection c = getConnection()) {
            createTables(c);
        }
    }
}
