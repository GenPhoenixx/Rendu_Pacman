package message;

/**
 * Message envoyé par le client pour soumettre une information au serveur, comme un nom de joueur ou une salle de jeu.
 */
public class SubmitMsg extends Message {

    /**
     * Codes possibles pour les différentes informations que le client peut soumettre au serveur.
     */
    public enum Code {
        NAME, ROOM
    }
    
    public Code code;
    public String data;

    /**
     * Constructeur par défaut.
     */
    public SubmitMsg() { this.type = Type.SUBMIT; }

    /**
     * Constructeur avec code et données spécifiés.
     * 
     * @param code
     * @param data
     */
    public SubmitMsg(Code code, String data) {
        this.type = Type.SUBMIT;
        this.code = code;
        this.data = data;
    }
}