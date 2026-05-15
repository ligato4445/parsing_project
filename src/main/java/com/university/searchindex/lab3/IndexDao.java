package com.university.searchindex.lab3;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class IndexDao {
    private static final String INSERT_DOCUMENT = "INSERT INTO documents(path) VALUES (?) ON CONFLICT(path) DO NOTHING";
    private static final String SELECT_DOCUMENT_ID = "SELECT id FROM documents WHERE path = ?";

    private static final String INSERT_TERM = "INSERT INTO terms(term) VALUES (?) ON CONFLICT(term) DO NOTHING";
    private static final String SELECT_TERM_ID = "SELECT id FROM terms WHERE term = ?";

    private static final String UPSERT_DOC_TERM = """
            INSERT INTO document_terms(document_id, term_id, freq)
            VALUES (?, ?, ?)
            ON CONFLICT(document_id, term_id) DO UPDATE SET freq = excluded.freq
            """;

    private static final String SEARCH_BY_WORD = """
            SELECT d.path, dt.freq
            FROM terms t
            JOIN document_terms dt ON dt.term_id = t.id
            JOIN documents d ON d.id = dt.document_id
            WHERE t.term = ?
            ORDER BY dt.freq DESC, d.path ASC
            """;

    private final DatabaseManager databaseManager;

    public IndexDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void saveIndex(Map<Path, Map<String, Integer>> perDocumentIndex) throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement insertDocument = connection.prepareStatement(INSERT_DOCUMENT);
             PreparedStatement selectDocumentId = connection.prepareStatement(SELECT_DOCUMENT_ID);
             PreparedStatement insertTerm = connection.prepareStatement(INSERT_TERM);
             PreparedStatement selectTermId = connection.prepareStatement(SELECT_TERM_ID);
             PreparedStatement upsertDocTerm = connection.prepareStatement(UPSERT_DOC_TERM)) {

            connection.setAutoCommit(false);
            try {
                for (Map.Entry<Path, Map<String, Integer>> docEntry : perDocumentIndex.entrySet()) {
                    String path = docEntry.getKey().toAbsolutePath().toString();

                    insertDocument.setString(1, path);
                    insertDocument.addBatch();
                    insertDocument.executeBatch();

                    long documentId = fetchId(selectDocumentId, path, "document");

                    for (Map.Entry<String, Integer> termEntry : docEntry.getValue().entrySet()) {
                        String term = termEntry.getKey();
                        int freq = termEntry.getValue();
                        if (term == null || term.isBlank() || freq <= 0) {
                            continue;
                        }

                        insertTerm.setString(1, term);
                        insertTerm.addBatch();
                        insertTerm.executeBatch();

                        long termId = fetchId(selectTermId, term, "term");

                        upsertDocTerm.setLong(1, documentId);
                        upsertDocTerm.setLong(2, termId);
                        upsertDocTerm.setInt(3, freq);
                        upsertDocTerm.addBatch();
                    }
                    upsertDocTerm.executeBatch();
                }

                connection.commit();
            } catch (Exception e) {
                connection.rollback();
                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }
                throw new SQLException("Failed to save index transaction", e);
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public List<SearchResult> searchByWord(String word) throws SQLException {
        List<SearchResult> results = new ArrayList<>();
        if (word == null || word.isBlank()) {
            return results;
        }

        String normalizedWord = word.toLowerCase().trim();
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement ps = connection.prepareStatement(SEARCH_BY_WORD)) {
            ps.setString(1, normalizedWord);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String path = rs.getString("path");
                    int freq = rs.getInt("freq");
                    results.add(new SearchResult(path, freq));
                }
            }
        }

        return results;
    }

    private static long fetchId(PreparedStatement selectId, String value, String entityName) throws SQLException {
        selectId.setString(1, value);
        try (ResultSet rs = selectId.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
        throw new SQLException("Cannot resolve id for " + entityName + ": " + value);
    }
}
