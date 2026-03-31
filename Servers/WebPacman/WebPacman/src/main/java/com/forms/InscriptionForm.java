package com.forms;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jasypt.util.password.ConfigurablePasswordEncryptor;

import com.beans.Utilisateur;
import com.dao.DAOException;
import com.dao.UtilisateurDao;

public final class InscriptionForm {

	private static final Logger logger = LogManager.getLogger(InscriptionForm.class);

	private static final String CHAMP_EMAIL = "email";
	private static final String CHAMP_PASS = "motdepasse";
	private static final String CHAMP_CONF = "confirmation";
	private static final String CHAMP_NOM = "nom";
	private static final String ALGO_CHIFFREMENT = "SHA-256";

	private String resultat;
	private Map<String, String> erreurs = new HashMap<String, String>();
	private UtilisateurDao utilisateurDao;

	public InscriptionForm(UtilisateurDao utilisateurDao) {
		this.utilisateurDao = utilisateurDao;
	}

	public String getResultat() {
		return resultat;
	}

	public Map<String, String> getErreurs() {
		return erreurs;
	}

	public Utilisateur inscrireUtilisateur(HttpServletRequest request) {
		String email = getValeurChamp(request, CHAMP_EMAIL);
		String motDePasse = getValeurChamp(request, CHAMP_PASS);
		String confirmation = getValeurChamp(request, CHAMP_CONF);
		String nom = getValeurChamp(request, CHAMP_NOM);

		Utilisateur utilisateur = new Utilisateur();
		try {
			traiterEmail(email, utilisateur);
			traiterMotsDePasse(motDePasse, confirmation, utilisateur);
			traiterNom(nom, utilisateur);

			if (erreurs.isEmpty()) {
				utilisateurDao.creer(utilisateur);
				resultat = "Succès de l'inscription.";
				logger.info("Inscription réussie pour : {}", email);
			} else {
				resultat = "Échec de l'inscription.";
				logger.warn("Échec de l'inscription pour : {} — erreurs : {}", email, erreurs);
			}
		} catch (DAOException e) {
			resultat = "Échec de l'inscription : une erreur imprévue est survenue, merci de réessayer dans quelques instants.";
			logger.error("Erreur DAO lors de l'inscription de '{}' : {}", email, e.getMessage());
		}

		return utilisateur;
	}

	/*
	 * Ajoute un message correspondant au champ spécifié à la map des erreurs.
	 */
	private void setErreur(String champ, String message) {
		erreurs.put(champ, message);
	}

	/*
	 * Méthode utilitaire qui retourne null si un champ est vide, et son contenu
	 * sinon.
	 */
	private static String getValeurChamp(HttpServletRequest request, String nomChamp) {
		String valeur = request.getParameter(nomChamp);
		if (valeur == null || valeur.trim().length() == 0) {
			return null;
		} else {
			return valeur.trim();
		}
	}

	/*
	 * Appel à la validation de l'adresse email reçue et initialisation de la
	 * propriété email du bean
	 */
	private void traiterEmail(String email, Utilisateur utilisateur) {
		try {
			validationEmail(email);
		} catch (FormValidationException e) {
			logger.debug("Validation email échouée pour '{}' : {}", email, e.getMessage());
			setErreur(CHAMP_EMAIL, e.getMessage());
		}
		utilisateur.setEmail(email);
	}

	private void traiterNom(String nom, Utilisateur utilisateur) {
		try {
			validationNom(nom);
		} catch (Exception e) {
			logger.debug("Validation nom échouée pour '{}' : {}", nom, e.getMessage());
			setErreur(CHAMP_NOM, e.getMessage());
		}
		utilisateur.setNom(nom);
	}

	/*
	 * Appel à la validation des mots de passe reçus, chiffrement du mot de passe et
	 * initialisation de la propriété motDePasse du bean
	 */
	private void traiterMotsDePasse(String motDePasse, String confirmation, Utilisateur utilisateur) {
		try {
			validationMotsDePasse(motDePasse, confirmation);
			/*
			 * Utilisation de la bibliothèque Jasypt pour chiffrer le mot de passe
			 * efficacement.
			 * 
			 * L'algorithme SHA-256 est ici utilisé, avec par défaut un salage aléatoire et
			 * un grand nombre d'itérations de la fonction de hashage.
			 * 
			 * La String retournée est de longueur 56 et contient le hash en Base64.
			 */
			ConfigurablePasswordEncryptor passwordEncryptor = new ConfigurablePasswordEncryptor();
			passwordEncryptor.setAlgorithm(ALGO_CHIFFREMENT);
			passwordEncryptor.setPlainDigest(false);
			String motDePasseChiffre = passwordEncryptor.encryptPassword(motDePasse);

			utilisateur.setMotDePasse(motDePasseChiffre);
		} catch (FormValidationException e) {
			logger.debug("Validation mot de passe échouée : {}", e.getMessage());
			setErreur(CHAMP_PASS, e.getMessage());
			setErreur(CHAMP_CONF, null);
		}

	}

	/* Validation du nom */
	private void validationNom(String nom) throws Exception {
		if (nom != null && nom.length() < 3) {
			throw new Exception("Le nom d'utilisateur doit contenir au moins 3 caractères.");
		} else if (utilisateurDao.trouverNom(nom) != null) {
			throw new FormValidationException("Ce nom est déjà utilisé, merci d'en choisir un autre.");
		}
	}

	/* Validation de l'adresse email */
	private void validationEmail(String email) throws FormValidationException {
		if (email != null) {
			if (!email.matches("([^.@]+)(\\.[^.@]+)*@([^.@]+\\.)+([^.@]+)")) {
				throw new FormValidationException("Merci de saisir une adresse mail valide.");
			} else if (utilisateurDao.trouver(email) != null) {
				throw new FormValidationException(
						"Cette adresse email est déjà utilisée, merci d'en choisir une autre.");
			}
		} else {
			throw new FormValidationException("Merci de saisir une adresse mail.");
		}
	}

	/* Validation du mot de passe */
	private void validationMotsDePasse(String motDePasse, String confirmation) throws FormValidationException {
		if (motDePasse != null && confirmation != null) {
			if (!motDePasse.equals(confirmation)) {
				throw new FormValidationException(
						"Les mots de passe entrés sont différents, merci de les saisir à nouveau.");
			} else if (motDePasse.length() < 3) {
				throw new FormValidationException("Les mots de passe doivent contenir au moins 3 caractères.");
			}
		} else {
			throw new FormValidationException("Merci de saisir et confirmer votre mot de passe.");
		}
	}
}
