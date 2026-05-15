package com.university.searchindex.lab2;

import com.university.searchindex.core.TextProcessor;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ParallelIndexer {
    private final TextProcessor textProcessor;

    public ParallelIndexer(TextProcessor textProcessor) {
        this.textProcessor = textProcessor;
    }

    public IndexingResult indexFiles(List<Path> files, int threadCount) {
        long start = System.currentTimeMillis();

        Map<Path, Map<String, Integer>> perDocumentIndex = new ConcurrentHashMap<>();
        Map<String, Integer> totalIndex = new ConcurrentHashMap<>();
        AtomicInteger processedFiles = new AtomicInteger(0);
        AtomicInteger failedFiles = new AtomicInteger(0);

        int poolSize = Math.max(1, threadCount);
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        List<Future<Void>> futures = new ArrayList<>();

        for (Path file : files) {
            futures.add(executor.submit(() -> {
                try {
                    Map<String, Integer> local = textProcessor.countWords(file);
                    perDocumentIndex.put(file, local);
                    local.forEach((word, count) -> totalIndex.merge(word, count, Integer::sum));

                    int done = processedFiles.incrementAndGet();
                    System.out.println("[OK] " + done + "/" + files.size() + " -> " + file);
                } catch (Exception e) {
                    int failed = failedFiles.incrementAndGet();
                    System.err.println("[ERROR] (#" + failed + ") " + file + " -> " + e.getMessage());
                }
                return null;
            }));
        }

        try {
            for (Future<Void> future : futures) {
                future.get();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Индексация прервана / Indexing interrupted: " + e.getMessage());
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            System.err.println("Ошибка выполнения задачи / Task execution error: " + cause.getMessage());
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        long durationMs = System.currentTimeMillis() - start;
        return new IndexingResult(
                perDocumentIndex,
                totalIndex,
                processedFiles.get(),
                failedFiles.get(),
                durationMs
        );
    }
}
