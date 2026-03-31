package com.forms;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jasypt.util.password.ConfigurablePasswordEncryptor;

import com.beans.Utilisateur;
import com.dao.UtilisateurDao;

public final class ConnexionForm {

	private static final Logger logger = LogManager.getLogger(ConnexionForm.class);

	private static final String CHAMP_EMAIL = "email";
	private static final String CHAMP_PASS = "motdepasse";
	private static final String CHAMP_UTIL = "utilisateur";
	private static final String ALGO_CHIFFREMENT = "SHA-256";

	private UtilisateurDao utilisateurDao;

	private String resultat;
	private Map<String, String> erreurs = new HashMap<String, String>();

	public String getResultat() {
		return resultat;
	}

	public Map<String, String> getErreurs() {
		return erreurs;
	}

	public ConnexionForm(UtilisateurDao utilisateurDao) {
		this.utilisateurDao = utilisateurDao;
	}

	public Utilisateur connecterUtilisateur(HttpServletRequest request) {
		/* Récupération des champs du formulaire */
		String email = getValeurChamp(request, CHAMP_EMAIL);
		String motDePasse = getValeurChamp(request, CHAMP_PASS);

		Utilisateur utilisateur = new Utilisateur();
		Utilisateur vUtilisateurBdd;

		/* Validation du champ email. */
		try {
			validationEmail(email);
		} catch (Exception e) {
			logger.debug("Validation email échouée pour '{}' : {}", email, e.getMessage());
			setErreur(CHAMP_EMAIL, e.getMessage());
		}

		/* Validation du champ mot de passe. */
		try {
			validationMotDePasse(email, motDePasse);
		} catch (Exception e) {
			logger.debug("Validation mot de passe échouée : {}", e.getMessage());
			setErreur(CHAMP_PASS, e.getMessage());
		}
		// Si pas d'erreur on recherche l'utilisateur en base
		if (erreurs.isEmpty()) {
			vUtilisateurBdd = utilisateurDao.trouver(email);
			// L'utilisateur n'existe pas
			if (vUtilisateurBdd == null) {
				logger.warn("Tentative de connexion avec un email inexistant : {}", email);
				setErreur(CHAMP_UTIL, "E-mail ou mot de passe invalide");
				resultat = "Échec de la connexion.";
			} else {
				ConfigurablePasswordEncryptor passwordEncryptor = new ConfigurablePasswordEncryptor();
				passwordEncryptor.setAlgorithm(ALGO_CHIFFREMENT);
				passwordEncryptor.setPlainDigest(false);
				// Le mot de passe est incorrect
				if (!passwordEncryptor.checkPassword(motDePasse, vUtilisateurBdd.getMotDePasse())) {
					// Message 'vague' pour ne pas brut force et trouver les adresses mail
					// enregistré en base
					setErreur(CHAMP_UTIL, "E-mail ou mot de passe invalide");
					logger.warn("Mot de passe incorrect pour : {}", email);
					resultat = "Échec de la connexion.";
				}
				/* Initialisation du résultat global de la validation. */
				else {
					utilisateur.setEmail(email);
					utilisateur.setMotDePasse(null);
					utilisateur.setNom(vUtilisateurBdd.getNom());
					utilisateur.setId(vUtilisateurBdd.getId());
					resultat = "Succès de la connexion.";
					logger.debug("Validation du formulaire de connexion réussie pour : {}", email);
				}
			}
		} else {
			resultat = "Échec de la connexion.";
		}

		return utilisateur;
	}

	/**
	 * Valide l'adresse email saisie.
	 */
	private void validationEmail(String email) throws Exception {
		if (email != null && !email.matches("([^.@]+)(\\.[^.@]+)*@([^.@]+\\.)+([^.@]+)")) {
			throw new Exception("Merci de saisir une adresse mail valide.");
		}
	}

	/**
	 * Valide le mot de passe saisi.
	 */
	private void validationMotDePasse(String email, String motDePasse) throws Exception {
		if (motDePasse != null) {
			if (motDePasse.length() < 3) {
				throw new Exception("Le mot de passe doit contenir au moins 3 caractères.");
			}

		} else {
			throw new Exception("Merci de saisir votre mot de passe.");
		}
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
			return valeur;
		}
	}
}
