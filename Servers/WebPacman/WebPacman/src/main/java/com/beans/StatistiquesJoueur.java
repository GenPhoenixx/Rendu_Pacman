package com.beans;

public class StatistiquesJoueur {

	private Long idUtilisateur;
	private String nomUtilisateur;
	private int partiesJouees;
	private int partiesGagnees;
	private int partiesPerdues;
	private int meilleurScore;
	private double scoreMoyen;

	public Long getIdUtilisateur() {
		return idUtilisateur;
	}

	public void setIdUtilisateur(Long idUtilisateur) {
		this.idUtilisateur = idUtilisateur;
	}

	public String getNomUtilisateur() {
		return nomUtilisateur;
	}

	public void setNomUtilisateur(String nomUtilisateur) {
		this.nomUtilisateur = nomUtilisateur;
	}

	public int getPartiesJouees() {
		return partiesJouees;
	}

	public void setPartiesJouees(int partiesJouees) {
		this.partiesJouees = partiesJouees;
	}

	public int getPartiesGagnees() {
		return partiesGagnees;
	}

	public void setPartiesGagnees(int partiesGagnees) {
		this.partiesGagnees = partiesGagnees;
	}

	public int getPartiesPerdues() {
		return partiesPerdues;
	}

	public void setPartiesPerdues(int partiesPerdues) {
		this.partiesPerdues = partiesPerdues;
	}

	public int getMeilleurScore() {
		return meilleurScore;
	}

	public void setMeilleurScore(int meilleurScore) {
		this.meilleurScore = meilleurScore;
	}

	public double getScoreMoyen() {
		return scoreMoyen;
	}

	public void setScoreMoyen(double scoreMoyen) {
		this.scoreMoyen = scoreMoyen;
	}
}