package pacman.model.agent.factory;

import pacman.model.agent.Agent;
import pacman.model.agent.AgentPacman;
import pacman.model.agent.PositionAgent;
import pacman.model.strategy.Strategy;

/**
 * Classe FactoryPacman - Factory pour créer des Pacmans
 */
public class FactoryPacman implements Factory {
    
    /**
     * Crée un nouvel AgentPacman
     * 
     * @param position Position initiale du Pacman
     * @param strategy Stratégie de comportement (généralement StrategyControlePacman)
     * @return Un nouvel AgentPacman
     */
    @Override
    public Agent createAgent(PositionAgent position, Strategy strategy) {
        return new AgentPacman(position, strategy);
    }
}
