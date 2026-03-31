package message;

/**
 * Message envoyé par le serveur pour indiquer que le client doit s'arrêter et se déconnecter,
 * Ou par le client pour indiquer qu'il souhaite se déconnecter du serveur.
 */
public class StopMsg extends Message {

    /**
     * Constructeur par défaut.
     */
    public StopMsg() { this.type = Type.STOP; }
}
