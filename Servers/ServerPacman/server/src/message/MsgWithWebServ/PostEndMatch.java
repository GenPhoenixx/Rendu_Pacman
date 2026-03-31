package message.MsgWithWebServ;

import java.util.ArrayList;
import java.util.List;

public class PostEndMatch {

    class Joueur{
        String pseudo;
        int score;
        boolean isWinner;
        public Joueur(String pseudo, int score, boolean isWinner) {
            this.pseudo = pseudo;
            this.score = score;
            this.isWinner = isWinner;
        }
    }

    private List<Joueur> scores; // Liste des joueurs avec leur score et s'ils ont gagné ou perdu

    public PostEndMatch(List<Joueur> scores) {
        this.scores = scores;
    }

    public PostEndMatch() {
        this.scores = new ArrayList<Joueur>();
    }

    public void addJoueur(String pseudo, int score, boolean isWinner) {
        this.scores.add(new Joueur(pseudo, score, isWinner));
    }

    public List<Joueur> getScores() {
        return scores;
    }
}