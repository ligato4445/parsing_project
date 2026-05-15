package com.university.searchindex.lab2;

import com.university.searchindex.core.TextProcessor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class MainLab2 {
    public static void main(String[] args) {
        String rootDirInput = args.length > 0 ? args[0] : prompt("Введите путь к каталогу (по умолчанию - src/main/resources): \nдля продолжения нажмите enter");
        if (rootDirInput == null || rootDirInput.isBlank()) {
            rootDirInput = "src/main/resources";
        }

        Path rootDir = Path.of(rootDirInput.trim());
        int threadCount = Math.max(2, Runtime.getRuntime().availableProcessors());

        if (!Files.exists(rootDir)) {
            System.err.println("Ошибка: каталог не найден / Error: directory not found: " + rootDir);
            System.exit(1);
        }

        if (!Files.isDirectory(rootDir)) {
            System.err.println("Ошибка: это не каталог / Error: not a directory: " + rootDir);
            System.exit(1);
        }

        System.out.println("Сканирование каталога / Scanning directory: " + rootDir.toAbsolutePath());

        DirectoryScanner scanner = new DirectoryScanner();
        List<Path> files;
        try {
            files = scanner.findTextFiles(rootDir);
        } catch (IOException e) {
            System.err.println("Ошибка сканирования / Scan error: " + e.getMessage());
            System.exit(1);
            return;
        }

        System.out.println("Найдено текстовых файлов / Found .txt files: " + files.size());

        if (files.isEmpty()) {
            System.out.println("Нет файлов для индексации / No files to index.");
            return;
        }

        ParallelIndexer indexer = new ParallelIndexer(new TextProcessor());
        System.out.println("Запуск индексации / Starting indexing with threads: " + threadCount);

        IndexingResult result = indexer.indexFiles(files, threadCount);

        System.out.println("\n=== Итог / Summary ===");
        System.out.println("Обработано файлов / Processed files: " + result.getProcessedFiles());
        System.out.println("Файлов с ошибками / Failed files: " + result.getFailedFiles());
        System.out.println("Уникальных слов (суммарно) / Unique words total: " + result.getTotalIndex().size());
        System.out.println("Время выполнения / Duration ms: " + result.getDurationMs());

        System.out.println("\nТоп-20 слов по частоте / Top-20 words by frequency:");
        result.getTotalIndex().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(20)
                .forEach(entry -> System.out.println(entry.getKey() + " -> " + entry.getValue()));
    }

    private static String prompt(String message) {
        System.out.print(message);
        Scanner scanner = new Scanner(System.in);
        return scanner.nextLine();
    }
}
