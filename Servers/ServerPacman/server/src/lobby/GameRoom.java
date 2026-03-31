package lobby;

import java.io.IOException;
import java.util.Set;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import pacman.model.PacmanGame;
import pacman.model.agent.AgentPacman;

import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import message.*;
import message.MsgWithWebServ.PostEndMatch;

/**
 * Classe GameRoom - Représente une salle de jeu où les clients peuvent jouer ensemble
 */
public class GameRoom implements Runnable{

    private static final Logger logger = LogManager.getLogger(GameRoom.class);

    private final String id;
    private final int capacity;

    private final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();
    private final Gson gson = new Gson();
    private Vector<AgentPacman> freepacman = new Vector<>();
    private final PacmanGame game;
    private final Thread thread;
    private final AtomicBoolean scoreDisplayed = new AtomicBoolean(false);

    /**
     * Constructeur de GameRoom
     * 
     * @param id
     * @param capacity
     * @param layout
     */
    public GameRoom(String id, int capacity, String layout) {
        this.id = id;
        this.capacity = capacity;
        this.game = new PacmanGame(layout, freepacman);
        this.thread = new Thread(this, "gameroom-" + id);
        this.thread.start();
    }

    /**
     * Permet à un client de rejoindre cette salle de jeu
     * 
     * @param c
     */
    public void join(ClientHandler c) {
        c.setController(game,freepacman.remove(0));
        clients.add(c);
    }

    /**
     * Termine la partie et nettoie les ressources associées à cette salle de jeu
     */
    public void shutdown() {
        for (ClientHandler c : clients) {
            c.shutdownServer();
        }
        thread.interrupt();
    }

    /**
     * Récupère l'identifiant de cette salle de jeu
     * 
     * @return
     */
    public String id() {return id;}

    /**
     * Récupère le nombre de clients actuellement dans cette salle de jeu
     * 
     * @return
     */
    public int size() {return clients.size();}

    /**
     * Vérifie si la salle de jeu est pleine
     * 
     * @return
     */
    public boolean isFull() {return size() >= capacity;}

    /**
     * Vérifie si la salle de jeu a encore des slots disponibles (clients ET agents pacman)
     *
     * @return
     */
    public boolean hasAvailableSlot() {return !isFull() && !freepacman.isEmpty();}

    /**
     * Vérifie si la salle de jeu est vide
     * 
     * @return
     */
    public boolean isEmpty() {return clients.isEmpty();}

    /**
     * Gère le départ d'un client de cette salle de jeu
     * Affiche les scores finaux si c'est le premier départ
     * 
     * @param c
     */
    public void leave(ClientHandler c) {
        if (scoreDisplayed.compareAndSet(false, true)) {
            int maxScore = -1;
            for (ClientHandler h : clients) {
                if (h.isAlive() && h.getScore() > maxScore) maxScore = h.getScore();
            }
            final int finalMax = maxScore;
            logger.info("=== SCORES FINAUX ===");
            PostEndMatch postEndMatch = new PostEndMatch();
            for (ClientHandler h : clients) {
                String name = h.getName() ;
                boolean wins = h.isAlive() && finalMax >= 0 && h.getScore() == finalMax;
                logger.info("{} : {} pts  \u2192  {}", name, h.getScore(), wins ? "VICTOIRE" : "D\u00c9FAITE");
                postEndMatch.addJoueur(name, h.getScore(), wins);
            }
            logger.info("====================");
            try {
                ApiClient.SaveGame(gson.toJson(postEndMatch));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("Sauvegarde de la partie interrompue", e);
            } catch (IOException e) {
                logger.error("Erreur réseau lors de la sauvegarde de la partie", e);
            }
        }
        clients.remove(c);
        c.endGameFromServer();
    }

    /**
     * Envoie un message de compte à rebours à tous les clients de cette salle de jeu pour leur indiquer le temps restant avant le début de la partie
     * 
     * @param text
     */
    private void broadcastCountdown(String text) {
        String json = gson.toJson(new GameCountdownMsg(text));
        for (ClientHandler c : clients) {
            c.sendLine(json);
        }
    }

    /**
     * Exécute la logique principale de la salle de jeu, y compris le compte à rebours avant le début de la partie.
     */
    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted() && !runCountdown()) {
            // attend que la room soit pleine
        }
        if (!Thread.currentThread().isInterrupted()) {
            for (ClientHandler c : clients) {
                c.startGameFromServer();
            }
        }
    }

    /**
     * Gère le compte à rebours avant le début de la partie et envoie les messages correspondants aux clients. 
     * Si un client quitte la salle pendant le compte à rebours, le compte à rebours est annulé et un message d'attente est envoyé à tous les clients.
     * 
     * @return true si le compte à rebours s'est déroulé jusqu'au bout, false s'il a été interrompu par un client quittant la salle
     */
    private boolean runCountdown() {
        try {
            for (int i = 5; i >= 1; i--) {
                if (!isFull()) {
                    broadcastCountdown("WHAITING FOR PLAYERS...");
                    return false;
                }
                broadcastCountdown(String.valueOf(i));
                Thread.sleep(1000);
            }
            broadcastCountdown("GO!");
            Thread.sleep(1000);
            broadcastCountdown("");
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
