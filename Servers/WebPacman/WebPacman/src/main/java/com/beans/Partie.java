package com.beans;

import java.sql.Timestamp;

public class Partie {

	private Long id;
	private Timestamp datePartie;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Timestamp getDatePartie() {
		return datePartie;
	}

	public void setDatePartie(Timestamp datePartie) {
		this.datePartie = datePartie;
	}
}