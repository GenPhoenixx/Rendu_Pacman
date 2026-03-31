package com.dao;

import static com.dao.DAOUtilitaire.fermeturesSilencieuses;
import static com.dao.DAOUtilitaire.initialisationRequetePreparee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.beans.Partie;

public class MysqlPartieDao implements PartieDao {

	private static final Logger logger = LogManager.getLogger(MysqlPartieDao.class);

	private static final String SQL_INSERT = "INSERT INTO Partie (date_partie) VALUES (NOW())";

	private DAOFactory daoFactory;

	MysqlPartieDao(DAOFactory daoFactory) {
		this.daoFactory = daoFactory;
	}

	@Override
	public void creer(Partie partie) throws DAOException {
		Connection connexion = null;
		PreparedStatement preparedStatement = null;
		ResultSet valeursAutoGenerees = null;

		logger.debug("Création d'une nouvelle partie.");

		try {
			connexion = daoFactory.getConnection();
			preparedStatement = initialisationRequetePreparee(connexion, SQL_INSERT, true);
			int statut = preparedStatement.executeUpdate();

			if (statut == 0) {
				throw new DAOException("Échec de la création de la partie, aucune ligne ajoutée.");
			}

			valeursAutoGenerees = preparedStatement.getGeneratedKeys();
			if (valeursAutoGenerees.next()) {
				partie.setId(valeursAutoGenerees.getLong(1));
				logger.info("Partie créée avec succès (id={}).", partie.getId());
			} else {
				throw new DAOException("Échec de la création de la partie, aucun ID auto-généré retourné.");
			}
		} catch (SQLException e) {
			logger.error("Erreur SQL lors de la création d'une partie : {}", e.getMessage());
			throw new DAOException(e);
		} finally {
			fermeturesSilencieuses(valeursAutoGenerees, preparedStatement, connexion);
		}
	}
}