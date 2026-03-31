package pacman.model.agent;

import pacman.model.strategy.Strategy;

/**
 * Classe AgentPacman - Représente un Pacman.
 */
public class AgentPacman extends Agent {

    private int score = 0; // Score du Pacman

    /**
     * Constructeur d'un Pacman
     * 
     * @param position
     * @param strategy
     */
    public AgentPacman(PositionAgent position, Strategy strategy) {
        super(position, strategy);
    }

    /**
     * Geter pour le score actuel du Pacman
     * 
     * @return
     */
    public int getScore() {
        return score;
    }

    /**
     * Réinitialise le score du Pacman
     */
    public void resetScore() {
        score = 0;
    }

    /**
     * Incrémente le score du Pacman lorsqu'il mange une pac-gomme
     */
    public void eatPacGomme() {
        score++;
    }

    /**
     * Incrémente le score du Pacman lorsqu'il mange une super pac-gomme
     */
    public void eatSuperPacGomme() {
        score += 5; // Les super pac-gommes valent plus de points
    }

    /**
     * Incrémente le score du Pacman lorsqu'il mange un fantôme
     */
    public void eatGhost() {
        score += 10; // Manger un fantôme rapporte des points
    }
}
