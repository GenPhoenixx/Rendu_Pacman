<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>PAC-MAN — Classement</title>
    <link type="text/css" rel="stylesheet" href="<c:url value="/inc/form.css"/>" />
</head>
<body>

    <jsp:include page="/WEB-INF/inc/_nav.jsp"/>

    <div class="page-wrapper">

        <h1 class="page-title">&#127942; HIGH SCORES</h1>
        <p class="page-subtitle">CLASSEMENT GÉNÉRAL</p>

        <c:choose>
            <c:when test="${not empty classement}">
                <table class="arcade-table">
                    <thead>
                        <tr>
                            <th>#</th>
                            <th>JOUEUR</th>
                            <th>PARTIES</th>
                            <th>VICTOIRES</th>
                            <th>DÉFAITES</th>
                            <th>MEILLEUR SCORE</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="stats" items="${classement}" varStatus="boucle">
                            <tr>
                                <c:choose>
                                    <c:when test="${boucle.index == 0}">
                                        <td class="rank rank-1">&#9733; 1</td>
                                    </c:when>
                                    <c:when test="${boucle.index == 1}">
                                        <td class="rank rank-2">&#9733; 2</td>
                                    </c:when>
                                    <c:when test="${boucle.index == 2}">
                                        <td class="rank rank-3">&#9733; 3</td>
                                    </c:when>
                                    <c:otherwise>
                                        <td class="rank">${boucle.index + 1}</td>
                                    </c:otherwise>
                                </c:choose>
                                <td class="player-name">${stats.nomUtilisateur}</td>
                                <td>${stats.partiesJouees}</td>
                                <td class="win-val">${stats.partiesGagnees}</td>
                                <td class="lose-val">${stats.partiesPerdues}</td>
                                <td class="score-val">${stats.meilleurScore}</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:when>
            <c:otherwise>
                <p class="empty-message">&#9679; &#9679; &#9679; AUCUNE PARTIE JOUÉE &#9679; &#9679; &#9679;</p>
            </c:otherwise>
        </c:choose>

    </div>
</body>
</html>
