<%@ page pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>PAC-MAN — Connexion</title>
    <link type="text/css" rel="stylesheet" href="<c:url value="/inc/form.css"/>" />
</head>
<body>

    <jsp:include page="/WEB-INF/inc/_nav.jsp"/>

    <div class="form-wrapper">
        <div class="form-card">

            <h1 class="form-title">CONNEXION</h1>
            <p class="form-intro">Entrez vos identifiants pour jouer</p>

            <form method="post" action="connexion">

                <div class="form-group">
                    <label for="email">Adresse email <span class="requis">*</span></label>
                    <input type="email" id="email" name="email"
                           value="<c:out value="${utilisateur.email}"/>"
                           maxlength="60" />
                    <span class="erreur">${form.erreurs['email']}</span>
                </div>

                <div class="form-group">
                    <label for="motdepasse">Mot de passe <span class="requis">*</span></label>
                    <input type="password" id="motdepasse" name="motdepasse"
                           maxlength="20" />
                    <span class="erreur">${form.erreurs['motdepasse']}</span>
                </div>

                <span class="erreur">${form.erreurs['utilisateur']}</span>

                <input type="submit" value="&#9654; CONNEXION" />

                <c:if test="${not empty form.resultat}">
                    <p class="form-result ${empty form.erreurs ? 'succes' : 'erreur'}">
                        ${form.resultat}
                    </p>
                </c:if>

                <c:if test="${not empty sessionScope.sessionUtilisateur}">
                    <p class="succes" style="text-align:center; margin-top:12px;">
                        Connecté en tant que : ${sessionScope.sessionUtilisateur.email}
                    </p>
                </c:if>

            </form>

            <div class="form-footer">
                Pas encore inscrit ?
                <a href="<c:url value="/inscription"/>">Créer un compte</a>
            </div>

        </div>
    </div>

</body>
</html>
