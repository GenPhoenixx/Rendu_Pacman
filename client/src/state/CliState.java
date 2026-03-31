package state;

import message.Message;
import net.Receiver;

/**
 * Interface représentant les différents états possibles du client.
 * Chaque état peut gérer les messages reçus et les entrées utilisateur de manière différente.
 */
public interface CliState {

	/**
	 * Enumération des boutons d'entrée utilisateur possibles.
	 */
	public enum Button {
        UP, DOWN, LEFT, RIGHT, A, B, START, SELECT
    }
	
	/**
	 * Méthode pour gérer les messages reçus du serveur.
	 * Chaque état implémente cette méthode pour traiter les messages pertinents à son contexte.
	 * 
	 * @param receiver
	 * @param message
	 */
	void handle(Receiver receiver, Message message);

	/**
	 * Méthode pour gérer les entrées utilisateur.
	 * 
	 * @param receiver
	 * @param button
	 */
	default void handleInput(Receiver receiver, CliState.Button button) {
		// Par défaut, les entrées utilisateur sont ignorées ; les états peuvent choisir de les gérer.
		return;
	}
}
