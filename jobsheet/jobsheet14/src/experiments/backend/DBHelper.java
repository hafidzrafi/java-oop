package jobsheet.jobsheet14.src.experiments.backend;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

/**
 * JDBC helper for the library database.
 *
 * The four entry points keep the names the jobsheet asks for. Two deliberate
 * differences from the printed snippet: every query is parameterised, and a
 * failure is reported instead of being swallowed, so a broken connection
 * cannot pass for an empty table.
 *
 * The database path is resolved against the working directory, so the program
 * can start from the repository root or from jobsheet/jobsheet14. The driver
 * jar is not committed; fetch it once with:
 *
 * <pre>
 * curl -L -o jobsheet/jobsheet14/lib/sqlite-jdbc-3.54.1.0.jar \
 *   https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.54.1.0/sqlite-jdbc-3.54.1.0.jar
 * </pre>
 */
public class DBHelper {

    private static final String[] DB_PATHS = {
            "jobsheet/jobsheet14/db/perpus.db",
            "db/perpus.db",
    };

    private static Connection connection;

    private DBHelper() {
    }

    /**
     * Accepts the repository root or this jobsheet's directory as the working
     * directory, since both are reasonable places to start the program. SQLite
     * will not create the parent directories itself, so the first candidate
     * whose folder exists wins.
     */
    private static String resolveUrl() {
        for (String path : DB_PATHS) {
            if (new File(path).getParentFile().isDirectory()) {
                return "jdbc:sqlite:" + path;
            }
        }
        throw new IllegalStateException(
                "No db directory here. Run from the repository root or from jobsheet/jobsheet14.");
    }

    public static Connection openConnection() {
        if (connection == null) {
            String url = resolveUrl();
            try {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(url);
                try (Statement pragma = connection.createStatement()) {
                    // SQLite enforces foreign keys per connection and defaults to
                    // off, so this has to run on every new connection.
                    pragma.execute("PRAGMA foreign_keys = ON");
                }
                verifySchema();
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException(
                        "SQLite JDBC driver missing, add the sqlite-jdbc jar to the classpath", e);
            } catch (SQLException e) {
                throw new IllegalStateException("Cannot open " + url, e);
            }
        }
        return connection;
    }

    public static int insertQueryGetId(String query, Object... parameters) {
        try (PreparedStatement statement = openConnection()
                .prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, parameters);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            System.err.println("insertQueryGetId failed: " + e.getMessage());
            return -1;
        }
    }

    public static boolean executeQuery(String query, Object... parameters) {
        try (PreparedStatement statement = openConnection().prepareStatement(query)) {
            bind(statement, parameters);
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("executeQuery failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns a live ResultSet that the caller owns. The statement underneath
     * stays open until the process exits, which is acceptable for a
     * single-user desktop app but not for a server.
     */
    public static ResultSet selectQuery(String query, Object... parameters) {
        try {
            PreparedStatement statement = openConnection().prepareStatement(query);
            bind(statement, parameters);
            return statement.executeQuery();
        } catch (SQLException e) {
            throw new IllegalStateException("selectQuery failed: " + query, e);
        }
    }

    private static void verifySchema() throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet tables = statement.executeQuery(
                        "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = 'kategori'")) {
            if (!tables.next()) {
                throw new IllegalStateException("Database has no tables. Create them with:\n"
                        + "  sqlite3 jobsheet/jobsheet14/db/perpus.db < jobsheet/jobsheet14/db/schema.sql");
            }
        }
    }

    private static void bind(PreparedStatement statement, Object[] parameters) throws SQLException {
        for (int i = 0; i < parameters.length; i++) {
            if (parameters[i] == null) {
                statement.setNull(i + 1, Types.VARCHAR);
            } else {
                statement.setObject(i + 1, parameters[i]);
            }
        }
    }
}
