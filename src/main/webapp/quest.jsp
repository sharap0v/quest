<%--
  Created by IntelliJ IDEA.
  User: sergeyzelentsov
  Date: 28.12.2025
  Time: 13:20
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="main.model.QuestPage" %>
<%
    QuestPage pageObj = (QuestPage) request.getAttribute("page");
    int actionsVariables = 0;
    if (pageObj != null && pageObj.getQuestActionsVariables() != null) {
        actionsVariables = pageObj.getQuestActionsVariables().length;
    }
    boolean hasActions = actionsVariables > 0;
    int totalPages = (Integer) request.getAttribute("totalPages");
    assert pageObj != null;
%>

<!DOCTYPE html>
<html>
<head>
    <title>Квест</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container quest-container">
    <!-- Имя игрока -->
    <div class="player-name">
        Игрок: <strong>${sessionScope.playerName}</strong>
    </div>

    <% if (pageObj.getImageBase64() != null) { %>
    <img src="<%= pageObj.getImageBase64() %>" alt="Иллюстрация" class="quest-image">
    <% } %>

    <div class="quest-text">
        <%= pageObj.getText() %>
    </div>

    <!-- Варианты выбора -->
    <% if (hasActions) {
        if (actionsVariables > 1) { %>
    <div class="choices-title">Что будешь делать?</div>
    <div class="choices-list">
        <% for (QuestPage.QuestAction action : pageObj.getQuestActionsVariables()) { %>
        <form method="get" action="quest" class="choice-form">
            <input type="hidden" name="book" value="<%= request.getParameter("book") %>">
            <input type="hidden" name="page" value="<%= action.getNextPageId() %>">
            <button type="submit" class="choice-button">
                <%= action.getText() %>
                <span class="choice-target">→ стр. <%= action.getNextPageId() %></span>
            </button>
        </form>
        <% } %>
    </div>
    <%
    } else {
        int pId = pageObj.getQuestActionsVariables()[0].getNextPageId();
    %>
    <form method="get" action="quest">
        <input type="hidden" name="book" value="<%= request.getParameter("book") %>">
        <input type="hidden" name="page" value="<%= pId %>">
        <button type="submit" class="continue-button">Продолжить →</button>
    </form>
    <%

            }
        }
    %>

    <!-- Кнопка продолжения (если нет выбора) -->
    <% if (!hasActions && pageObj.getId() < totalPages &&
            !pageObj.getText().equalsIgnoreCase("<p>" + pageObj.getId() + "</p>")) { %>
    <form method="get" action="quest">
        <input type="hidden" name="book" value="<%= request.getParameter("book") %>">
        <input type="hidden" name="page" value="<%= pageObj.getId() + 1 %>">
        <button type="submit" class="continue-button">Продолжить →</button>
    </form>
    <% }%>
    <%--проверяем окончена ли игра обычно на таких страницах только картинка--%>
    <% if (!hasActions && pageObj.getText().equalsIgnoreCase("<p>" + pageObj.getId() + "</p>")) { %>
    <form method="get" action="books">
        <button type="submit" class="continue-button">ИГРА ОКОНЧЕНА</button>
    </form>
    <%}%>

    <% if (pageObj.getId() == 1) { %>
    <a href="books" class="back-link">← Выбрать другую книгу</a>
    <% }%>
</div>
</body>
</html>