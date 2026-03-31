package com.servlets;

import java.io.BufferedReader;
import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jasypt.util.password.ConfigurablePasswordEncryptor;

import com.beans.Utilisateur;
import com.dao.DAOFactory;
import com.dao.UtilisateurDao;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

public class ConnexionAPI extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final Logger logger = LogManager.getLogger(ConnexionAPI.class);

	public static final String CONF_DAO_FACTORY = "daofactory";
	private static final String ALGO_CHIFFREMENT = "SHA-256";

	private UtilisateurDao utilisateurDao;
	private Gson gson;

	@Override
	public void init() throws ServletException {
		this.utilisateurDao = ((DAOFactory) getServletContext().getAttribute(CONF_DAO_FACTORY)).getUtilisateurDao();
		this.gson = new Gson();
		logger.info("Servlet ConnexionAPI initialisée.");
	}

	/**
	 * POST /api/connexion
	 * 
	 * Corps attendu (JSON) : { "pseudo": "Coyote", "mdp": "monMotDePasse" }
	 * 
	 * Réponses : 200 OK — identifiants valides 400 Bad Request — JSON manquant ou
	 * malformé 401 Unauthorized — pseudo ou mot de passe incorrect 500 Internal
	 * Server Error — erreur serveur inattendue
	 */
	@Override
	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		/* --- 1. Lecture du corps JSON ------------------------------------ */
		StringBuilder corps = new StringBuilder();
		try (BufferedReader reader = request.getReader()) {
			String ligne;
			while ((ligne = reader.readLine()) != null) {
				corps.append(ligne);
			}
		}

		if (corps.toString().trim().isEmpty()) {
			logger.warn("ConnexionAPI : corps de la requête vide.");
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Corps JSON manquant.");
			return;
		}

		/* --- 2. Désérialisation du JSON ---------------------------------- */
		RequeteConnexion requete;
		try {
			requete = gson.fromJson(corps.toString(), RequeteConnexion.class);
		} catch (JsonSyntaxException e) {
			logger.warn("ConnexionAPI : JSON malformé — {}", e.getMessage());
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "JSON malformé.");
			return;
		}

		if (requete == null || requete.getPseudo() == null || requete.getMdp() == null) {
			logger.warn("ConnexionAPI : champs 'pseudo' ou 'mdp' manquants.");
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Champs 'pseudo' et 'mdp' requis.");
			return;
		}

		logger.info("ConnexionAPI : tentative de connexion pour le pseudo '{}'.", requete.getPseudo());

		/* --- 3. Recherche de l'utilisateur en base ---------------------- */
		try {
			Utilisateur utilisateur = utilisateurDao.trouverNom(requete.getPseudo());

			if (utilisateur == null) {
				logger.warn("ConnexionAPI : pseudo '{}' introuvable.", requete.getPseudo());
				response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Pseudo ou mot de passe invalide.");
				return;
			}

			/* --- 4. Vérification du mot de passe ------------------------ */
			ConfigurablePasswordEncryptor passwordEncryptor = new ConfigurablePasswordEncryptor();
			passwordEncryptor.setAlgorithm(ALGO_CHIFFREMENT);
			passwordEncryptor.setPlainDigest(false);

			if (!passwordEncryptor.checkPassword(requete.getMdp(), utilisateur.getMotDePasse())) {
				logger.warn("ConnexionAPI : mot de passe incorrect pour '{}'.", requete.getPseudo());
				response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Pseudo ou mot de passe invalide.");
				return;
			}

			/* --- 5. Connexion réussie ------------------------------------ */
			logger.info("ConnexionAPI : connexion réussie pour '{}'.", requete.getPseudo());
			response.setStatus(HttpServletResponse.SC_OK);

		} catch (Exception e) {
			logger.error("ConnexionAPI : erreur inattendue — {}", e.getMessage());
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur serveur.");
		}
	}

	/**
	 * Classe interne représentant le corps JSON attendu. Correspond exactement à
	 * RequestConnect.java côté jeu.
	 */
	private static class RequeteConnexion {
		private String pseudo;
		private String mdp;

		public String getPseudo() {
			return pseudo;
		}

		public String getMdp() {
			return mdp;
		}
	}
}