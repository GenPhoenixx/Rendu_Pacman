package message;

/**
 * Message envoyé par le serveur pour indiquer que le jeu va commencer dans un certain nombre de secondes
 */
public class GameCountdownMsg extends Message {

    public String text;

    /**
     * Constructeur par défaut.
     */
    public GameCountdownMsg() { this.type = Type.GAME_COUNTDOWN; }

    /**
     * Constructeur avec texte spécifié.
     * 
     * @param text
     */
    public GameCountdownMsg(String text) {
        this.type = Type.GAME_COUNTDOWN;
        this.text = text;
    }
}
