<%--
  Created by IntelliJ IDEA.
  User: sergeyzelentsov
  Date: 27.12.2025
  Time: 15:13
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>

<!DOCTYPE html>
<html>
<head>
    <title>Выберите книгу</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <!-- Имя игрока -->
    <div class="player-name">
        Игрок: <strong><%= request.getAttribute("playerName") %>
    </strong>
    </div>

    <div class="logo">📚</div>

    <h1>Выберите книгу</h1>

    <div class="tagline">
        Какое приключение выберете сегодня?
    </div>

    <!-- Список книг -->
    <div class="books-list">
        <%
            List<String> bookTitles = (List<String>) request.getAttribute("bookTitles");
            if (bookTitles != null && !bookTitles.isEmpty()) {
                for (String title : bookTitles) {
        %>
        <form method="get" action="quest" class="book-form">
            <input type="hidden" name="book" value="<%= title %>">
            <button type="submit" class="book-button">
                <%= title %>
            </button>
        </form>
        <%
            }
        } else {
        %>
        <p class="no-books">Книги не найдены</p>
        <%
            }
        %>
    </div>

    <a href="name" class="back-link">← Сменить имя</a>
</div>
</body>
</html>