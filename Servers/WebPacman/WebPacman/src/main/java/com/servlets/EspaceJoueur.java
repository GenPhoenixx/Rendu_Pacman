package com.servlets;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.beans.Participation;
import com.beans.StatistiquesJoueur;
import com.beans.Utilisateur;
import com.dao.DAOFactory;
import com.dao.ParticipationDao;

public class EspaceJoueur extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final Logger logger = LogManager.getLogger(EspaceJoueur.class);

	public static final String CONF_DAO_FACTORY = "daofactory";
	public static final String ATT_SESSION_USER = "sessionUtilisateur";
	public static final String ATT_STATISTIQUES = "statistiques";
	public static final String ATT_HISTORIQUE = "historique";
	public static final String VUE = "/WEB-INF/restreint/espaceJoueur.jsp";

	private ParticipationDao participationDao;

	@Override
	public void init() throws ServletException {
		this.participationDao = ((DAOFactory) getServletContext().getAttribute(CONF_DAO_FACTORY)).getParticipationDao();
		logger.info("Servlet EspaceJoueur initialisée.");
	}

	@Override
	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession();
		Utilisateur utilisateur = (Utilisateur) session.getAttribute(ATT_SESSION_USER);

		if (utilisateur == null) {
			logger.warn("Accès à l'espace joueur sans utilisateur en session.");
			response.sendRedirect(request.getContextPath() + "/connexion");
			return;
		}

		logger.debug("Chargement de l'espace joueur pour : {}", utilisateur.getEmail());

		/* Récupération des statistiques et de l'historique du joueur */
		StatistiquesJoueur statistiques = participationDao.trouverStatistiques(utilisateur.getId());
		List<Participation> historique = participationDao.trouverHistorique(utilisateur.getId());

		logger.info("Espace joueur chargé pour : {} ({} parties jouées).", utilisateur.getEmail(),
				statistiques != null ? statistiques.getPartiesJouees() : 0);

		request.setAttribute("utilisateur", utilisateur);
		request.setAttribute(ATT_STATISTIQUES, statistiques);
		request.setAttribute(ATT_HISTORIQUE, historique);

		this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
	}
}