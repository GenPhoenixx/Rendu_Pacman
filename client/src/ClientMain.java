
import java.io.IOException;
import java.net.UnknownHostException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.cdimascio.dotenv.Dotenv;

import net.Connection;
import view.PanelError;

/**
 * Classe principale du client.
 */
public class ClientMain {

    private static final Logger logger = LogManager.getLogger(ClientMain.class);

    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure()
                      .directory(".")
                      .load();

        String host = dotenv.get("SERVER_HOST"); // Adresse du serveur à laquelle se connecter
        int port;
        try {
            port = Integer.parseInt(dotenv.get("SERVER_PORT")); // Port du serveur à laquelle se connecter
        } catch (NumberFormatException e) {
            logger.error("Port invalide dans la configuration: {}", e.getMessage());
            PanelError.showStandaloneError("Configuration invalide", "Verifiez votre fichier de configuration.");
            return;
        }

        try {
            // Établit la connexion avec le serveur et lance la communication
            Connection c = new Connection(host, port);
            c.run();
        } catch (UnknownHostException e) {
            logger.error("Hôte inconnu: {}", e.getMessage());
            PanelError.showStandaloneError("Serveur introuvable", "Impossible de joindre le serveur. Verifiez votre connexion reseau.");
        } catch (IOException e) {
            logger.error("Erreur I/O lors de la connexion: {}", e.getMessage());
            PanelError.showStandaloneError("Erreur de connexion", "Impossible de se connecter au serveur.");
        }
    }
}
