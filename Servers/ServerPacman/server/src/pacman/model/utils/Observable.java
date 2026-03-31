package pacman.model.utils;

import java.util.ArrayList;

/**
 * Classe abstraite Observable - Implémentation du pattern Observer
 */
public abstract class Observable {

    protected ArrayList<Observateur> observateurs = new ArrayList<>();
    
    /**
     * Enregistre un nouvel observateur
     * 
     * @param observateur
     */
    public void enregistrerObservateur(Observateur observateur) {
        observateurs.add(observateur);
    }

    /**
     * Supprime un observateur de la liste
     * 
     * @param observateur
     */
    public void supprimerObservateur(Observateur observateur) {
        observateurs.remove(observateur);
    }

    /**
     * Notifie tous les observateurs d'un changement
     */
    public void notifierObservateurs() {
        for (int i = 0; i < observateurs.size(); i++) {
            observateurs.get(i).actualiser(this);
        }
    }
    
    /**
     * Notifie tous les observateurs avec un message spécifique
     * 
     * @param message
     */
    public void notifierObservateurs(Object message) {
        for (int i = 0; i < observateurs.size(); i++) {
            observateurs.get(i).actualiser(this, message);
        }
    }
}
