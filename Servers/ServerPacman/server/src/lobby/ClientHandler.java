package lobby;

import java.awt.image.BufferedImage;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import javax.imageio.ImageIO;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import message.ActionMsg;
import message.Message;
import message.RequestMsg;
import message.ReturnMsg;
import message.StopMsg;
import message.MsgWithWebServ.RequestConnect;
import pacman.controller.ControllerPacman;
import pacman.model.Maze;
import pacman.model.PacmanGame;
import pacman.model.agent.AgentPacman;
import pacman.model.strategy.StrategyControlePacman;
import state.*;

/**
 * Classe ClientHandler - Gestionnaire des clients
 */
public class ClientHandler implements Runnable {

    private static final Logger logger = LogManager.getLogger(ClientHandler.class);

    private final Socket so;
    private final RoomManager roomManager;
    private BufferedReader in = null;
    private PrintWriter out = null;
    private final Gson gson = new Gson();

    private String pseudo = null;
    private AgentPacman agent = null;
    private ControllerPacman controller = null;
    private GameRoom room = null;
    private String roomType = null;
    private ServerState state = new HandshakeState();

    /**
     * Constructeur de ClientHandler
     * 
     * @param so
     * @param roomManager
     */
    public ClientHandler(Socket so, RoomManager roomManager) {
        this.so = so;
        this.roomManager = roomManager;
    }

    /**
     * Récupère le pseudo du client
     * 
     * @return
     */
    public String getName() {
        return this.pseudo;
    }

    /**
     * Envoie une ligne de texte au client
     * 
     * @param line
     */
    public void sendLine(String line) {
        out.println(line);
    }

    /**
     * Convertit un message en JSON
     * 
     * @param message
     * @return
     */
    public String toJson(Message message) {
        return gson.toJson(message);
    }

    /**
     * Envoie une requête au client pour obtenir son pseudo
     */
    public void sendRequestName() {
        sendLine(toJson(new RequestMsg(RequestMsg.Code.NAME)));
    }

    /**
     * Envoie une requête au client pour obtenir la salle de jeu
     */
    public void sendRequestRoom() {
        List<RequestMsg.LevelInfo> levels = new ArrayList<>();
        File layoutsDir = new File("icons");

        File[] files = layoutsDir.listFiles((dir, name) -> name.endsWith(".png"));
        if (files != null) {
            for (File file : files) {
                try {
                    BufferedImage img = ImageIO.read(file);
                    if (img != null) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        ImageIO.write(img, "png", baos);
                        String imageBase64 = Base64.getEncoder().encodeToString(baos.toByteArray());
                        levels.add(new RequestMsg.LevelInfo(file.getName(), imageBase64));
                    }
                } catch (IOException e) {
                    logger.warn("Erreur lors de la lecture du fichier {}: {}", file.getName(), e.getMessage());
                }
            }
        }
        sendLine(toJson(new RequestMsg(RequestMsg.Code.ROOM, levels)));
    }

    /**
     * Récupère le gestionnaire de salles de jeu
     * 
     * @return
     */
    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    /**
     * Setter pour l'état du serveur
     * 
     * @param state
     */
    public void setState(ServerState state) {
        this.state = state;
        this.state.enter(this);
    }

    /**
     * Assigne une salle de jeu à ce client
     * 
     * @param typeRoom
     */
    public void assignRoom(String typeRoom) {
        this.roomType = typeRoom;
        this.room = roomManager.assignRoom(this, typeRoom);
    }

    /**
     * Setter pour le contrôleur de jeu et l'agent Pacman associé
     * 
     * @param game
     * @param agent
     */
    public void setController(PacmanGame game, AgentPacman agent) {
        this.controller = new ControllerPacman(game, agent, out, gson);
        this.agent = agent;
    }

    public int getScore() {
        return agent != null ? agent.getScore() : 0;
    }

    public boolean isAlive() {
        return agent != null && agent.getPos().getX() >= 0 && agent.getPos().getY() >= 0;
    }

    /**
     * Démarre la partie depuis le serveur
     */
    public void startGameFromServer() {
        if (controller != null) {
            controller.play();
        }
    }

    /**
     * Termine la partie depuis le serveur
     */
    public void endGameFromServer() {
        if (controller != null) {
            controller.forceEnd();
        }
    }

    /**
     * Met à jour l'état du jeu et envoie les informations nécessaires au client pour mettre à jour son affichage
     * 
     * @param update
     */
    @Override
    public void run() {
        try {
            this.in = new BufferedReader(new InputStreamReader(so.getInputStream()));
            this.out = new PrintWriter(so.getOutputStream(), true);

            state.enter(this);
            String line;
            Message msg;
            while (true) {
                line = in.readLine();
                if (line == null) break;

                try {
                    msg = Message.parse(gson, line);
                if (msg instanceof StopMsg) break;
                } catch (JsonSyntaxException | IllegalStateException e) {
                    out.println(gson.toJson(new ReturnMsg(ReturnMsg.Code.ERROR, "JSON invalide")));
                    continue;
                }

                state.handle(this, msg);
            }
        } catch (IOException e) {
            logger.warn("Connexion perdue avec {}: {}", (pseudo != null ? pseudo : "client inconnu"), e.getMessage());
        } finally {
            if (agent != null && (controller == null || !controller.isGameOver())) {
                // Le joueur a quitté en cours de partie : tuer son pacman et remettre le score à 0
                agent.kill();
                agent.resetScore();
            }
            roomManager.onLeave(room, this);
            try { so.close(); } catch (IOException ignored) {}
        }
    }

    /**
     * Gère les messages d'action envoyés par le client pour contrôler le jeu
     * 
     * @param am
     */
    public void handleGameMessage(ActionMsg am) {
        if (am.action == ActionMsg.Action.HAUT) {
            ((StrategyControlePacman) agent.getStrategy()).setDirection(Maze.Direction.NORTH);
            logger.debug("Client {} action HAUT", pseudo);
        }
        else if (am.action == ActionMsg.Action.BAS) {
            ((StrategyControlePacman) agent.getStrategy()).setDirection(Maze.Direction.SOUTH);
            logger.debug("Client {} action BAS", pseudo);
        }
        else if (am.action == ActionMsg.Action.GAUCHE) {
            ((StrategyControlePacman) agent.getStrategy()).setDirection(Maze.Direction.WEST);
            logger.debug("Client {} action GAUCHE", pseudo);
        }
        else if (am.action == ActionMsg.Action.DROITE) {
            ((StrategyControlePacman) agent.getStrategy()).setDirection(Maze.Direction.EAST);
            logger.debug("Client {} action DROITE", pseudo);
        }
        else if (am.action == ActionMsg.Action.ACTION) {
            if (room != null && !room.isFull() && !controller.isGameOver())
                return; // ne rien faire si la partie n'est pas encore commencée
            if (controller.handleAction(am.action)) {
                if (room != null) {
                    roomManager.onLeave(room, this); // quitter la room actuelle (avec nettoyage dans RoomManager)
                    room = null;
                }
                String typeRoom = roomType != null ? roomType : "solo";
                assignRoom(typeRoom);
                logger.info("Client {} action RESTART", pseudo);
            } else {
                logger.debug("Client {} action ACTION", pseudo);
            }
        }
    }

    /**
     * Envoie un message de fin de partie au client pour lui indiquer le résultat (victoire, défaite, etc.)
     * 
     * @param endText
     */
    public void shutdownServer() {
        sendLine(toJson(new StopMsg()));
    }

    public int Connect(String name, String password) {
        try {
            return ApiClient.Connect(gson.toJson(new RequestConnect(name, password)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Connexion API interrompu pour {}", name, e);
        } catch (IOException e) {
            logger.error("Erreur réseau lors de la connexion API pour {}", name, e);
        }
        return ApiClient.ERROR;
    }
}