# Search Index Labs (Java)

Учебный проект по построению простого поисковика по текстовым файлам.

## Технологический стек

- Java 17
- Maven
- SQLite (через `sqlite-jdbc`)
- JDBC
- Jakarta Servlet API 6
- JSP
- Apache Tomcat 10.1.x
- IntelliJ IDEA

## Структура проекта

```text
parsing_laba/
├── .idea/
├── pom.xml
├── README.md
├── search_index.db
└── src/
    └── main/
        ├── java/
        │   └── com/university/searchindex/
        │       ├── core/
        │       │   ├── AppConfig.java
        │       │   └── TextProcessor.java
        │       ├── lab1/
        │       │   └── MainLab1.java
        │       ├── lab2/
        │       │   ├── DirectoryScanner.java
        │       │   ├── IndexingResult.java
        │       │   ├── MainLab2.java
        │       │   └── ParallelIndexer.java
        │       ├── lab3/
        │       │   ├── DatabaseManager.java
        │       │   ├── IndexDao.java
        │       │   ├── MainLab3.java
        │       │   └── SearchResult.java
        │       └── lab4/
        │           ├── SearchService.java
        │           └── SearchServlet.java
        ├── resources/
        │   ├── db.properties
        │   ├── sample1.txt
        │   └── sample2.txt
        └── webapp/
            └── WEB-INF/
                └── results.jsp
```

## Принцип работы проекта

1. Программа читает текстовые файлы и нормализует слова (нижний регистр, очистка от лишних символов).
2. Строится индекс: для каждого слова считается частота в каждом документе.
3. Индекс сохраняется в SQLite в нормализованной схеме:
   - `documents`
   - `terms`
   - `document_terms`
4. В веб-интерфейсе пользователь вводит слово.
5. Выполняется поиск по БД, результаты сортируются по релевантности (частоте).
6. Пользователь получает список файлов с частотой вхождений.

## Лабораторные

- Lab1: подсчёт частоты слов в одном текстовом файле.
- Lab2: рекурсивный обход каталога и параллельная индексация файлов.
- Lab3: сохранение индекса в SQLite и поиск по слову через JDBC.
- Lab4: веб-поиск на Servlet/JSP с формой и таблицей результатов.

## Запуск проекта



1. `Run -> Edit Configurations -> + -> Tomcat Server -> Local`
2. Указать путь к папке с Tomcat.
3. В `Deployment` добавь артефакт `searchindex:war exploded`.
4. Запустить конфигурацию.
5. Открыть: `http://localhost:8080/searchindex/`

### 4) Проверка поиска

1. В поле каталога по умолчанию стоит `src/main/resources`.
2. При первом запуске поставить галочку `Переиндексировать каталог перед поиском`.
3. Введите поисковое слово например: `Текст`.
4. Нажмите кнопку `Искать`.
5. Убедитесь, что появилась таблица результатов, отсортированная по частоте.


