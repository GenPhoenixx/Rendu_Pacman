package utils;

/**
 * Classe PositionAgent - Représente la position d'un agent
 */
public class PositionAgent {
    protected int x;
    protected int y;
    protected Maze.Direction direction;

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
     * Geter pour la direction actuelle
     * 
     * @return
     */
    public Maze.Direction getDir() {
        return direction;
    }
}
