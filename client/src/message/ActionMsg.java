package message;

/**
 * Message envoyé par le client pour indiquer une action à effectuer dans le jeu.
 */
public class ActionMsg extends Message {

    /**
     * Actions possibles que le client peut envoyer au serveur pour contrôler son agent dans le jeu.
     */
    public enum Action {
        HAUT, BAS, GAUCHE, DROITE, ACTION
    }
    
    public Action action;

    /**
     * Constructeur par défaut.
     */
    public ActionMsg() { this.type = Type.ACTION; }

    /**
     * Constructeur avec action spécifiée.
     * 
     * @param action
     */
    public ActionMsg(Action action) {
        this.type = Type.ACTION;
        this.action = action;
    }
}
