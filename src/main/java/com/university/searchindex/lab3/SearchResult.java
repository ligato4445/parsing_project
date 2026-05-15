package com.university.searchindex.lab3;

public class SearchResult {
    private final String documentPath;
    private final int frequency;

    public SearchResult(String documentPath, int frequency) {
        this.documentPath = documentPath;
        this.frequency = frequency;
    }

    public String getDocumentPath() {
        return documentPath;
    }

    public int getFrequency() {
        return frequency;
    }
}
