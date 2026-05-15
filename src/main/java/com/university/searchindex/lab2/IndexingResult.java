package com.university.searchindex.lab2;

import java.nio.file.Path;
import java.util.Map;

public class IndexingResult {
    private final Map<Path, Map<String, Integer>> perDocumentIndex;
    private final Map<String, Integer> totalIndex;
    private final int processedFiles;
    private final int failedFiles;
    private final long durationMs;

    public IndexingResult(
            Map<Path, Map<String, Integer>> perDocumentIndex,
            Map<String, Integer> totalIndex,
            int processedFiles,
            int failedFiles,
            long durationMs
    ) {
        this.perDocumentIndex = perDocumentIndex;
        this.totalIndex = totalIndex;
        this.processedFiles = processedFiles;
        this.failedFiles = failedFiles;
        this.durationMs = durationMs;
    }

    public Map<Path, Map<String, Integer>> getPerDocumentIndex() {
        return perDocumentIndex;
    }

    public Map<String, Integer> getTotalIndex() {
        return totalIndex;
    }

    public int getProcessedFiles() {
        return processedFiles;
    }

    public int getFailedFiles() {
        return failedFiles;
    }

    public long getDurationMs() {
        return durationMs;
    }
}
