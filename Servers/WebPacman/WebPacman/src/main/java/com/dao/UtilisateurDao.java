package com.dao;

import com.beans.Utilisateur;

public interface UtilisateurDao {

	void creer(Utilisateur utilisateur) throws DAOException;

	Utilisateur trouver(String email) throws DAOException;

	Utilisateur trouverNom(String nom) throws DAOException;

}
