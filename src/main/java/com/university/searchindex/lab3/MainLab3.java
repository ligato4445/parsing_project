package com.university.searchindex.lab3;

import com.university.searchindex.core.TextProcessor;
import com.university.searchindex.lab2.DirectoryScanner;
import com.university.searchindex.lab2.IndexingResult;
import com.university.searchindex.lab2.ParallelIndexer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class MainLab3 {
    public static void main(String[] args) {
        String rootDirInput = args.length > 0 ? args[0] : prompt("Введите путь к каталогу (по умолчанию - src/main/resources): \nдля продолжения нажмите enter");
        if (rootDirInput == null || rootDirInput.isBlank()) {
            rootDirInput = "src/main/resources";
        }

        String searchWord = args.length > 1 ? args[1] : prompt("Введите слово для поиска: ");
        if (searchWord == null || searchWord.isBlank()) {
            searchWord = "текст";
        }

        Path rootDir = Path.of(rootDirInput.trim());
        int threadCount = Math.max(2, Runtime.getRuntime().availableProcessors());

        if (!Files.exists(rootDir) || !Files.isDirectory(rootDir)) {
            System.err.println("Ошибка: каталог не найден / Error: directory not found: " + rootDir);
            System.exit(1);
        }

        DirectoryScanner scanner = new DirectoryScanner();
        List<Path> files;
        try {
            files = scanner.findTextFiles(rootDir);
        } catch (IOException e) {
            System.err.println("Ошибка сканирования / Scan error: " + e.getMessage());
            System.exit(1);
            return;
        }

        if (files.isEmpty()) {
            System.out.println("Нет файлов для индексации / No files to index.");
            return;
        }

        ParallelIndexer indexer = new ParallelIndexer(new TextProcessor());
        IndexingResult indexingResult = indexer.indexFiles(files, threadCount);

        DatabaseManager databaseManager = new DatabaseManager();
        IndexDao indexDao = new IndexDao(databaseManager);

        try {
            databaseManager.initializeSchema();
            indexDao.saveIndex(indexingResult.getPerDocumentIndex());
            System.out.println("Индекс сохранен в SQLite / Index saved to SQLite.");

            List<SearchResult> results = indexDao.searchByWord(searchWord);
            System.out.println("\nРезультаты поиска / Search results for: " + searchWord);
            if (results.isEmpty()) {
                System.out.println("Совпадений нет / No matches.");
            } else {
                for (SearchResult result : results) {
                    System.out.println(result.getDocumentPath() + " -> " + result.getFrequency());
                }
            }
        } catch (SQLException e) {
            System.err.println("Ошибка БД / DB error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static String prompt(String message) {
        System.out.print(message);
        Scanner scanner = new Scanner(System.in);
        return scanner.nextLine();
    }
}
