package pacman.model.strategy;

import pacman.model.agent.AgentAction;
import pacman.model.Maze;
import pacman.model.agent.Agent;

/**
 * Classe StrategyControlePacman - Contrôle par le joueur
 */
public class StrategyControlePacman implements Strategy {
    
    private Maze.Direction desiredDirection = Maze.Direction.STOP; // Direction que le joueur souhaite prendre
    
    /**
     * Détermine l'action selon la direction souhaitée par le joueur
     * 
     * @param agent
     * @param maze
     * @return
     */
    @Override
    public AgentAction getAction(Agent agent, Maze maze) {
        // Essayer d'abord la direction désirée si elle est définie
        if (desiredDirection != Maze.Direction.STOP && maze.isLegalMove(agent, desiredDirection)) {
            // La direction désirée est possible, on l'applique
            return new AgentAction(agent.getPos(), desiredDirection);
        }
        
        // Si la direction désirée n'est pas possible, continuer dans la direction actuelle
        Maze.Direction currentDirection = agent.getPos().getDir();
        if (currentDirection != Maze.Direction.STOP && maze.isLegalMove(agent, currentDirection)) {
            // Continuer dans la direction actuelle
            return new AgentAction(agent.getPos(), currentDirection);
        }
        
        // Si aucune direction n'est possible, s'arrêter
        return new AgentAction(agent.getPos(), Maze.Direction.STOP);
    }
    
    /**
     * Setter pour la direction.
     * 
     * @param direction
     */
    public void setDirection(Maze.Direction direction) {
        this.desiredDirection = direction;
    }
}