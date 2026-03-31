package com.servlets;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.beans.StatistiquesJoueur;
import com.dao.DAOFactory;
import com.dao.ParticipationDao;

public class Classement extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final Logger logger = LogManager.getLogger(Classement.class);

	public static final String CONF_DAO_FACTORY = "daofactory";
	public static final String ATT_CLASSEMENT = "classement";
	public static final String VUE = "/WEB-INF/classement.jsp";

	private ParticipationDao participationDao;

	@Override
	public void init() throws ServletException {
		this.participationDao = ((DAOFactory) getServletContext().getAttribute(CONF_DAO_FACTORY)).getParticipationDao();
		logger.info("Servlet Classement initialisée.");
	}

	@Override
	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		logger.debug("Affichage du classement public.");

		List<StatistiquesJoueur> classement = participationDao.trouverClassement();
		logger.info("Classement chargé : {} joueurs.", classement.size());

		request.setAttribute(ATT_CLASSEMENT, classement);
		this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
	}
}