package com.university.searchindex.lab4;

import com.university.searchindex.core.TextProcessor;
import com.university.searchindex.lab2.DirectoryScanner;
import com.university.searchindex.lab2.IndexingResult;
import com.university.searchindex.lab2.ParallelIndexer;
import com.university.searchindex.lab3.IndexDao;
import com.university.searchindex.lab3.SearchResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

public class SearchService {
    private static final String ALLOWED_QUERY = "[\\p{L}\\p{Nd}_-]{1,100}";

    private final IndexDao indexDao;

    public SearchService(IndexDao indexDao) {
        this.indexDao = indexDao;
    }

    public List<SearchResult> search(String query) throws SQLException {
        String normalized = normalizeQuery(query);
        if (normalized.isEmpty()) {
            return List.of();
        }
        return indexDao.searchByWord(normalized);
    }

    public boolean isValidQuery(String query) {
        String normalized = normalizeQuery(query);
        return normalized.isEmpty() || normalized.matches(ALLOWED_QUERY);
    }

    public IndexingResult reindexDirectory(String rootDir, int threadCount) throws IOException, SQLException {
        Path rootPath = Path.of(rootDir).normalize();
        if (!Files.exists(rootPath) || !Files.isDirectory(rootPath)) {
            throw new IOException("Directory not found: " + rootPath);
        }

        DirectoryScanner scanner = new DirectoryScanner();
        List<Path> files = scanner.findTextFiles(rootPath);
        ParallelIndexer indexer = new ParallelIndexer(new TextProcessor());
        IndexingResult result = indexer.indexFiles(files, threadCount);

        indexDao.saveIndex(result.getPerDocumentIndex());
        return result;
    }

    private static String normalizeQuery(String query) {
        if (query == null) {
            return "";
        }
        return query.trim().toLowerCase();
    }
}
