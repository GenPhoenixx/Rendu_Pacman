package pacman.model.agent.factory;

import pacman.model.agent.Agent;
import pacman.model.agent.PositionAgent;
import pacman.model.strategy.Strategy;

/**
 * Interface Factory - Pattern Factory Method
 */
public interface Factory {
    
    /**
     * Crée un agent avec une position et une stratégie
     * 
     * @param position Position initiale de l'agent
     * @param strategy Stratégie de comportement de l'agent
     * @return Un nouvel agent (Pacman ou Ghost selon la factory)
     */
    Agent createAgent(PositionAgent position, Strategy strategy);
}
