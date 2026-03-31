package com.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class MysqlDAOFactory extends DAOFactory {

	private static final String PROPERTY_URL = "url";
	private static final String PROPERTY_DRIVER = "driver";
	private static final String PROPERTY_NOM_UTILISATEUR = "nomutilisateur";
	private static final String PROPERTY_MOT_DE_PASSE = "motdepasse";

	private String url;
	private String username;
	private String password;

	MysqlDAOFactory(Properties properties) throws DAOConfigurationException {
		String driver = properties.getProperty(PROPERTY_DRIVER);
		this.url = properties.getProperty(PROPERTY_URL);
		this.username = properties.getProperty(PROPERTY_NOM_UTILISATEUR);
		this.password = properties.getProperty(PROPERTY_MOT_DE_PASSE);

		try {
			Class.forName(driver);
		} catch (ClassNotFoundException e) {
			throw new DAOConfigurationException("Driver MySQL introuvable dans le classpath.", e);
		}
	}

	@Override
	Connection getConnection() throws SQLException {
		return DriverManager.getConnection(url, username, password);
	}

	@Override
	public UtilisateurDao getUtilisateurDao() {
		return new MysqlUtilisateurDaoImpl(this);
	}

	@Override
	public PartieDao getPartieDao() {
		return new MysqlPartieDao(this);
	}

	@Override
	public ParticipationDao getParticipationDao() {
		return new MysqlParticipationDao(this);
	}
}