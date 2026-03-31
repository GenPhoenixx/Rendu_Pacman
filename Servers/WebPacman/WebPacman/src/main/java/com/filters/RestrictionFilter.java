package com.filters;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RestrictionFilter implements Filter {
	private static final Logger logger = LogManager.getLogger(RestrictionFilter.class);

	public static final String ACCES_CONNEXION = "/connexion";
	public static final String ATT_SESSION_USER = "sessionUtilisateur";

	public void init(FilterConfig config) throws ServletException {
		logger.info("RestrictionFilter initialisé.");
	}

	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) res;

		/* Non-filtrage des ressources statiques */
		String chemin = request.getRequestURI().substring(request.getContextPath().length());
		if (chemin.startsWith("/inc")) {
			chain.doFilter(request, response);
			return;
		}

		HttpSession session = request.getSession();

		if (session.getAttribute(ATT_SESSION_USER) == null) {
			logger.warn("Accès non autorisé à '{}' — redirection vers la page de connexion.", chemin);
			request.getRequestDispatcher(ACCES_CONNEXION).forward(request, response);
		} else {
			logger.debug("Accès autorisé à '{}'.", chemin);
			chain.doFilter(request, response);
		}
	}

	public void destroy() {
		logger.info("RestrictionFilter détruit.");
	}
}
