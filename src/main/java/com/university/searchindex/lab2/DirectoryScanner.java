package com.university.searchindex.lab2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class DirectoryScanner {
    public List<Path> findTextFiles(Path rootDirectory) throws IOException {
        try (var stream = Files.walk(rootDirectory)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".txt"))
                    .collect(Collectors.toList());
        }
    }
}
