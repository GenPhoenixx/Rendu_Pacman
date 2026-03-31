<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<nav class="site-nav">
    <a href="<c:url value="/"/>" class="nav-logo">PAC<span>&#9679;</span>MAN</a>
    <div class="nav-links">
        <a href="<c:url value="/"/>">Accueil</a>
        <a href="<c:url value="/classement"/>">Classement</a>
        <c:choose>
            <c:when test="${not empty sessionScope.sessionUtilisateur}">
                <a href="<c:url value="/espaceJoueur"/>">Mon Espace</a>
                <a href="<c:url value="/deconnexion"/>" class="nav-logout">Quitter</a>
            </c:when>
            <c:otherwise>
                <a href="<c:url value="/connexion"/>">Connexion</a>
                <a href="<c:url value="/inscription"/>">Inscription</a>
            </c:otherwise>
        </c:choose>
    </div>
</nav>
