package pacman.controller;

import message.ActionMsg;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pacman.model.PacmanGame;
import pacman.model.utils.Observateur;


/**
 * Classe abstraite Controller - Contrôleur dans le pattern MVC.
 */
public abstract class Controller implements Observateur {

    private static final Logger logger = LogManager.getLogger(Controller.class);

    protected PacmanGame game;

    /**
     * Constructeur du Controller.
     * 
     * Enregistre le Controller comme observateur du jeu pour recevoir les mises à jour.
     * 
     * @param game
     */
    public Controller(PacmanGame game) {
        this.game = game;
        game.enregistrerObservateur(this);
    }
    
    /**
     * Lance ou reprend le jeu.
     */
    public void play(){
        //
        game.launch();
        logger.info("Jeu lancé");
    }
    
    /**
     * Met le jeu en pause.
     */
    public  void pause(){
        game.pause();
        logger.info("Jeu en pause");
    }

    /**
     * Force la fin du jeu.
     */
    public void forceEnd() {
        if (!game.isGameOver()) {
            this.game.stop();
        }
    }

    /**
     * Retourne vrai si le jeu est déjà terminé.
     */
    public boolean isGameOver() {
        return game.isGameOver();
    }

    /**
     * Action utilisateur deleguee a l'etat courant.
     *
     * @param action L'action brute
     * @return Le resultat de l'action pour l'appelant
     */
    public boolean handleAction(ActionMsg.Action action){
        return game.isGameOver();
    }
}