package com.university.searchindex.lab3;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseManager {
    private static final String PROPERTIES_RESOURCE = "db.properties";
    private final String dbUrl;

    public DatabaseManager() {
        ensureSqliteDriverLoaded();
        this.dbUrl = loadDbUrl();
    }

    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(dbUrl);
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    public void initializeSchema() throws SQLException {
        String createDocuments = """
                CREATE TABLE IF NOT EXISTS documents (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    path TEXT NOT NULL UNIQUE,
                    created_at TEXT NOT NULL DEFAULT (datetime('now'))
                )
                """;

        String createTerms = """
                CREATE TABLE IF NOT EXISTS terms (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    term TEXT NOT NULL UNIQUE
                )
                """;

        String createDocumentTerms = """
                CREATE TABLE IF NOT EXISTS document_terms (
                    document_id INTEGER NOT NULL,
                    term_id INTEGER NOT NULL,
                    freq INTEGER NOT NULL CHECK (freq > 0),
                    PRIMARY KEY (document_id, term_id),
                    FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE,
                    FOREIGN KEY (term_id) REFERENCES terms(id) ON DELETE CASCADE
                )
                """;

        String idxTerms = "CREATE INDEX IF NOT EXISTS idx_terms_term ON terms(term)";
        String idxTermFreq = "CREATE INDEX IF NOT EXISTS idx_doc_terms_term_freq ON document_terms(term_id, freq DESC)";
        String idxDoc = "CREATE INDEX IF NOT EXISTS idx_doc_terms_doc ON document_terms(document_id)";

        try (Connection connection = getConnection(); Statement st = connection.createStatement()) {
            st.execute(createDocuments);
            st.execute(createTerms);
            st.execute(createDocumentTerms);
            st.execute(idxTerms);
            st.execute(idxTermFreq);
            st.execute(idxDoc);
        }
    }

    private static String loadDbUrl() {
        Properties properties = new Properties();
        try (InputStream in = DatabaseManager.class.getClassLoader().getResourceAsStream(PROPERTIES_RESOURCE)) {
            if (in == null) {
                return "jdbc:sqlite:search_index.db";
            }
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return properties.getProperty("db.url", "jdbc:sqlite:search_index.db");
        } catch (IOException e) {
            return "jdbc:sqlite:search_index.db";
        }
    }

    private static void ensureSqliteDriverLoaded() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("SQLite JDBC driver is not available in classpath", e);
        }
    }
}
