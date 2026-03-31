package com.dao;

import java.util.List;

import com.beans.Participation;
import com.beans.StatistiquesJoueur;

public interface ParticipationDao {

	/**
	 * Enregistre la participation d'un joueur à une partie.
	 */
	void creer(Participation participation) throws DAOException;

	/**
	 * Retourne les statistiques globales d'un joueur (page privée).
	 */
	StatistiquesJoueur trouverStatistiques(Long idUtilisateur) throws DAOException;

	/**
	 * Retourne l'historique des parties d'un joueur, triées par date décroissante
	 * (page privée).
	 */
	List<Participation> trouverHistorique(Long idUtilisateur) throws DAOException;

	/**
	 * Retourne le classement public des joueurs triés par nombre de victoires
	 * décroissant.
	 */
	List<StatistiquesJoueur> trouverClassement() throws DAOException;

}