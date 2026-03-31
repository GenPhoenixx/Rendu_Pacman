package pacman.model.agent.factory;

import pacman.model.agent.Agent;
import pacman.model.agent.AgentGhost;
import pacman.model.agent.PositionAgent;
import pacman.model.strategy.Strategy;

/**
 * Classe FactoryGhost - Factory pour créer des Fantômes
 */
public class FactoryGhost implements Factory {
    
    /**
     * Crée un nouvel AgentGhost
     * 
     * @param position Position initiale du fantôme
     * @param strategy Stratégie de comportement (StrategySimple, StrategySmartGhost, etc.)
     * @return Un nouvel AgentGhost
     */
    @Override
    public Agent createAgent(PositionAgent position, Strategy strategy) {
        return new AgentGhost(position, strategy);
    }
}
