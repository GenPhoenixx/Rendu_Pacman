package com.config;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.dao.DAOFactory;

public class InitialisationDaoFactory implements ServletContextListener {
	private static final Logger logger = LogManager.getLogger(InitialisationDaoFactory.class);
	private static final String ATT_DAO_FACTORY = "daofactory";

	private DAOFactory daoFactory;

	@Override
	public void contextInitialized(ServletContextEvent event) {
		logger.info("Démarrage de l'application — initialisation de la DAOFactory.");
		ServletContext servletContext = event.getServletContext();
		try {
			this.daoFactory = DAOFactory.getInstance();
			servletContext.setAttribute(ATT_DAO_FACTORY, this.daoFactory);
			logger.info("DAOFactory initialisée et enregistrée dans le contexte.");
		} catch (Exception e) {
			logger.error("Échec de l'initialisation de la DAOFactory : {}", e.getMessage());
			throw e;
		}
	}

	@Override
	public void contextDestroyed(ServletContextEvent event) {
		logger.info("Arrêt de l'application — destruction du contexte.");
	}
}
