package net;

import java.io.*;
import java.net.Socket;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.Gson;

import message.StopMsg;
import view.RemoteViewCommand;

/**
 * Classe gérant la connexion au serveur et la déconnexion.
 * 
 * RESPONSABILITÉS:
 * - Établir une connexion UDP avec le serveur
 * - Gérer proprement la fermeture de la connexion (y compris sur interruption)
 */
public class Connection {

    private static final Logger logger = LogManager.getLogger(Connection.class);

    private final Socket so;
    private final BufferedReader in;
    private final PrintWriter out;
    private final Gson gson = new Gson();

    /**
     * Constructeur de Connection
     * Établit une connexion UDP avec le serveur et prépare les flux de communication.
     * Ajoute un shutdown hook pour garantir l'envoi d'un StopMsg au serveur en cas d'interruption (Ctrl+C) ou de fermeture de l'application.
     * 
     * @param host
     * @param port
     * @throws IOException
     */
    public Connection(String host, int port) throws IOException {
        this.so = new Socket(host, port); // Établir la connexion UDP
        this.in = new BufferedReader(new InputStreamReader(so.getInputStream())); // Préparer le flux de lecture
        this.out = new PrintWriter(so.getOutputStream(), true); // Préparer le flux d'écriture (auto-flush)
        Runtime.getRuntime().addShutdownHook(new Thread(() -> { // Hook de shutdown pour gérer la déconnexion proprement
            logger.info("Signal détecté ! Nettoyage en cours...");
            this.out.println(gson.toJson(new StopMsg()));
            closeQuietly();
        }));
    }

    /**
     * Ouvre la communication avec le serveur.
     * Démarre un thread pour recevoir les messages du serveur.
     * Lance la vue de manette sans fil.
     * 
     * @throws IOException
     */
    public void run() throws IOException {
        try {
            // Démarrer le thread de réception des messages du serveur
            Receiver receiver = new Receiver(in, out, gson);
            Thread tRecv = new Thread(receiver, "receiver");
            tRecv.start();

            // Configurer la vue distante pour recevoir les commandes du serveur
            RemoteViewCommand remoteViewCommand = new RemoteViewCommand(receiver);
            receiver.setRemoteViewCommand(remoteViewCommand);
            receiver.requestRemoteFocus();

            // Attendre que le receiver se termine (quand le serveur ferme la connexion)
            try {
                tRecv.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } finally {
            closeQuietly();
        }
    }

    /**
     * Ferme silencieusement les ressources de la connexion (flux et socket).
     */
    private void closeQuietly() {
        try { 
            in.close(); // Fermer le flux de lecture
         } catch (IOException ignored) {}
        try { 
            out.close(); // Fermer le flux d'écriture (PrintWriter n'est pas déclaré throws IOException)
        } catch (Exception ignored) {}
        try { 
            so.close(); // Fermer la socket 
        } catch (IOException ignored) {}
    }
}
