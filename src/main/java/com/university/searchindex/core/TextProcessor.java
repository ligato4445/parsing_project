package com.university.searchindex.core;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class TextProcessor {
    public Map<String, Integer> countWords(Path path) throws IOException {
        validateReadable(path);

        Map<String, Integer> frequency = new HashMap<>();

        try (var reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String normalized = normalize(line);
                if (normalized.isEmpty()) {
                    continue;
                }

                String[] words = normalized.split("\\s+");
                for (String word : words) {
                    if (!word.isEmpty()) {
                        frequency.merge(word, 1, Integer::sum);
                    }
                }
            }
        }

        return frequency;
    }

    private static String normalize(String line) {
        return line
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{Nd}\\s]", " ")
                .trim();
    }

    private static void validateReadable(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new NoSuchFileException(path.toString());
        }
        if (!Files.isReadable(path)) {
            throw new AccessDeniedException(path.toString());
        }
    }
}
