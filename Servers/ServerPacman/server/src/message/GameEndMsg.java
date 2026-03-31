package message;

/**
 * Message envoyé par le serveur pour indiquer que le jeu est terminé et donner le résultat.
 */
public class GameEndMsg extends Message {

    public String result;
    public int score;

    /**
     * Constructeur par défaut.
     */
    public GameEndMsg() { this.type = Type.GAME_END; }

    /**
     * Constructeur avec résultat et score.
     *
     * @param result
     * @param score
     */
    public GameEndMsg(String result, int score) {
        this.type = Type.GAME_END;
        this.result = result;
        this.score = score;
    }

    /**
     * Constructeur avec résultat spécifié.
     *
     * @param result
     */
    public GameEndMsg(String result) {
        this(result, 0);
    }
    
}
