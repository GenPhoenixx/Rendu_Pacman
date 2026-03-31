package message;
import pacman.model.Maze;

/**
 * Message envoyé par le serveur pour indiquer qu'un nouveau jeu a commencé.
 */
public class GameNewMsg extends Message{

    public Maze maze;

    /**
     * Constructeur par défaut.
     */
    public GameNewMsg() { this.type = Type.GAME_NEW; }

    /**
     * Constructeur avec labyrinthe spécifié.
     * 
     * @param maze
     */
    public GameNewMsg(Maze maze) {
        this.type = Type.GAME_NEW;
        this.maze = maze;
    }
    
}
