package message;

import java.util.ArrayList;
import pacman.model.agent.PositionAgent;

/**
 * Message envoyé par le serveur pour donner une mise à jour de l'état du jeu (positions des agents, nourriture mangée, etc).
 */
public class GameUpdateMsg extends Message {

    public ArrayList<PositionAgent> pacmans;
    public ArrayList<PositionAgent> ghosts;
    public ArrayList<PositionAgent> eatenFood;
    public ArrayList<PositionAgent> eatenCapsules;
    public boolean ghostsScared;

    /**
     * Constructeur par défaut.
     */
    public GameUpdateMsg() { this.type = Type.GAME_UPDATE; }

    /**
     * Constructeur avec tous les paramètres spécifiés.
     * 
     * @param pacmans
     * @param ghosts
     * @param eatenFood
     * @param eatenCapsules
     * @param ghostsScared
     */
    public GameUpdateMsg(
            ArrayList<PositionAgent> pacmans,
            ArrayList<PositionAgent> ghosts,
            ArrayList<PositionAgent> eatenFood,
            ArrayList<PositionAgent> eatenCapsules,
            boolean ghostsScared) {
        this.type = Type.GAME_UPDATE;
        this.pacmans = pacmans;
        this.ghosts = ghosts;
        this.eatenFood = eatenFood;
        this.eatenCapsules = eatenCapsules;
        this.ghostsScared = ghostsScared;
    }
    
}
