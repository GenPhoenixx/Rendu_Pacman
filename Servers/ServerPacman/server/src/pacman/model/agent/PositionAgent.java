package pacman.model.agent;

import java.util.Objects;

import pacman.model.Maze;

/**
 * Classe PositionAgent - Représente la position d'un agent
 */
public class PositionAgent {
    protected int x;
    protected int y;
    protected Maze.Direction direction;

    /**
     * Constructeur avec coordonnées seulement
     * Direction par défaut: NORTH
     * 
     * @param x
     * @param y
     */
    public PositionAgent(int x, int y) {
        this.x = x;
        this.y = y;
        this.direction = Maze.Direction.NORTH;
    }

    /**
     * Constructeur complet avec direction
     * 
     * @param x
     * @param y
     * @param direction
     */
    public PositionAgent(int x, int y, Maze.Direction direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
    }

    /**
     * Geter pour la coordonnée X
     * 
     * @return
     */
    public int getX() {
        return x;
    }

    /**
     * Geter pour la coordonnée Y
     * 
     * @return
     */
    public int getY() {
        return y;
    }

    /**
     * Setter pour la coordonnée X
     *
     * @param x
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * Setter pour la coordonnée Y
     * 
     * @param y
     */
    public void setY(int y) {
        this.y = y;
    }

    /**
     * Geter pour la direction actuelle
     * 
     * @return
     */
    public Maze.Direction getDir() {
        return direction;
    }

    /**
     * Setter pour la direction
     * 
     * @param direction
     */
    public void setDir(Maze.Direction direction) {
        this.direction = direction;
    }

    /**
     * Vérifie l'égalité entre deux positions d'agents
     * 
     * @param objet à comparer
     * @return true si les positions sont égales (même x et y), false sinon
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof PositionAgent)) {
            return false;
        }
        PositionAgent other = (PositionAgent) obj;
        return x == other.x && y == other.y;
    }

    /**
     * Génère un code de hachage pour cette position d'agent
     * 
     * @return un entier représentant le code de hachage
     */
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
