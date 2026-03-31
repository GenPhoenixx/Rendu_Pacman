package pacman.model.agent;

import pacman.model.Maze;

/**
 * Classe AgentAction - Représente une action d'un agent
 */
public class AgentAction {
    protected PositionAgent position;
    protected Maze.Direction direction;

    /**
     * Constructeur d'une action d'agent
     * 
     * @param position
     * @param direction
     */
    public AgentAction(PositionAgent position, Maze.Direction direction) {
        this.position = position;
        this.direction = direction;
    }

    /**
     * Geter pour la position de départ de l'agent
     * 
     * @return
     */
    public PositionAgent getPosition() {
        return position;
    }

    /**
     * Geter pour la direction de déplacement de l'agent
     * 
     * @return
     */
    public Maze.Direction getDirection() {
        return direction;
    }

    /**
     * Setter pour la position de départ de l'agent
     * 
     * @param position
     */
    public void setPosition(PositionAgent position) {
        this.position = position;
    }

    /**
     * Setter pour la direction de déplacement de l'agent
     * 
     * @param direction
     */
    public void setDirection(Maze.Direction direction) {
        this.direction = direction;
    }
}
