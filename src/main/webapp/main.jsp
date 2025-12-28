<%--
  Created by IntelliJ IDEA.
  User: sergeyzelentsov
  Date: 27.12.2025
  Time: 15:20
  To change this template use File | Settings | File Templates.
--%>
<%-- src/main/webapp/main.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Текстовые квесты</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="logo">📖</div>
    <h1>QuestBooks</h1>
    <div class="tagline">Книги с нелинейным сюжетом, где ВЫ решаете судьбу героев</div>
    <a href="name" class="start-button">НАЧАТЬ ПРИКЛЮЧЕНИЕ</a>

    <div class="features">
        <h3>Что вас ждёт:</h3>
        <ul>
            <li>Несколько уникальных сюжетных линий в каждой книге</li>
            <li>Ваши решения влияют на развитие истории</li>
            <li>Разные концовки в зависимости от выбора</li>
            <li>Атмосферные описания и персонажи</li>
            <li>Возможность переигрывать с новыми выборами</li>
        </ul>
    </div>

    <div class="footer">© 2025 QuestBooks</div>
</div>
</body>
</html>