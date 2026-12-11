package easvprojects.mytunes.dal.db;

import easvprojects.mytunes.dal.IDBConnector;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens connections to the MyTunes database on SQL Server.
 * <p>
 * The URL, user and password are read from db.properties in the project directory.
 * That file is not in Git, so the password is never pushed to GitHub.
 */
public class DBConnector implements IDBConnector {
    private static final Path SETTINGS_FILE = Path.of("db.properties");

    private final String url;
    private final Properties credentials = new Properties();

    /**
     * Reads the connection settings from db.properties.
     *
     * @throws IllegalStateException if the file is missing or a setting is empty
     * @throws IOException           if the file cannot be read
     */
    public DBConnector() throws IOException {
        if (!Files.exists(SETTINGS_FILE)) {
            throw new IllegalStateException(
                    "Create db.properties in the project directory with url, user and password settings.");
        }

        Properties settings = new Properties();
        try (Reader reader = Files.newBufferedReader(SETTINGS_FILE, StandardCharsets.UTF_8)) {
            settings.load(reader);
        }

        url = settings.getProperty("url", "").trim();
        String user = settings.getProperty("user", "").trim();
        String password = settings.getProperty("password", "");

        if (!url.startsWith("jdbc:sqlserver://") || user.isEmpty() || password.isEmpty()) {
            throw new IllegalStateException("Set the SQL Server url, user and password in db.properties.");
        }

        credentials.setProperty("user", user);
        credentials.setProperty("password", password);
    }

    /**
     * Opens a new connection. The caller must close it (use try-with-resources).
     */
    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, credentials);
    }
}
