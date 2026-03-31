package com.dao;

import static com.dao.DAOUtilitaire.fermeturesSilencieuses;
import static com.dao.DAOUtilitaire.initialisationRequetePreparee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.beans.Utilisateur;

public class MysqlUtilisateurDaoImpl implements UtilisateurDao {

	private static final Logger logger = LogManager.getLogger(MysqlUtilisateurDaoImpl.class);

	private static final String SQL_SELECT_PAR_EMAIL = "SELECT id, email, nom, mot_de_passe, date_inscription FROM Utilisateur WHERE email = ?";
	private static final String SQL_SELECT_PAR_NOM = "SELECT id, email, nom, mot_de_passe, date_inscription FROM Utilisateur WHERE nom = ?";
	private static final String SQL_INSERT = "INSERT INTO Utilisateur (email, mot_de_passe, nom, date_inscription) VALUES (?, ?, ?, NOW())";
	private DAOFactory daoFactory;

	MysqlUtilisateurDaoImpl(DAOFactory daoFactory) {
		this.daoFactory = daoFactory;
	}

	/* Implémentation de la méthode définie dans l'interface UtilisateurDao */
	@Override
	public Utilisateur trouver(String email) throws DAOException {
		Connection connexion = null;
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;
		Utilisateur utilisateur = null;

		logger.debug("Recherche de l'utilisateur avec l'email : {}", email);

		try {
			/* Récupération d'une connexion depuis la Factory */
			connexion = daoFactory.getConnection();
			preparedStatement = initialisationRequetePreparee(connexion, SQL_SELECT_PAR_EMAIL, false, email);
			resultSet = preparedStatement.executeQuery();
			/* Parcours de la ligne de données de l'éventuel ResulSet retourné */
			if (resultSet.next()) {
				utilisateur = map(resultSet);
			}
			if (utilisateur != null) {
				logger.info("Utilisateur trouvé : {}", email);
			} else {
				logger.warn("Aucun utilisateur trouvé pour : {}", email);
			}
		} catch (SQLException e) {
			logger.error("Erreur SQL lors de la recherche de l'utilisateur : {}", e.getMessage());
			throw new DAOException(e);
		} finally {
			fermeturesSilencieuses(resultSet, preparedStatement, connexion);
		}

		return utilisateur;
	}

	@Override
	public Utilisateur trouverNom(String nom) throws DAOException {
		Connection connexion = null;
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;
		Utilisateur utilisateur = null;

		logger.debug("Recherche de l'utilisateur avec le pseudo : {}", nom);

		try {
			/* Récupération d'une connexion depuis la Factory */
			connexion = daoFactory.getConnection();
			preparedStatement = initialisationRequetePreparee(connexion, SQL_SELECT_PAR_NOM, false, nom);
			resultSet = preparedStatement.executeQuery();
			/* Parcours de la ligne de données de l'éventuel ResulSet retourné */
			if (resultSet.next()) {
				utilisateur = map(resultSet);
			}
			if (utilisateur != null) {
				logger.info("Utilisateur trouvé : {}", nom);
			} else {
				logger.warn("Aucun utilisateur trouvé pour : {}", nom);
			}
		} catch (SQLException e) {
			logger.error("Erreur SQL lors de la recherche de l'utilisateur : {}", e.getMessage());
			throw new DAOException(e);
		} finally {
			fermeturesSilencieuses(resultSet, preparedStatement, connexion);
		}

		return utilisateur;

	}

	/* Implémentation de la méthode définie dans l'interface UtilisateurDao */
	@Override
	public void creer(Utilisateur utilisateur) throws DAOException {
		Connection connexion = null;
		PreparedStatement preparedStatement = null;
		ResultSet valeursAutoGenerees = null;

		logger.debug("Création d'un nouvel utilisateur : {}", utilisateur.getEmail());

		try {
			connexion = daoFactory.getConnection();
			preparedStatement = initialisationRequetePreparee(connexion, SQL_INSERT, true, utilisateur.getEmail(),
					utilisateur.getMotDePasse(), utilisateur.getNom());

			int statut = preparedStatement.executeUpdate();
			if (statut == 0) {
				throw new DAOException("Échec de la création de l'utilisateur, aucune ligne ajoutée dans la table.");
			}

			valeursAutoGenerees = preparedStatement.getGeneratedKeys();
			if (valeursAutoGenerees.next()) {
				utilisateur.setId(valeursAutoGenerees.getLong(1));
				logger.info("Utilisateur créé avec succès : {} (id={})", utilisateur.getEmail(), utilisateur.getId());
			} else {
				throw new DAOException("Échec de la création de l'utilisateur en base, aucun ID auto-généré retourné.");
			}
		} catch (SQLException e) {
			logger.error("Erreur SQL lors de la création de l'utilisateur '{}' : {}", utilisateur.getEmail(),
					e.getMessage());
			throw new DAOException(e);
		} finally {
			fermeturesSilencieuses(valeursAutoGenerees, preparedStatement, connexion);
		}
	}

	/*
	 * Simple méthode utilitaire permettant de faire la correspondance (le mapping)
	 * entre une ligne issue de la table des utilisateurs (un ResultSet) et un bean
	 * Utilisateur.
	 */
	private static Utilisateur map(ResultSet resultSet) throws SQLException {
		Utilisateur utilisateur = new Utilisateur();
		utilisateur.setId(resultSet.getLong("id"));
		utilisateur.setEmail(resultSet.getString("email"));
		utilisateur.setMotDePasse(resultSet.getString("mot_de_passe"));
		utilisateur.setNom(resultSet.getString("nom"));
		utilisateur.setDateInscription(resultSet.getTimestamp("date_inscription"));
		return utilisateur;
	}
}
