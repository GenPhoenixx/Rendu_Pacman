<%@ page pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>PAC-MAN — Inscription</title>
    <link type="text/css" rel="stylesheet" href="<c:url value="/inc/form.css"/>" />
</head>
<body>

    <jsp:include page="/WEB-INF/inc/_nav.jsp"/>

    <div class="form-wrapper">
        <div class="form-card">

            <h1 class="form-title">INSCRIPTION</h1>
            <p class="form-intro">Crée ton compte et rejoins la partie</p>

            <form method="post" action="inscription">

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

                <div class="form-group">
                    <label for="confirmation">Confirmer le mot de passe <span class="requis">*</span></label>
                    <input type="password" id="confirmation" name="confirmation"
                           maxlength="20" />
                    <span class="erreur">${form.erreurs['confirmation']}</span>
                </div>

                <div class="form-group">
                    <label for="nom">Nom d'utilisateur</label>
                    <input type="text" id="nom" name="nom"
                           value="<c:out value="${utilisateur.nom}"/>"
                           maxlength="20" />
                    <span class="erreur">${form.erreurs['nom']}</span>
                </div>

                <input type="submit" value="&#43; CRÉER MON COMPTE" />

                <c:if test="${not empty form.resultat}">
                    <p class="form-result ${empty form.erreurs ? 'succes' : 'erreur'}">
                        ${form.resultat}
                    </p>
                </c:if>

            </form>

            <div class="form-footer">
                Déjà inscrit ?
                <a href="<c:url value="/connexion"/>">Se connecter</a>
            </div>

        </div>
    </div>

</body>
</html>
