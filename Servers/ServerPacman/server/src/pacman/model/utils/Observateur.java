package pacman.model.utils;

/**
 * Interface Observateur - Partie du pattern Observer
 */
public interface Observateur {
    
    /**
     * Méthode appelée lorsque l'Observable change
     * 
     * @param obj
     */
    public void actualiser(Observable obj);
    
    /**
     * Méthode par défaut pour actualiser avec un message spécifique
     * 
     * @param obj
     * @param message
     */
    default void actualiser(Observable obj, Object message) {
        actualiser(obj); // Comportement par défaut
    }
}
