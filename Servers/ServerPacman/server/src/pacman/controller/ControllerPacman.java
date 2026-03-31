package pacman.controller;

import java.io.PrintWriter;
import java.util.ArrayList;

import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import message.GameEndMsg;
import message.GameNewMsg;
import message.GameUpdateMsg;
import pacman.model.Maze;
import pacman.model.PacmanGame;
import pacman.model.agent.Agent;
import pacman.model.agent.AgentGhost;
import pacman.model.agent.PositionAgent;
import pacman.model.agent.AgentPacman;
import pacman.model.utils.Observable;

/**
 * Classe ControllerPacman - Contrôleur spécifique au jeu Pacman.
 */
public class ControllerPacman extends Controller {
    private static final Logger logger = LogManager.getLogger(ControllerPacman.class);

    private AgentPacman agent;
    private PrintWriter out;
    private final Gson gson;
    private boolean[][] previousFood;
    private boolean[][] previousCapsules;
    
    /**
     * Constructeur du ControllerPacman.
     * 
     * @param game Le PacmanGame à contrôler
     * @param agent L'agent Pacman à contrôler
     * @param out Le PrintWriter pour envoyer des messages au client
     * @param gson L'instance Gson pour la sérialisation JSON
     */
    public ControllerPacman(PacmanGame game, AgentPacman agent, PrintWriter out, Gson gson) {
        super(game);
        game.setTime(400);
        this.agent = agent;
        this.out = out;
        this.gson = gson;
        out.println(gson.toJson(new GameNewMsg(game.getMaze())));
        resetDeltaTracking(game.getMaze());
    }
    
    /**
     * Actualise le controller lors des changements du modèle.
     * 
     * @param obj
     */
    @Override
    public void actualiser(Observable obj) {
        if (obj instanceof PacmanGame) {
            PacmanGame g = (PacmanGame) obj;
            logger.debug("Controller notifié - Tour: {}", g.getTurn());
            out.println(gson.toJson(createDeltaUpdate(g.getMaze(), g.isSuperPacGomme())));
        }
    }

    /**
     * Actualise le controller lors des changements du modèle avec un message spécifique.
     * 
     * @param obj
     * @param message
     */
    @Override
    public void actualiser(Observable obj, Object message) {
        if (obj instanceof PacmanGame) {
            boolean alive = agent.getPos().getX() >= 0 && agent.getPos().getY() >= 0;
            if (message instanceof Integer && alive && agent.getScore() == (Integer) message) {
                out.println(gson.toJson(new GameEndMsg("VICTORY", agent.getScore())));
            } else {
                out.println(gson.toJson(new GameEndMsg("DEFEAT", agent.getScore())));
            }
        }
    }

    /**
     * Gère les actions utilisateur en les déléguant à l'état courant du jeu.
     * 
     * @param action
     * @return
     */
    private void resetDeltaTracking(Maze maze) {
        int sizeX = maze.getSizeX();
        int sizeY = maze.getSizeY();
        previousFood = new boolean[sizeX][sizeY];
        previousCapsules = new boolean[sizeX][sizeY];
        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                previousFood[x][y] = maze.isFood(x, y);
                previousCapsules[x][y] = maze.isCapsule(x, y);
            }
        }
    }

    /**
     * Crée un message de mise à jour du jeu en comparant l'état actuel du labyrinthe avec l'état précédent pour détecter les changements (nourriture mangée, capsules mangées).
     * 
     * 1. Compare l'état actuel du labyrinthe avec l'état précédent pour détecter les changements (nourriture mangée, capsules mangées).
     * 2. Met à jour les tableaux de suivi pour le prochain tour.
     * 3. Crée et retourne un GameUpdateMsg avec les positions des agents et les éléments consommés.
     * 
     * @param maze
     * @param ghostsScared
     * @return
     */
    private GameUpdateMsg createDeltaUpdate(Maze maze, boolean ghostsScared) {
        // Si les tableaux de suivi n'ont pas été initialisés ou si la taille du labyrinthe a changé, les réinitialiser
        if (previousFood == null || previousCapsules == null
                || previousFood.length != maze.getSizeX()
                || previousFood[0].length != maze.getSizeY()) {
            resetDeltaTracking(maze);
        }

        ArrayList<PositionAgent> eatenFood = new ArrayList<>();
        ArrayList<PositionAgent> eatenCapsules = new ArrayList<>();

        // Parcourir le labyrinthe pour détecter les changements
        for (int x = 0; x < maze.getSizeX(); x++) {
            for (int y = 0; y < maze.getSizeY(); y++) {
                boolean currentFood = maze.isFood(x, y);
                boolean currentCapsule = maze.isCapsule(x, y);

                if (previousFood[x][y] && !currentFood) {
                    eatenFood.add(new PositionAgent(x, y, Maze.Direction.STOP));
                }
                if (previousCapsules[x][y] && !currentCapsule) {
                    eatenCapsules.add(new PositionAgent(x, y, Maze.Direction.STOP));
                }

                previousFood[x][y] = currentFood;
                previousCapsules[x][y] = currentCapsule;
            }
        }

        // Créer et retourner le message de mise à jour du jeu
        return new GameUpdateMsg(
                extractPacmanPositions(),
                extractGhostPositions(),
                eatenFood,
                eatenCapsules,
                ghostsScared);
    }

    /**
     * Extrait les positions des agents Pacman du jeu et les convertit en une liste de PositionAgent pour les envoyer au client.
     * 
     * @return
     */
    private ArrayList<PositionAgent> extractPacmanPositions() {
        ArrayList<PositionAgent> positions = new ArrayList<>();
        for (Agent current : game.getAgents()) {
            if (current instanceof AgentPacman) {
                PositionAgent position = current.getPos();
                positions.add(new PositionAgent(position.getX(), position.getY(), position.getDir()));
            }
        }
        return positions;
    }

    /**
     * Extrait les positions des agents fantômes du jeu et les convertit en une liste de PositionAgent pour les envoyer au client.
     *
     * @return
     */
    private ArrayList<PositionAgent> extractGhostPositions() {
        ArrayList<PositionAgent> positions = new ArrayList<>();
        for (Agent current : game.getAgents()) {
            if (current instanceof AgentGhost) {
                PositionAgent position = current.getPos();
                positions.add(new PositionAgent(position.getX(), position.getY(), position.getDir()));
            }
        }
        return positions;
    }

}