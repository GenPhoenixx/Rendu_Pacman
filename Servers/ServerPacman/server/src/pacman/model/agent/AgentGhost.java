package pacman.model.agent;

import pacman.model.strategy.Strategy;

/**
 * Classe AgentGhost - Représente un Fantôme
 */
public class AgentGhost extends Agent {

    /**
     * Constructeur d'un Fantôme
     * 
     * @param position
     * @param strategy
     */
    public AgentGhost(PositionAgent position, Strategy strategy) {
        super(position, strategy);
    }
}
