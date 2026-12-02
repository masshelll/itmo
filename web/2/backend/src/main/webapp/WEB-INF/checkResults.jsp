<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="styleUrl" value="/css/style.css" />
<c:url var="controllerUrl" value="/controller" />
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Результат проверки</title>
    <link rel="stylesheet" href="${styleUrl}">
</head>
<body>
<main class="panel">
<h1>Результат проверки точки</h1>
<table>
    <thead><tr><th>X</th><th>Y</th><th>R</th><th>Результат</th>
        <th>Дата и время</th><th>Время, нс</th></tr></thead>
    <tbody><tr>
        <td><c:out value="${result.x}" /></td>
        <td><c:out value="${result.y}" /></td>
        <td><c:out value="${result.r}" /></td>
        <td>${result.hit ? 'Попадание' : 'Промах'}</td>
        <td><c:out value="${result.formattedTime}" /></td>
        <td><c:out value="${result.executionTimeNs}" /></td>
    </tr></tbody>
</table>
<h2>Точка на области</h2>
<svg xmlns="http://www.w3.org/2000/svg" width="400" height="400" viewBox="0 0 400 400"
     role="img" aria-label="Координатная область и проверенная точка">
    <g fill="#a9ddf5">
        <rect x="200" y="140" width="120" height="60"/>
        <path d="M200 200 L260 200 L200 320 Z"/>
        <path d="M200 200 L80 200 A120 120 0 0 1 200 80 Z"/>
    </g>
    <path d="M20 200 H380 M200 20 V380" stroke="#222" fill="none"/>
    <g fill="#222" font-size="13">
        <text x="375" y="190">X</text><text x="210" y="20">Y</text>
        <text x="66" y="218">-R</text><text x="122" y="218">-R/2</text>
        <text x="245" y="218">R/2</text><text x="315" y="218">R</text>
        <text x="208" y="84">R</text><text x="208" y="144">R/2</text>
        <text x="208" y="264">-R/2</text><text x="208" y="324">-R</text>
    </g>
    <circle cx="${200 + result.x * 120 / result.r}"
            cy="${200 - result.y * 120 / result.r}" r="5"
            fill="${result.hit ? 'green' : 'red'}"/>
</svg>
<p><a class="back-link" href="${controllerUrl}">Вернуться к форме</a></p>
</main>
</body>
</html>
