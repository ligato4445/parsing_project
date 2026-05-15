package com.university.searchindex.lab4;

import com.university.searchindex.lab2.IndexingResult;
import com.university.searchindex.lab3.DatabaseManager;
import com.university.searchindex.lab3.IndexDao;
import com.university.searchindex.lab3.SearchResult;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

@WebServlet({"/", "/search"})
public class SearchServlet extends HttpServlet {
    private static final String DEFAULT_ROOT_DIR = "E:/пайтон/parsing_laba/src/main/resources";

    private transient SearchService searchService;

    @Override
    public void init() throws ServletException {
        try {
            DatabaseManager databaseManager = new DatabaseManager();
            databaseManager.initializeSchema();
            IndexDao indexDao = new IndexDao(databaseManager);
            this.searchService = new SearchService(indexDao);
        } catch (SQLException e) {
            throw new ServletException("Failed to initialize search components", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String query = trimToEmpty(req.getParameter("q"));
        String rootDir = trimToEmpty(req.getParameter("rootDir"));
        if (rootDir.isBlank()) {
            rootDir = DEFAULT_ROOT_DIR;
        }

        boolean reindex = "on".equalsIgnoreCase(req.getParameter("reindex"));
        int threadCount = Math.max(2, Runtime.getRuntime().availableProcessors());

        req.setAttribute("query", query);
        req.setAttribute("rootDir", rootDir);
        req.setAttribute("results", List.of());

        if (reindex) {
            try {
                IndexingResult result = searchService.reindexDirectory(rootDir, threadCount);
                req.setAttribute(
                        "info",
                        "Индексация завершена: обработано " + result.getProcessedFiles() +
                                ", ошибок " + result.getFailedFiles() +
                                ", уникальных слов " + result.getTotalIndex().size()
                );
            } catch (IOException e) {
                req.setAttribute("error", "Ошибка каталога: " + e.getMessage());
                req.getRequestDispatcher("/WEB-INF/results.jsp").forward(req, resp);
                return;
            } catch (SQLException e) {
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error during reindex");
                return;
            }
        }

        if (!searchService.isValidQuery(query)) {
            req.setAttribute("error", "Некорректный запрос. Разрешены буквы, цифры, _, - (до 100 символов).");
            req.getRequestDispatcher("/WEB-INF/results.jsp").forward(req, resp);
            return;
        }

        try {
            List<SearchResult> results = searchService.search(query);
            req.setAttribute("results", results);
            req.getRequestDispatcher("/WEB-INF/results.jsp").forward(req, resp);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String query = trimToEmpty(req.getParameter("q"));
        String rootDir = trimToEmpty(req.getParameter("rootDir"));
        String reindex = req.getParameter("reindex");

        StringBuilder redirect = new StringBuilder(req.getContextPath())
                .append("/search?q=")
                .append(URLEncoder.encode(query, StandardCharsets.UTF_8))
                .append("&rootDir=")
                .append(URLEncoder.encode(rootDir, StandardCharsets.UTF_8));

        if ("on".equalsIgnoreCase(reindex)) {
            redirect.append("&reindex=on");
        }

        resp.sendRedirect(redirect.toString());
    }

    private static String trimToEmpty(String s) {
        return s == null ? "" : s.trim();
    }
}
