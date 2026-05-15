<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.university.searchindex.lab3.SearchResult" %>
<%!
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Поиск по файлам</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 24px; }
        form { margin-bottom: 20px; }
        input[type=text] { width: 420px; padding: 8px; margin: 4px 0 10px 0; }
        .row { margin-bottom: 8px; }
        button { padding: 8px 14px; }
        table { border-collapse: collapse; width: 100%; margin-top: 16px; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
        th { background: #f4f4f4; }
        .error { color: #b00020; margin-bottom: 12px; }
        .info { color: #0a5; margin-bottom: 12px; }
        .muted { color: #666; }
    </style>
</head>
<body>
<h2>Лабораторная 4: Поиск файлов</h2>

<form action="${pageContext.request.contextPath}/search" method="get">
    <div class="row">
        <label for="rootDir">Каталог для индексации/поиска:</label><br/>
        <input id="rootDir" name="rootDir" type="text" value="<%= esc((String) request.getAttribute("rootDir")) %>" />
    </div>

    <div class="row">
        <label for="q">Слово для поиска:</label><br/>
        <input id="q" name="q" type="text" value="<%= esc((String) request.getAttribute("query")) %>" maxlength="100" />
    </div>

    <div class="row">
        <label>
            <input type="checkbox" name="reindex" value="on" /> Переиндексировать каталог перед поиском
        </label>
    </div>

    <button type="submit">Искать</button>
</form>

<%
    String error = (String) request.getAttribute("error");
    String info = (String) request.getAttribute("info");

    if (error != null && !error.isBlank()) {
%>
<div class="error"><%= esc(error) %></div>
<%
    }
    if (info != null && !info.isBlank()) {
%>
<div class="info"><%= esc(info) %></div>
<%
    }

    String query = (String) request.getAttribute("query");
    if (query == null) {
        query = "";
    }

    List<SearchResult> results = (List<SearchResult>) request.getAttribute("results");
    if (results == null) {
        results = List.of();
    }

    if (query.isBlank()) {
%>
<p class="muted">Введите слово и нажмите "Искать". По умолчанию используется каталог <b>src/main/resources</b>.</p>
<%
    } else if (results.isEmpty()) {
%>
<p>По запросу "<%= esc(query) %>" ничего не найдено.</p>
<%
    } else {
%>
<p>Результаты для "<%= esc(query) %>" (отсортировано по частоте):</p>
<table>
    <thead>
    <tr>
        <th>Файл</th>
        <th>Частота</th>
    </tr>
    </thead>
    <tbody>
    <% for (SearchResult item : results) { %>
    <tr>
        <td><%= esc(item.getDocumentPath()) %></td>
        <td><%= item.getFrequency() %></td>
    </tr>
    <% } %>
    </tbody>
</table>
<%
    }
%>
</body>
</html>
