package com.servlets;

import java.io.BufferedReader;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.beans.Participation;
import com.beans.Partie;
import com.beans.Utilisateur;
import com.dao.DAOFactory;
import com.dao.ParticipationDao;
import com.dao.PartieDao;
import com.dao.UtilisateurDao;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

public class FinDePartieAPI extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final Logger logger = LogManager.getLogger(FinDePartieAPI.class);

	public static final String CONF_DAO_FACTORY = "daofactory";

	private UtilisateurDao utilisateurDao;
	private PartieDao partieDao;
	private ParticipationDao participationDao;
	private Gson gson;

	@Override
	public void init() throws ServletException {
		DAOFactory daoFactory = (DAOFactory) getServletContext().getAttribute(CONF_DAO_FACTORY);
		this.utilisateurDao = daoFactory.getUtilisateurDao();
		this.partieDao = daoFactory.getPartieDao();
		this.participationDao = daoFactory.getParticipationDao();
		this.gson = new Gson();
		logger.info("Servlet FinDePartieAPI initialisée.");
	}

	/**
	 * POST /api/partie
	 *
	 * Corps attendu (JSON) : { "scores": { "Coyote": 5500, "michel": 3200 } }
	 *
	 *@formatter:off
	 * Réponses : 
	 * ->201 Created — partie enregistrée avec succès 
	 * ->400 Bad Request — JSON manquant, malformé ou map vide 
	 * ->500 Internal Server Error — erreur serveur inattendue
	 * @formatter:on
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
			logger.warn("FinDePartieAPI : corps de la requête vide.");
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Corps JSON manquant.");
			return;
		}

		/* --- 2. Désérialisation du JSON ---------------------------------- */
		RequeteFinDePartie requete;
		try {
			requete = gson.fromJson(corps.toString(), RequeteFinDePartie.class);
		} catch (JsonSyntaxException e) {
			logger.warn("FinDePartieAPI : JSON malformé — {}", e.getMessage());
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "JSON malformé.");
			return;
		}

		if (requete == null || requete.getScores() == null || requete.getScores().isEmpty()) {
			logger.warn("FinDePartieAPI : map 'scores' manquante ou vide.");
			response.sendError(HttpServletResponse.SC_BAD_REQUEST,
					"La map 'scores' est requise et ne peut pas être vide.");
			return;
		}

		List<RequeteFinDePartie.Joueur> scores = requete.getScores();
		logger.info("FinDePartieAPI : réception des scores pour {} joueurs.", scores.size());

		try {

			/* --- 4. Création de la partie en base ------------------------ */
			Partie partie = new Partie();
			partieDao.creer(partie);
			logger.info("FinDePartieAPI : partie créée (id={}).", partie.getId());

			/* --- 5. Enregistrement des participations -------------------- */
			int joueursSauvegardes = 0;
			int joueursIgnores = 0;

			for (RequeteFinDePartie.Joueur entree : scores) {
				String pseudo = entree.pseudo;
				int score = entree.score;

				Utilisateur utilisateur = utilisateurDao.trouverNom(pseudo);

				if (utilisateur == null) {
					logger.warn("FinDePartieAPI : joueur '{}' introuvable en base, participation ignorée.", pseudo);
					joueursIgnores++;
					continue;
				}

				boolean estGagnant = entree.isWinner;

				Participation participation = new Participation();
				participation.setIdPartie(partie.getId().longValue());
				participation.setIdUtilisateur(utilisateur.getId());
				participation.setScore(score);
				participation.setEstGagnant(estGagnant);

				participationDao.creer(participation);

				logger.debug("FinDePartieAPI : participation enregistrée — joueur='{}', score={}, gagnant={}.", pseudo,
						score, estGagnant);

				joueursSauvegardes++;
			}

			logger.info(
					"FinDePartieAPI : partie id={} enregistrée — {} participation(s) sauvegardée(s), {} ignorée(s).",
					partie.getId(), joueursSauvegardes, joueursIgnores);

			response.setStatus(HttpServletResponse.SC_CREATED);

		} catch (Exception e) {
			logger.error("FinDePartieAPI : erreur inattendue — {}", e.getMessage());
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur serveur.");
		}
	}

	/**
	 * Classe interne représentant le corps JSON attendu. Correspond à
	 * PostEndMatch.java côté jeu.
	 */

	private class RequeteFinDePartie {

		class Joueur{
			String pseudo;
			int score;
			boolean isWinner;
		}

		private List<Joueur> scores; // Liste des joueurs avec leur score et s'ils ont gagné ou perdu

		public List<Joueur> getScores() {
			return scores;
		}
	}
}
