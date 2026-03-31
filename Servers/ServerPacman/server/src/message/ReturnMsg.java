package message;

/**
 * Message envoyé par le serveur pour indiquer le résultat d'une requête du client.
 */
public class ReturnMsg extends Message {

    /**
    * Codes possibles pour les différentes réponses que le serveur peut envoyer au client en réponse à une requête.
    */
    public enum Code {
        NAME_OK, NAME_INVALID,
        ROOM_OK, ROOM_INVALID,
        ERROR
    }
    
    public Code code;
    public String text;

    /**
     * Constructeur par défaut.
     */
    public ReturnMsg() { this.type = Type.RETURN; }

    /**
     * Constructeur avec code et texte spécifiés.
     * 
     * @param code
     * @param text
     */
    public ReturnMsg(Code code, String text) {
        this.type = Type.RETURN;
        this.code = code;
        this.text = text;
    }
}
