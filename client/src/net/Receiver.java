package net;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.function.Consumer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import state.CliState;
import state.HandshakeState;
import message.*;
import message.RequestMsg.LevelInfo;
import utils.Maze;
import view.PanelConnection;
import view.RemoteViewCommand;
import view.ViewPacmanGame;

/**
 * Classe gérant la réception des messages du serveur et la mise à jour de la vue en conséquence.
 * 
 * RESPONSABILITÉS:
 * - Recevoir et traiter les messages du serveur en temps réel
 * - Mettre à jour la vue (ViewPacmanGame) selon les messages reçus
 * - Gérer les transitions d'état du client (ex: handshake, sélection de niveau, jeu en cours)
 * - Fournir des méthodes pour envoyer des messages au serveur (ex: commandes de la manette)
 */
public class Receiver implements Runnable {

    private static final Logger logger = LogManager.getLogger(Receiver.class);

    private final BufferedReader in;
    private final PrintWriter out;
    private final Gson gson;

    private ViewPacmanGame viewPacmanGame = new ViewPacmanGame(); // Vue principale du jeu
    private CliState state = new HandshakeState(); // État initial du client (handshake)
    private RemoteViewCommand remoteViewCommand;

    /**
     * Constructeur de Receiver
     * Initialise les flux de communication et la référence à la vue.
     * 
     * @param in
     * @param out
     * @param gson
     */
    public Receiver(BufferedReader in, PrintWriter out, Gson gson) {
        this.in = in;
        this.out = out;
        this.gson = gson;
    }

    /**
     * Méthode principale du thread de réception.
     * Lance la boucle de lecture des messages du serveur, les parse et les traite selon leur type.
     */
    @Override
    public void run() {
        try {
            String line;
            while (true) {
                line = in.readLine();
                if (line == null) {
                    viewPacmanGame.disconnect();
                    break;
                }

                Message srv;
                try {
                    srv = Message.parse(gson, line);
                    if (srv == null) {
                        logger.warn("Message serveur inconnu, ignoré.");
                        continue;
                    }
                    if (srv instanceof StopMsg) {
                        viewPacmanGame.disconnect();
                        break;
                    }
                } catch (JsonSyntaxException | IllegalStateException e) {
                    logger.warn("Message serveur invalide (JSON): {}", e.getMessage());
                    continue;
                }
                logger.debug("Message serveur reçu: {}", srv.type);

                state.handle(this, srv);
            }
        } catch (IOException e) {
            logger.error("Connexion au serveur perdue: {}", e.getMessage());
            viewPacmanGame.showError("Connexion perdue", "La connexion avec le serveur a ete interrompue.");
        }
    }

    /**
     * Setter Pour l'état du client.
     * 
     * @param state
     */
    public void setState(CliState state) {
        this.state = state;
    }

    /**
     * Gère l'entrée utilisateur en fonction de l'état actuel du client.
     * 
     * @param button
     */
    public void handleInput(CliState.Button button) {
        state.handleInput(this, button);
    }

    /**
     * Envoie La liste des niveaux disponibles à la vue pour affichage et sélection.
     * 
     * @param levelInfos
     */
    public void ensureView(List<LevelInfo> levelInfos) {
        viewPacmanGame.showSelector(levelInfos);
    }

    /**
     * Affiche le panel de connexion et gère la soumission des identifiants.
     * 
     * @param onConnect
     */
    public void showConnection(Consumer<PanelConnection.Credentials> onConnect) {
        viewPacmanGame.showConnection(onConnect, this::requestRemoteFocus);
    }

    /**
     * Setter pour la RemoteViewCommand.
     * 
     * @param remoteViewCommand
     */
    public void setRemoteViewCommand(RemoteViewCommand remoteViewCommand) {
        this.remoteViewCommand = remoteViewCommand;
    }

    /**
     * Demande le focus à la RemoteViewCommand si elle est définie.
     */
    public void requestRemoteFocus() {
        if (remoteViewCommand != null) {
            remoteViewCommand.requestRemoteFocus();
        }
    }

    /**
     * Navigue vers l'élément suivant dans le panel de connexion.
     */
    public void connectionNavigateNext() {
        viewPacmanGame.navigateConnectionNext();
    }

    /**
     * Navigue vers l'élément précédent dans le panel de connexion.
     */
    public void connectionNavigatePrevious() {
        viewPacmanGame.navigateConnectionPrevious();
    }

    /**
     * Soumet les informations de connexion.
     */
    public void connectionSubmit() {
        viewPacmanGame.submitConnection();
    }

    /**
     * Affiche un message d'erreur dans le panel de connexion.
     * 
     * @param errorMessage
     */
    public void showConnectionError(String errorMessage) {
        viewPacmanGame.showConnectionError(errorMessage);
    }

    /**
     * Affiche le panel de sélection de niveau.
     * 
     * @param onLevelConfirmed
     */
    public void showLevelSelector(Consumer<LevelInfo> onLevelConfirmed) {
        viewPacmanGame.selectLevel(onLevelConfirmed);
    }

    /**
     * Navigue vers l'élément précédent dans le sélecteur de niveau.
     */
    public void selectorNavigateLeft() {
        viewPacmanGame.navigateSelectorLeft();
    }

    /**
     * Navigue vers l'élément suivant dans le sélecteur de niveau.
     */
    public void selectorNavigateRight() {
        viewPacmanGame.navigateSelectorRight();
    }

    /**
     * Confirme la sélection du niveau.
     */
    public void selectorConfirmLevel() {
        viewPacmanGame.confirmSelectorLevel();
    }

    /**
      * Met à jour la vue du jeu avec le labyrinthe reçu du serveur.
      * 
      * @param maze
      */
    public void ensureView(Maze maze) {
        viewPacmanGame.set(maze);
    }

    /**
      * Met à jour la vue du jeu avec les informations de mise à jour reçues du serveur.
      * 
      * @param update
      */
    public void updateView(GameUpdateMsg update) {
        viewPacmanGame.update(update);
    }

    /**
      * Met à jour la vue du jeu avec le résultat de la partie.
      *
      * @param result
      * @param score
      */
    public void updateEnd(String result, int score) {
        viewPacmanGame.update(result, score);
    }

    /**
      * Met à jour la vue du jeu avec le compte à rebours.
      * 
      * @param text
      */
    public void updateCountdown(String text) {
        viewPacmanGame.updateCountdown(text);
    }

    /**
      * Envoie un message au serveur.
      * 
      * @param message
      */
    public void send(Message message) {
        out.println(gson.toJson(message));
    }

}
