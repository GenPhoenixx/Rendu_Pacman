package com.servlets;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.beans.Utilisateur;
import com.dao.DAOFactory;
import com.dao.UtilisateurDao;
import com.forms.ConnexionForm;

public class Connexion extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = LogManager.getLogger(Connexion.class);

	public static final String CONF_DAO_FACTORY = "daofactory";
	public static final String ATT_USER = "utilisateur";
	public static final String ATT_FORM = "form";
	public static final String ATT_SESSION_USER = "sessionUtilisateur";
	public static final String VUE = "/WEB-INF/connexion.jsp";
	public static final String ESPACE_JOUEUR = "/espaceJoueur";

	private UtilisateurDao utilisateurDao;

	public void init() throws ServletException {
		/* Récupération d'une instance de notre DAO Utilisateur */
		this.utilisateurDao = ((DAOFactory) getServletContext().getAttribute(CONF_DAO_FACTORY)).getUtilisateurDao();
	}

	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		/* Affichage de la page de connexion */
		this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
	}

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ConnexionForm form = new ConnexionForm(utilisateurDao);
		Utilisateur utilisateur = form.connecterUtilisateur(request);
		HttpSession session = request.getSession();

		// On lit l'email depuis la requête, toujours disponible
		String email = request.getParameter("email");
		logger.info("Tentative de connexion pour : {}", email);

		if (form.getErreurs().isEmpty()) {
			session.setAttribute(ATT_SESSION_USER, utilisateur);
			logger.info("Connexion réussie pour : {}", email);
			// connexion réussi -> redirige vers la page espace joueur
			response.sendRedirect(request.getContextPath() + ESPACE_JOUEUR);
		} else {
			session.setAttribute(ATT_SESSION_USER, null);
			request.setAttribute(ATT_FORM, form);
			request.setAttribute(ATT_USER, utilisateur);
			logger.warn("Échec de connexion pour : {}", email);
			// connexion echoué reste sur la page de connexion
			this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
		}
	}
}
