package com.dao;

import com.beans.Partie;

public interface PartieDao {

	/**
	 * Crée une nouvelle partie en base et initialise son id auto-généré.
	 */
	void creer(Partie partie) throws DAOException;

}