<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>PAC-MAN — Accueil</title>
    <link type="text/css" rel="stylesheet" href="<c:url value="/inc/form.css"/>" />
</head>
<body>

    <jsp:include page="/WEB-INF/inc/_nav.jsp"/>

    <div class="hero">
        <h1 class="hero-logo">PAC<span>&#9679;</span>MAN</h1>
        <p class="hero-sub">ARCADE MULTIJOUEUR</p>

        <div class="hero-actions">
            <c:choose>
                <c:when test="${not empty sessionScope.sessionUtilisateur}">
                    <a href="<c:url value="/espaceJoueur"/>" class="btn btn-primary">&#9654; MON ESPACE</a>
                    <a href="<c:url value="/classement"/>"   class="btn btn-secondary">&#127942; CLASSEMENT</a>
                </c:when>
                <c:otherwise>
                    <a href="<c:url value="/connexion"/>"   class="btn btn-primary">&#9654; SE CONNECTER</a>
                    <a href="<c:url value="/inscription"/>" class="btn btn-secondary">&#43; S'INSCRIRE</a>
                    <a href="<c:url value="/classement"/>"  class="btn btn-secondary">&#127942; CLASSEMENT</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

</body>
</html>
