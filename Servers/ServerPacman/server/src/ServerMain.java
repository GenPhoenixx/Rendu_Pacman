
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import io.github.cdimascio.dotenv.Dotenv;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import lobby.ApiClient;
import lobby.ClientHandler;
import lobby.RoomManager;

/**
 * Classe ServerMain - Point d'entrée du serveur
 */
public class ServerMain {

    private static final Logger logger = LogManager.getLogger(ServerMain.class);

    /**
     * Point d'entrée du serveur
     * 
     * @param args Les arguments de la ligne de commande
     */
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure()
                      .load();

        int port;
        try {
            port = Integer.parseInt(dotenv.get("PORT"));
        } catch (NumberFormatException e) {
            logger.error("Port invalide dans la configuration", e);
            return;
        }

        ApiClient.init(dotenv); // Initialiser le client API avec les variables d'environnement

        RoomManager roomManager = new RoomManager();

        try (ServerSocket ecoute = new ServerSocket(port)) {
            logger.info("Serveur mis en place sur le port {}", port);

            while (true) {
                Socket so = ecoute.accept();
                logger.info("Client connecté: {}:{}", so.getInetAddress(), so.getPort());
                new Thread(new ClientHandler(so, roomManager)).start();
            }

        } catch (IOException e) {
            logger.error("Problème lors du démarrage du serveur", e);
        }
    }
}
