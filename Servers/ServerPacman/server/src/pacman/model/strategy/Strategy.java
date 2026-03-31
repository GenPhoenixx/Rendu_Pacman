package pacman.model.strategy;

import pacman.model.agent.Agent;
import pacman.model.agent.AgentAction;
import pacman.model.Maze;

/**
 * Interface Strategy - Pattern Strategy
 */
public interface Strategy {

    /**
     * Détermine l'action à effectuer pour un agent
     * 
     * @param agent
     * @param maze
     * @return
     */
    AgentAction getAction(Agent agent, Maze maze);
}
