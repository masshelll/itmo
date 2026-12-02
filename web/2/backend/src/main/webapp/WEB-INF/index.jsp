<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="controllerUrl" value="/controller" />
<c:url var="formScriptUrl" value="/js/form.js" />
<c:url var="styleUrl" value="/css/style.css" />
<c:set var="radiusValue" value="${param.r != null ? param.r : sessionScope.resultBean.lastRadius}" />
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Проверка точки</title>
    <link rel="stylesheet" href="${styleUrl}">
</head>
<body>
<main class="panel page-shell">
<header class="page-header">
    <p>ФИО: Шелестюк Мария Олеговна</p>
    <p>Группа: Р3217</p>
    <p>Вариант: 26626</p>
</header>
<div class="work-area">
    <section class="feature-panel">
        <h1>Координатная область</h1>
        <canvas id="graph" width="400" height="400"></canvas>
    </section>
    <section class="feature-panel">
        <h1>Проверка точки</h1>
        <form id="point-form" action="${controllerUrl}" method="get" novalidate>
            <label>X
                <select id="x" name="x" required>
                    <option value="">Выберите X</option>
                    <option value="-4" ${param.x == '-4' ? 'selected' : ''}>-4</option>
                    <option value="-3" ${param.x == '-3' ? 'selected' : ''}>-3</option>
                    <option value="-2" ${param.x == '-2' ? 'selected' : ''}>-2</option>
                    <option value="-1" ${param.x == '-1' ? 'selected' : ''}>-1</option>
                    <option value="0" ${param.x == '0' ? 'selected' : ''}>0</option>
                    <option value="1" ${param.x == '1' ? 'selected' : ''}>1</option>
                    <option value="2" ${param.x == '2' ? 'selected' : ''}>2</option>
                    <option value="3" ${param.x == '3' ? 'selected' : ''}>3</option>
                    <option value="4" ${param.x == '4' ? 'selected' : ''}>4</option>
                </select>
            </label>
            <label>Y
                <input id="y" name="y" type="text" placeholder="От -3 до 5"
                       value="<c:out value='${param.y}'/>" required>
            </label>
            <label>R
                <input id="r" name="r" type="text" placeholder="От 1 до 4"
                       value="<c:out value='${radiusValue}'/>" required>
            </label>
            <div id="error-message" role="alert"><c:out value="${requestScope.errorMessage}" /></div>
            <button type="submit">Проверить</button>
        </form>
    </section>
</div>
<section class="results">
<h2>Результаты предыдущих проверок</h2>
<table id="results-table">
    <thead><tr><th>X</th><th>Y</th><th>R</th><th>Результат</th>
        <th>Дата и время</th><th>Время, нс</th></tr></thead>
    <tbody>
    <c:forEach var="result" items="${sessionScope.resultBean.results}">
        <tr data-x="<c:out value='${result.x}'/>"
            data-y="<c:out value='${result.y}'/>"
            data-r="<c:out value='${result.r}'/>"
            data-hit="<c:out value='${result.hit}'/>">
            <td><c:out value="${result.x}" /></td>
            <td><c:out value="${result.y}" /></td>
            <td><c:out value="${result.r}" /></td>
            <td><c:choose>
                <c:when test="${result.hit}">Попадание</c:when>
                <c:otherwise>Промах</c:otherwise>
            </c:choose></td>
            <td><c:out value="${result.formattedTime}" /></td>
            <td><c:out value="${result.executionTimeNs}" /></td>
        </tr>
    </c:forEach>
    </tbody>
</table>
</section>
</main>
<script src="${formScriptUrl}"></script>
</body>
</html>
