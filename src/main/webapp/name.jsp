<%--
  Created by IntelliJ IDEA.
  User: sergeyzelentsov
  Date: 27.12.2025
  Time: 15:25
  To change this template use File | Settings | File Templates.
--%>
<%-- src/main/webapp/name.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Введите имя</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="logo">👤</div>
    <h1>Введите ваше имя</h1>
    <div class="tagline">
        Как вас будут звать в этом приключении?
    </div>
    <div class="name-form">
        <form method="post" action="name">
            <div class="form-group">
                <label for="playerName">Имя персонажа:</label>
                <input type="text"
                       id="playerName"
                       name="playerName"
                       placeholder="Введите имя"
                       required
                       autofocus>
            </div>
            <button type="submit" class="submit-button">
                ПРОДОЛЖИТЬ
            </button>
        </form>
        <a href="main.jsp" class="back-link">← Назад</a>
    </div>
</div>
</body>
</html>