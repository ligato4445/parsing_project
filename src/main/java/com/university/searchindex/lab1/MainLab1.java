package com.university.searchindex.lab1;

import com.university.searchindex.core.AppConfig;
import com.university.searchindex.core.TextProcessor;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

public class MainLab1 {
    public static void main(String[] args) {
        String input = args.length > 0 ? args[0] : AppConfig.DEFAULT_INPUT_FILE;
        Path inputPath = Path.of(input);

        TextProcessor processor = new TextProcessor();
        try {
            Map<String, Integer> freq = processor.countWords(inputPath);
            Map<String, Integer> sorted = new TreeMap<>(freq);

            if (sorted.isEmpty()) {
                System.out.println("Файл не содержит слов после нормализации / No words after normalization.");
                return;
            }

            System.out.println("Частота слов в файле / Word frequencies in file: " + inputPath.toAbsolutePath());
            sorted.forEach((word, count) -> System.out.println(word + " -> " + count));
        } catch (NoSuchFileException e) {
            System.err.println("Ошибка: файл не найден / Error: file not found: " + e.getFile());
            System.exit(1);
        } catch (AccessDeniedException e) {
            System.err.println("Ошибка: нет прав на чтение / Error: access denied: " + e.getFile());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла / Read error: " + e.getMessage());
            System.exit(1);
        }
    }
}
