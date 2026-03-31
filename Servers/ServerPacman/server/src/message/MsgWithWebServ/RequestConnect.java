package message.MsgWithWebServ;

public class RequestConnect {
    
    private String pseudo;
    private String mdp;

    public RequestConnect(String pseudo, String mdp) {
        this.pseudo = pseudo;
        this.mdp = mdp;
    }

    public String getPseudo() {
        return pseudo;
    }

    public String getMdp() {
        return mdp;
    }
}