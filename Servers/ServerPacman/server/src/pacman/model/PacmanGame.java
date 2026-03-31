package pacman.model;

import pacman.model.agent.Agent;
import pacman.model.agent.AgentAction;
import pacman.model.agent.AgentGhost;
import pacman.model.agent.AgentPacman;
import pacman.model.agent.PositionAgent;
import pacman.model.agent.factory.FactoryGhost;
import pacman.model.agent.factory.FactoryPacman;
import pacman.model.strategy.*;

import java.util.ArrayList;
import java.util.Vector;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Classe PacmanGame - Modèle du jeu Pacman
 */
public class PacmanGame extends Game {

    private static final Logger logger = LogManager.getLogger(PacmanGame.class);

    protected ArrayList<Agent> agents;  // Tous les agents (Pacmans + Fantômes)
    protected Maze maze;                // Le labyrinthe

    // Gestion du mode super pac-gomme
    protected boolean superPacGomme = false;      // Mode super actif ?
    protected int timerSuperPacGomme = 0;         // Tours restants
    
    /**
     * Constructeur du PacmanGame
     * 
     * @param levelPath
     * @param pacmanClients
     */
    public PacmanGame(String levelPath, Vector<AgentPacman> pacmanClients) {
        super(0);
        try {
            this.maze = new Maze(levelPath);
            initializeGame();
            for (Agent agent : agents) {
                if (agent instanceof AgentPacman) {
                    pacmanClients.add((AgentPacman) agent);
                }
            }
        } catch (Exception e) {
            logger.error("Erreur lors du chargement du niveau", e);
            this.agents = new ArrayList<>();
        }
    }

    /**
     * Initialise le jeu 
     */
    @Override
    public void initializeGame() {
        logger.debug("Initialisation du jeu");
        
        // Réinitialisation des valeurs du jeu
        superPacGomme = false;
        timerSuperPacGomme = 0;
        
        // Définir le maxTurn basé sur la taille du maze
        this.maxTurn = maze.getSizeX()*maze.getSizeY();
        
        // Initialiser les agents
        agents = new ArrayList<Agent>();
        ArrayList<PositionAgent> pacmanStarts = maze.getPacmans();
        
        // Premier Pac-Man : contrôlé par le joueur
        if (pacmanStarts.size() > 0) {
            agents.add(new FactoryPacman().createAgent(pacmanStarts.get(0), new StrategyControlePacman()));
        }
        
        // Autres Pac-Man : controles par les joueurs
        if (pacmanStarts.size() > 1) {
            for (int i = 1; i < pacmanStarts.size(); i++) {
                agents.add(new FactoryPacman().createAgent(pacmanStarts.get(i), new StrategyControlePacman()));
            }
        }
        
        //Ajout des ghosts avec stratégie d'équipe - tous travaillent ensemble
        StrategySmart teamStrategy = new StrategySmart(this, true); // true = stratégie d'équipe
        maze.getGhosts().forEach(positionAgent -> {
            agents.add(new FactoryGhost().createAgent(positionAgent, teamStrategy));
        });
    }

    /**
     * Exécute un tour de jeu
     */
    @Override
    public void takeTurn() {
        logger.debug("Tour {} du jeu en cours", this.getTurn());

        //gestion de la durée du superPacGomme
        if(superPacGomme){
            --timerSuperPacGomme;
            if(timerSuperPacGomme <= 0){
                superPacGomme = false;
                logger.info("Fin du super pac-gomme");
            }
        }

        //Sauvegarde des positions de chaque agents
        for(Agent a : agents){
            a.savePreviousPos();
            AgentAction chosen = a.getStrategy().getAction(a, maze);
            moveAgent(a, chosen);
        }

        //Check si un pacman est mangé ou ghost si superPacGomme
        for (Agent pacman : agents) {
            if (pacman instanceof AgentPacman) {
                AgentPacman pacmanAgent = (AgentPacman) pacman;
                for (Agent ghost : agents) {
                    if (ghost instanceof AgentGhost) {
                        //si un pacman et un ghost se retrouve sur la même cellule
                        boolean sameCell = pacman.getPos().equals(ghost.getPos());

                        //si un pacman et un ghost se sont croisé (échange de case donc on vérifie la position précédente)
                        PositionAgent pacmanPrev = pacman.getPreviousPos();
                        PositionAgent ghostPrev = ghost.getPreviousPos();
                        boolean crossed = pacmanPrev != null && ghostPrev != null
                            && pacman.getPos().equals(ghostPrev)
                            && pacmanPrev.equals(ghost.getPos());

                        if (sameCell || crossed) {
                            //PacGomme active donc chasse les ghost
                            if(superPacGomme){
                                ghost.kill();
                                pacmanAgent.eatGhost();
                                logger.info("Ghost {} mangé !", ghost.getId());
                            }else{ //sinon chasse les pacmans
                                pacman.kill();
                                logger.info("Pacman {} mangé !", pacman.getId());
                            }
                        }
                    }
                }
            }
        }
        
    }

    /**
     * Vérifie si le jeu peut continuer
     * 
     * @return
     */
    @Override
    public boolean gameContinue() {
        // Si les agents ne sont pas encore initialisés, le jeu ne peut pas continuer
        if (agents == null || agents.isEmpty()) {
            return false;
        }
        
        // Vérifie s'il reste au moins un pacman vivant
        boolean hasPacmanAlive = false;
        
        for(Agent a : agents){
            if(a instanceof AgentPacman){
                if(a.getPos().getX() >= 0 && a.getPos().getY() >= 0){
                    hasPacmanAlive = true;
                    break;
                }
            }
        }
        
        // Déterminer la raison de fin si le jeu s'arrête
        if(!hasPacmanAlive || !maze.hasFood())
            return false;
        
        // Le jeu continue
        return true;
    }

    /**
     * Gère la fin du jeu, victoire ou défaite
     */
    @Override
    public void gameOver() {
        int maxScore = -1;
        for (Agent a : agents) {
            if (a instanceof AgentPacman) {
                AgentPacman p = (AgentPacman) a;
                if (p.getPos().getX() >= 0 && p.getPos().getY() >= 0) {
                    if (p.getScore() > maxScore) maxScore = p.getScore();
                }
            }
        }
        // null = tous morts, sinon score max parmi les survivants
        notifierObservateurs(maxScore >= 0 ? maxScore : null);
    }

    /**
     * Getter du labyrinthe
     * 
     * @return
     */
    public Maze getMaze(){
        return maze;
    }

    /**
     * Getter de la liste des agents
     * 
     * @return
     */
    public ArrayList<Agent> getAgents() {
        return agents;
    }

    /**
     * Getter de l'état du super pac-gomme
     * 
     * @return
     */
    public boolean isSuperPacGomme() {
        return superPacGomme;
    }

    /**
     * Gère le déplacement d'un agent en fonction de l'action choisie,
     * En vérifiant la légalité du mouvement et en gérant les interactions avec la nourriture, les capsules et les autres agents.
     * 
     * @param agent
     * @param action
     */
    public void moveAgent(Agent agent, AgentAction action){
        //Si l'action est valide on déplace l'agent
        if(maze.isLegalMove(agent, action.getDirection())){
            PositionAgent pos = agent.getPos();
            Maze.Direction dir = action.getDirection();
            int dx = 0, dy = 0;
            switch(dir) {
                case NORTH: dy = -1; break;
                case SOUTH: dy = 1; break;
                case EAST: dx = 1; break;
                case WEST: dx = -1; break;
                case STOP: break;
            }
            int newX = pos.getX() + dx;
            int newY = pos.getY() + dy;
            pos.setX(newX);
            pos.setY(newY);
            pos.setDir(dir);
            agent.setPos(pos);
            // Si agent=Pacman alors gestion de la nourriture
            if(agent instanceof AgentPacman){
                AgentPacman pacman = (AgentPacman) agent;
                if(maze.isFood(newX, newY)){
                    maze.eatFood(newX, newY);
                    pacman.eatPacGomme();
                }
                else if(maze.isCapsule(newX, newY)){
                    maze.eatCapsule(newX, newY);
                    pacman.eatSuperPacGomme();
                    superPacGomme = true;
                    timerSuperPacGomme = 20;
                    logger.info("Super pac-gomme activé !");
                }
            }
        }
    }
}
