package com.servlets;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.beans.Utilisateur;
import com.dao.DAOFactory;
import com.dao.UtilisateurDao;
import com.forms.InscriptionForm;

public class Inscription extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = LogManager.getLogger(Inscription.class);

	public static final String CONF_DAO_FACTORY = "daofactory";
	public static final String ATT_USER = "utilisateur";
	public static final String ATT_FORM = "form";
	public static final String VUE = "/WEB-INF/inscription.jsp";

	private UtilisateurDao utilisateurDao;

	public void init() throws ServletException {
		this.utilisateurDao = ((DAOFactory) getServletContext().getAttribute(CONF_DAO_FACTORY)).getUtilisateurDao();
		logger.info("Servlet Inscription initialisée.");
	}

	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		logger.debug("Affichage de la page d'inscription.");
		this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
	}

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String email = request.getParameter("email");
		logger.info("Tentative d'inscription pour : {}", email);

		InscriptionForm form = new InscriptionForm(utilisateurDao);
		Utilisateur utilisateur = form.inscrireUtilisateur(request);

		if (form.getErreurs().isEmpty()) {
			logger.info("Inscription réussie pour : {}", email);
			response.sendRedirect(request.getContextPath() + "/connexion");
		} else {
			logger.warn("Échec de l'inscription pour : {} — erreurs : {}", email, form.getErreurs());
			request.setAttribute(ATT_FORM, form);
			request.setAttribute(ATT_USER, utilisateur);
			this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
		}
	}
}
