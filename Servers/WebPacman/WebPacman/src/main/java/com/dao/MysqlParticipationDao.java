package com.dao;

import static com.dao.DAOUtilitaire.fermeturesSilencieuses;
import static com.dao.DAOUtilitaire.initialisationRequetePreparee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.beans.Participation;
import com.beans.StatistiquesJoueur;

public class MysqlParticipationDao implements ParticipationDao {

	private static final Logger logger = LogManager.getLogger(MysqlParticipationDao.class);

	private static final String SQL_INSERT = "INSERT INTO Participation (id_partie, id_utilisateur, score, est_gagnant) VALUES (?, ?, ?, ?)";

	private static final String SQL_STATISTIQUES = "SELECT " + "  COUNT(*)                     AS parties_jouees, "
			+ "  SUM(est_gagnant = TRUE)       AS parties_gagnees, "
			+ "  SUM(est_gagnant = FALSE)      AS parties_perdues, "
			+ "  COALESCE(MAX(score), 0)       AS meilleur_score, " + "  COALESCE(AVG(score), 0)       AS score_moyen "
			+ "FROM Participation " + "WHERE id_utilisateur = ?";

	private static final String SQL_HISTORIQUE = "SELECT p.id, p.id_partie, p.id_utilisateur, p.score, p.est_gagnant, "
			+ "       pa.date_partie " + "FROM Participation p " + "JOIN Partie pa ON pa.id = p.id_partie "
			+ "WHERE p.id_utilisateur = ? " + "ORDER BY pa.date_partie DESC";

	private static final String SQL_CLASSEMENT = "SELECT u.id AS id_utilisateur, u.nom AS nom_utilisateur, "
			+ "       COUNT(*)                    AS parties_jouees, "
			+ "       SUM(p.est_gagnant = TRUE)   AS parties_gagnees, "
			+ "       SUM(p.est_gagnant = FALSE)  AS parties_perdues, "
			+ "       COALESCE(MAX(p.score), 0)   AS meilleur_score, "
			+ "       COALESCE(AVG(p.score), 0)   AS score_moyen " + "FROM Participation p "
			+ "JOIN Utilisateur u ON u.id = p.id_utilisateur " + "GROUP BY u.id " + "ORDER BY parties_gagnees DESC";

	private DAOFactory daoFactory;

	MysqlParticipationDao(DAOFactory daoFactory) {
		this.daoFactory = daoFactory;
	}

	@Override
	public void creer(Participation participation) throws DAOException {
		Connection connexion = null;
		PreparedStatement preparedStatement = null;
		ResultSet valeursAutoGenerees = null;

		logger.debug("Enregistrement d'une participation : idPartie={}, idUtilisateur={}", participation.getIdPartie(),
				participation.getIdUtilisateur());

		try {
			connexion = daoFactory.getConnection();
			preparedStatement = initialisationRequetePreparee(connexion, SQL_INSERT, true, participation.getIdPartie(),
					participation.getIdUtilisateur(), participation.getScore(), participation.isEstGagnant());

			int statut = preparedStatement.executeUpdate();
			if (statut == 0) {
				throw new DAOException("Échec de l'enregistrement de la participation, aucune ligne ajoutée.");
			}

			valeursAutoGenerees = preparedStatement.getGeneratedKeys();
			if (valeursAutoGenerees.next()) {
				participation.setId(valeursAutoGenerees.getLong(1));
				logger.info("Participation enregistrée (id={}, gagnant={}).", participation.getId(),
						participation.isEstGagnant());
			} else {
				throw new DAOException("Échec de l'enregistrement, aucun ID auto-généré retourné.");
			}
		} catch (SQLException e) {
			logger.error("Erreur SQL lors de l'enregistrement de la participation : {}", e.getMessage());
			throw new DAOException(e);
		} finally {
			fermeturesSilencieuses(valeursAutoGenerees, preparedStatement, connexion);
		}
	}

	@Override
	public StatistiquesJoueur trouverStatistiques(Long idUtilisateur) throws DAOException {
		Connection connexion = null;
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;
		StatistiquesJoueur stats = null;

		logger.debug("Récupération des statistiques pour idUtilisateur={}.", idUtilisateur);

		try {
			connexion = daoFactory.getConnection();
			preparedStatement = initialisationRequetePreparee(connexion, SQL_STATISTIQUES, false, idUtilisateur);
			resultSet = preparedStatement.executeQuery();

			if (resultSet.next()) {
				stats = mapStatistiques(resultSet);
				stats.setIdUtilisateur(idUtilisateur);
				logger.info("Statistiques récupérées pour idUtilisateur={} : {} parties jouées.", idUtilisateur,
						stats.getPartiesJouees());
			}
		} catch (SQLException e) {
			logger.error("Erreur SQL lors de la récupération des statistiques : {}", e.getMessage());
			throw new DAOException(e);
		} finally {
			fermeturesSilencieuses(resultSet, preparedStatement, connexion);
		}

		return stats;
	}

	@Override
	public List<Participation> trouverHistorique(Long idUtilisateur) throws DAOException {
		Connection connexion = null;
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;
		List<Participation> historique = new ArrayList<>();

		logger.debug("Récupération de l'historique pour idUtilisateur={}.", idUtilisateur);

		try {
			connexion = daoFactory.getConnection();
			preparedStatement = initialisationRequetePreparee(connexion, SQL_HISTORIQUE, false, idUtilisateur);
			resultSet = preparedStatement.executeQuery();

			while (resultSet.next()) {
				historique.add(mapParticipation(resultSet));
			}
			logger.info("Historique récupéré pour idUtilisateur={} : {} parties.", idUtilisateur, historique.size());
		} catch (SQLException e) {
			logger.error("Erreur SQL lors de la récupération de l'historique : {}", e.getMessage());
			throw new DAOException(e);
		} finally {
			fermeturesSilencieuses(resultSet, preparedStatement, connexion);
		}

		return historique;
	}

	@Override
	public List<StatistiquesJoueur> trouverClassement() throws DAOException {
		Connection connexion = null;
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;
		List<StatistiquesJoueur> classement = new ArrayList<>();

		logger.debug("Récupération du classement public.");

		try {
			connexion = daoFactory.getConnection();
			preparedStatement = connexion.prepareStatement(SQL_CLASSEMENT);
			resultSet = preparedStatement.executeQuery();

			while (resultSet.next()) {
				StatistiquesJoueur stats = mapStatistiques(resultSet);
				stats.setIdUtilisateur(resultSet.getLong("id_utilisateur"));
				stats.setNomUtilisateur(resultSet.getString("nom_utilisateur"));
				classement.add(stats);
			}
			logger.info("Classement récupéré : {} joueurs.", classement.size());
		} catch (SQLException e) {
			logger.error("Erreur SQL lors de la récupération du classement : {}", e.getMessage());
			throw new DAOException(e);
		} finally {
			fermeturesSilencieuses(resultSet, preparedStatement, connexion);
		}

		return classement;
	}

	private static StatistiquesJoueur mapStatistiques(ResultSet resultSet) throws SQLException {
		StatistiquesJoueur stats = new StatistiquesJoueur();
		stats.setPartiesJouees(resultSet.getInt("parties_jouees"));
		stats.setPartiesGagnees(resultSet.getInt("parties_gagnees"));
		stats.setPartiesPerdues(resultSet.getInt("parties_perdues"));
		stats.setMeilleurScore(resultSet.getInt("meilleur_score"));
		stats.setScoreMoyen(resultSet.getDouble("score_moyen"));
		return stats;
	}

	private static Participation mapParticipation(ResultSet resultSet) throws SQLException {
		Participation participation = new Participation();
		participation.setId(resultSet.getLong("id"));
		participation.setIdPartie(resultSet.getLong("id_partie"));
		participation.setIdUtilisateur(resultSet.getLong("id_utilisateur"));
		participation.setScore(resultSet.getInt("score"));
		participation.setEstGagnant(resultSet.getBoolean("est_gagnant"));
		participation.setDatePartie(resultSet.getTimestamp("date_partie"));
		return participation;
	}
}