package pacman.model.strategy;

import pacman.model.agent.AgentAction;
import pacman.model.agent.AgentPacman;
import pacman.model.agent.AgentGhost;
import pacman.model.agent.PositionAgent;
import pacman.model.Maze;
import pacman.model.PacmanGame;
import pacman.model.utils.Observable;
import pacman.model.utils.Observateur;
import pacman.model.agent.Agent;

import java.util.*;

/**
 * Classe StrategySmart - Stratégie intelligente pour les agents (Pac-Man et fantômes)
 */
public class StrategySmart implements Strategy, Observateur {
    
    protected List<Agent> allAgents;
    protected boolean isScared;
    
    // Indique si cette stratégie est utilisée par un fantôme (true) ou un Pac-Man (false)
    private boolean isGhost;
    
    // Pool d'objets pour optimisation mémoire
    private static final List<Maze.Direction> cachedValidDirections = new ArrayList<>(5);
    private static final List<Maze.Direction> cachedValidMoves = new ArrayList<>(5);
    private static final Maze.Direction[] DIRECTIONS = Maze.Direction.values();
    
    /**
     * Constructeur de la stratégie intelligente
     * 
     * @param game Référence au jeu pour l'observation
     * @param isGhost true si utilisé par un fantôme, false si utilisé par un Pac-Man
     */
    public StrategySmart(PacmanGame game, boolean isGhost) {
        game.enregistrerObservateur(this);
        this.allAgents = new ArrayList<>();
        this.isScared = false;
        this.isGhost = isGhost;
    }
    
    @Override
    public void actualiser(Observable obj) {
        if (obj instanceof PacmanGame) {
            PacmanGame game = (PacmanGame) obj;
            this.allAgents = game.getAgents();
            this.isScared = game.isSuperPacGomme();
        }
    }
    
    private static class Node implements Comparable<Node> {
        int x, y;
        int g; // coût depuis le départ
        int f; // f = g + h
        Node parent;
        
        Node(int x, int y, int g, int h, Node parent) {
            this.x = x;
            this.y = y;
            this.g = g;
            this.f = g + h;
            this.parent = parent;
        }
        
        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.f, other.f);
        }
        
        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof Node)) return false;
            Node other = (Node) obj;
            return this.x == other.x && this.y == other.y;
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }
    
    @Override
    public AgentAction getAction(Agent agent, Maze maze) {
        PositionAgent currentPos = agent.getPos();
        
        // Trouver la cible (Pac-Man si fantôme, fantôme si Pac-Man)
        PositionAgent targetPos = findNearestTarget(currentPos);
        
        // Cas spécial pour les Pac-Man : chercher la nourriture
        if (!isGhost) {
            // Calculer la distance au fantôme le plus proche
            int distanceToThreat = (targetPos != null) ? 
                Math.abs(currentPos.getX() - targetPos.getX()) + 
                Math.abs(currentPos.getY() - targetPos.getY()) : Integer.MAX_VALUE;
            
            // Si super pac-gomme active, poursuivre les fantômes
            if (isScared && targetPos != null) {
                List<Node> path = aStar(currentPos.getX(), currentPos.getY(), 
                                       targetPos.getX(), targetPos.getY(), maze);
                
                if (path != null && path.size() >= 2) {
                    Node nextNode = path.get(1);
                    Maze.Direction direction = getDirection(currentPos.getX(), currentPos.getY(), 
                                                            nextNode.x, nextNode.y);
                    return new AgentAction(currentPos, direction);
                }
            }
            
            // Si fantôme dangereux proche (distance < 5), fuir
            if (!isScared && targetPos != null && distanceToThreat < 5) {
                return fleeFromTarget(agent, currentPos, targetPos, maze);
            }
            
            // Sinon, chercher la nourriture la plus proche
            PositionAgent foodPos = findNearestFood(currentPos, maze);
            if (foodPos != null) {
                List<Node> path = aStar(currentPos.getX(), currentPos.getY(), 
                                       foodPos.getX(), foodPos.getY(), maze);
                
                if (path != null && path.size() >= 2) {
                    Node nextNode = path.get(1);
                    Maze.Direction direction = getDirection(currentPos.getX(), currentPos.getY(), 
                                                            nextNode.x, nextNode.y);
                    return new AgentAction(currentPos, direction);
                }
            }
            
            // Pas de nourriture trouvée, mouvement aléatoire
            return getRandomMove(agent, maze);
        }
        
        // Logique pour les fantômes
        if (targetPos == null) {
            // Pas de cible trouvée, mouvement aléatoire
            return getRandomMove(agent, maze);
        }
        
        // Fantôme : fuir si effrayé (super pac-gomme active)
        if (isScared) {
            return fleeFromTarget(agent, currentPos, targetPos, maze);
        }
        
        // Sinon, poursuivre la cible avec A*
        List<Node> path = aStar(currentPos.getX(), currentPos.getY(), 
                               targetPos.getX(), targetPos.getY(), maze);
        
        if (path == null || path.size() < 2) {
            // Pas de chemin trouvé, mouvement aléatoire
            return getRandomMove(agent, maze);
        }
        
        // Déterminer la direction à prendre
        Node nextNode = path.get(1); // Le premier nœud est la position actuelle
        Maze.Direction direction = getDirection(currentPos.getX(), currentPos.getY(), 
                                                nextNode.x, nextNode.y);
        
        return new AgentAction(currentPos, direction);
    }
    
    /**
     * Trouve la nourriture (food ou capsule) la plus proche
     * 
     * @param currentPos Position actuelle du Pac-Man
     * @param maze Le labyrinthe
     * @return La position de la nourriture la plus proche, ou null si aucune n'est trouvée
     */
    private PositionAgent findNearestFood(PositionAgent currentPos, Maze maze) {
        PositionAgent nearest = null;
        int minDistance = Integer.MAX_VALUE;
        
        // Chercher dans un rayon limité pour optimiser les performances
        int searchRadius = 15;
        int startX = Math.max(0, currentPos.getX() - searchRadius);
        int endX = Math.min(maze.getSizeX() - 1, currentPos.getX() + searchRadius);
        int startY = Math.max(0, currentPos.getY() - searchRadius);
        int endY = Math.min(maze.getSizeY() - 1, currentPos.getY() + searchRadius);
        
        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                if (maze.isFood(x, y) || maze.isCapsule(x, y)) {
                    int distance = Math.abs(currentPos.getX() - x) + Math.abs(currentPos.getY() - y);
                    if (distance < minDistance) {
                        minDistance = distance;
                        nearest = new PositionAgent(x, y, Maze.Direction.STOP);
                    }
                }
            }
        }
        
        return nearest;
    }
    
    /**
     * Trouve la cible la plus proche
     * - Si fantôme : cherche le Pac-Man le plus proche
     * - Si Pac-Man : cherche le fantôme le plus proche
     */
    private PositionAgent findNearestTarget(PositionAgent currentPos) {
        PositionAgent nearest = null;
        int minDistance = Integer.MAX_VALUE;
        
        for (Agent agent : allAgents) {
            boolean isTargetType = isGhost ? (agent instanceof AgentPacman) : (agent instanceof AgentGhost);
            
            if (isTargetType) {
                PositionAgent targetPos = agent.getPos();
                // Vérifier que l'agent est vivant (pas en position négative)
                if (targetPos.getX() >= 0 && targetPos.getY() >= 0) {
                    int distance = Math.abs(currentPos.getX() - targetPos.getX()) + 
                                  Math.abs(currentPos.getY() - targetPos.getY());
                    if (distance < minDistance) {
                        minDistance = distance;
                        nearest = targetPos;
                    }
                }
            }
        }
        
        return nearest;
    }
    
    /**
     * Fuit intelligemment de la cible (Pac-Man ou fantôme)
     */
    private AgentAction fleeFromTarget(Agent agent, PositionAgent currentPos, 
                                       PositionAgent targetPos, Maze maze) {
        // Utiliser A* pour fuir intelligemment vers un point éloigné
        // Trouver le point le plus éloigné accessible dans un certain rayon
        PositionAgent fleeTarget = findFarthestPoint(currentPos, targetPos, maze);
        
        if (fleeTarget == null) {
            // Si aucun point éloigné n'est trouvé, utiliser la méthode simple
            return fleeSimple(agent, currentPos, targetPos, maze);
        }
        
        // Utiliser A* pour aller vers le point éloigné
        List<Node> path = aStar(currentPos.getX(), currentPos.getY(), 
                               fleeTarget.getX(), fleeTarget.getY(), maze);
        
        if (path == null || path.size() < 2) {
            // Pas de chemin trouvé, utiliser la fuite simple
            return fleeSimple(agent, currentPos, targetPos, maze);
        }
        
        // Déterminer la direction à prendre
        Node nextNode = path.get(1);
        Maze.Direction direction = getDirection(currentPos.getX(), currentPos.getY(), 
                                                nextNode.x, nextNode.y);
        
        return new AgentAction(currentPos, direction);
    }
    
    private PositionAgent findFarthestPoint(PositionAgent currentPos, PositionAgent threatPos, Maze maze) {
        int maxDistance = -1;
        PositionAgent farthest = null;
        int searchRadius = 10; // Chercher dans un rayon de 10 cases
        
        int startX = Math.max(0, currentPos.getX() - searchRadius);
        int endX = Math.min(maze.getSizeX() - 1, currentPos.getX() + searchRadius);
        int startY = Math.max(0, currentPos.getY() - searchRadius);
        int endY = Math.min(maze.getSizeY() - 1, currentPos.getY() + searchRadius);
        
        for (int x = startX; x <= endX; x++) {
            for (int y = startY; y <= endY; y++) {
                if (!maze.isWall(x, y)) {
                    int distFromThreat = Math.abs(x - threatPos.getX()) + Math.abs(y - threatPos.getY());
                    int distFromCurrent = Math.abs(x - currentPos.getX()) + Math.abs(y - currentPos.getY());
                    
                    // Favoriser les points éloignés de la menace mais accessibles
                    if (distFromThreat > maxDistance && distFromCurrent <= searchRadius) {
                        maxDistance = distFromThreat;
                        farthest = new PositionAgent(x, y, Maze.Direction.STOP);
                    }
                }
            }
        }
        
        return farthest;
    }
    
    private AgentAction fleeSimple(Agent agent, PositionAgent currentPos, 
                                    PositionAgent threatPos, Maze maze) {
        // Méthode de fuite simple
        Maze.Direction bestDirection = Maze.Direction.STOP;
        int maxDistance = -1;
        
        // Réutiliser le cache
        cachedValidDirections.clear();
        List<Maze.Direction> validDirections = cachedValidDirections;
        
        for (Maze.Direction dir : DIRECTIONS) {
            if (dir == Maze.Direction.STOP) continue;
            
            if (maze.isLegalMove(agent, dir)) {
                int newX = currentPos.getX();
                int newY = currentPos.getY();
                
                switch(dir) {
                    case NORTH: newY--; break;
                    case SOUTH: newY++; break;
                    case EAST: newX++; break;
                    case WEST: newX--; break;
                    default: break;
                }
                
                int distance = Math.abs(newX - threatPos.getX()) + 
                              Math.abs(newY - threatPos.getY());
                
                validDirections.add(dir);
                
                if (distance > maxDistance) {
                    maxDistance = distance;
                    bestDirection = dir;
                }
            }
        }
        
        // Si aucune direction n'est meilleure, choisir aléatoirement parmi les valides
        if (bestDirection == Maze.Direction.STOP && !validDirections.isEmpty()) {
            Random rand = new Random();
            bestDirection = validDirections.get(rand.nextInt(validDirections.size()));
        }
        
        if (bestDirection == Maze.Direction.STOP) {
            return getRandomMove(agent, maze);
        }
        
        return new AgentAction(currentPos, bestDirection);
    }
    
    private List<Node> aStar(int startX, int startY, int goalX, int goalY, Maze maze) {
        PriorityQueue<Node> openSet = new PriorityQueue<>();
        Set<Node> closedSet = new HashSet<>();
        
        Node startNode = new Node(startX, startY, 0, heuristic(startX, startY, goalX, goalY), null);
        openSet.add(startNode);
        
        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            
            // Si on a atteint la cible
            if (current.x == goalX && current.y == goalY) {
                return reconstructPath(current);
            }
            
            closedSet.add(current);
            
            // Explorer les voisins
            for (Maze.Direction dir : Maze.Direction.values()) {
                if (dir == Maze.Direction.STOP) continue;
                
                int newX = current.x;
                int newY = current.y;
                
                switch(dir) {
                    case NORTH: newY--; break;
                    case SOUTH: newY++; break;
                    case EAST: newX++; break;
                    case WEST: newX--; break;
                    default: break;
                }
                
                // Vérifier si le mouvement est légal
                if (!isValidPosition(newX, newY, maze)) {
                    continue;
                }
                
                Node neighbor = new Node(newX, newY, current.g + 1, 
                                        heuristic(newX, newY, goalX, goalY), current);
                
                if (closedSet.contains(neighbor)) {
                    continue;
                }
                
                // Vérifier si ce voisin est déjà dans openSet avec un meilleur coût
                boolean found = false;
                for (Node node : openSet) {
                    if (node.equals(neighbor) && node.g <= neighbor.g) {
                        found = true;
                        break;
                    }
                }
                
                if (!found) {
                    openSet.add(neighbor);
                }
            }
        }
        
        return null; // Pas de chemin trouvé
    }
    
    private int heuristic(int x1, int y1, int x2, int y2) {
        // Distance de Manhattan
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }
    
    private boolean isValidPosition(int x, int y, Maze maze) {
        if (x < 0 || x >= maze.getSizeX() || y < 0 || y >= maze.getSizeY()) {
            return false;
        }
        return !maze.isWall(x, y);
    }
    
    private List<Node> reconstructPath(Node endNode) {
        List<Node> path = new ArrayList<>();
        Node current = endNode;
        while (current != null) {
            path.add(0, current);
            current = current.parent;
        }
        return path;
    }
    
    private Maze.Direction getDirection(int fromX, int fromY, int toX, int toY) {
        if (toX > fromX) return Maze.Direction.EAST;
        if (toX < fromX) return Maze.Direction.WEST;
        if (toY > fromY) return Maze.Direction.SOUTH;
        if (toY < fromY) return Maze.Direction.NORTH;
        return Maze.Direction.STOP;
    }
    
    private AgentAction getRandomMove(Agent agent, Maze maze) {
        cachedValidMoves.clear();
        List<Maze.Direction> validMoves = cachedValidMoves;
        
        for (Maze.Direction dir : DIRECTIONS) {
            if (maze.isLegalMove(agent, dir)) {
                validMoves.add(dir);
            }
        }
        if (validMoves.isEmpty()) {
            return new AgentAction(agent.getPos(), Maze.Direction.STOP);
        }
        Random rand = new Random();
        return new AgentAction(agent.getPos(), validMoves.get(rand.nextInt(validMoves.size())));
    }
}
