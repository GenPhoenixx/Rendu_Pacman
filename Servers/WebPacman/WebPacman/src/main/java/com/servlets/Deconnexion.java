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

public class Deconnexion extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private static final Logger logger = LogManager.getLogger(Deconnexion.class);

	public static final String ATT_SESSION_USER = "sessionUtilisateur";

	public static final String VUE = "/";

	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		HttpSession session = request.getSession();
		/* Récupération de l'utilisateur avant d'invalider la session */
		Utilisateur utilisateur = (Utilisateur) session.getAttribute(ATT_SESSION_USER);
		if (utilisateur != null) {
			logger.info("Déconnexion de l'utilisateur : {}", utilisateur.getEmail());
		} else {
			logger.warn("Tentative de déconnexion sans session active.");
		}

		/* Destruction de la session en cours */
		session.invalidate();
		logger.debug("Session invalidée.");

		response.sendRedirect(request.getContextPath() + VUE);
	}
}