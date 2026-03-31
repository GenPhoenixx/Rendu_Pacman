package com.beans;

import java.sql.Timestamp;

public class Participation {

	private Long id;
	private Long idPartie;
	private Long idUtilisateur;
	private int score;
	private boolean estGagnant;

	/* Champs supplémentaires pour les jointures (affichage) */
	private String nomUtilisateur;
	private Timestamp datePartie;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getIdPartie() {
		return idPartie;
	}

	public void setIdPartie(Long idPartie) {
		this.idPartie = idPartie;
	}

	public Long getIdUtilisateur() {
		return idUtilisateur;
	}

	public void setIdUtilisateur(Long idUtilisateur) {
		this.idUtilisateur = idUtilisateur;
	}

	public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}

	public boolean isEstGagnant() {
		return estGagnant;
	}

	public void setEstGagnant(boolean estGagnant) {
		this.estGagnant = estGagnant;
	}

	public String getNomUtilisateur() {
		return nomUtilisateur;
	}

	public void setNomUtilisateur(String nomUtilisateur) {
		this.nomUtilisateur = nomUtilisateur;
	}

	public Timestamp getDatePartie() {
		return datePartie;
	}

	public void setDatePartie(Timestamp datePartie) {
		this.datePartie = datePartie;
	}
}