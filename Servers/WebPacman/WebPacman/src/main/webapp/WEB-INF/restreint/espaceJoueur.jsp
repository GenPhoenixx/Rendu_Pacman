<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>PAC-MAN — Espace Joueur</title>
    <link type="text/css" rel="stylesheet" href="<c:url value="/inc/form.css"/>" />
</head>
<body>

    <jsp:include page="/WEB-INF/inc/_nav.jsp"/>

    <div class="page-wrapper">

        <h1 class="page-title">&#9679; ${utilisateur.nom}</h1>
        <p class="page-subtitle">ESPACE JOUEUR</p>

        <!-- Statistiques globales -->
        <h2 class="section-title">MES STATISTIQUES</h2>

        <c:choose>
            <c:when test="${not empty statistiques and statistiques.partiesJouees > 0}">
                <div class="stats-grid">
                    <div class="stat-card">
                        <span class="stat-label">Parties jouées</span>
                        <span class="stat-value">${statistiques.partiesJouees}</span>
                    </div>
                    <div class="stat-card victoires">
                        <span class="stat-label">Victoires</span>
                        <span class="stat-value">${statistiques.partiesGagnees}</span>
                    </div>
                    <div class="stat-card defaites">
                        <span class="stat-label">Défaites</span>
                        <span class="stat-value">${statistiques.partiesPerdues}</span>
                    </div>
                    <div class="stat-card score">
                        <span class="stat-label">Meilleur score</span>
                        <span class="stat-value">${statistiques.meilleurScore}</span>
                    </div>
                    <div class="stat-card">
                        <span class="stat-label">Score moyen</span>
                        <span class="stat-value">
                            <fmt:formatNumber value="${statistiques.scoreMoyen}" maxFractionDigits="0"/>
                        </span>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <p class="empty-message">&#9679; &#9679; &#9679; AUCUNE PARTIE JOUÉE &#9679; &#9679; &#9679;</p>
            </c:otherwise>
        </c:choose>

        <hr class="separator"/>

        <!-- Historique des parties -->
        <h2 class="section-title">HISTORIQUE DES PARTIES</h2>

        <c:choose>
            <c:when test="${not empty historique}">
                <table class="arcade-table">
                    <thead>
                        <tr>
                            <th>DATE</th>
                            <th>SCORE</th>
                            <th>RÉSULTAT</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="participation" items="${historique}">
                            <tr>
                                <td>${participation.datePartie}</td>
                                <td class="score-val">${participation.score}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${participation.estGagnant}">
                                            <span class="badge victoire">VICTOIRE</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge defaite">DÉFAITE</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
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
