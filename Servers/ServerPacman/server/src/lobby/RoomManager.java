package lobby;

import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Classe RoomManager - Gestionnaire des salles de jeu
 */
public class RoomManager {

    private static final Logger logger = LogManager.getLogger(RoomManager.class);

    private final List<GameRoom> rooms = new ArrayList<>();
    private int nextId = 1;

    /**
     * Constructeur de RoomManager
     */
    public RoomManager() {
    	Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Signal détecté ! Nettoyage en cours...");
            for (GameRoom room : rooms) {
                room.shutdown();
            }
        }));
    }

    /**
     * Assigne une salle de jeu à un client en fonction du type de salle demandé
     * 
     * @param client
     * @param typeRoom
     * @return
     */
    public synchronized GameRoom assignRoom(ClientHandler client, String typeRoom) {
        GameRoom room = null;
        if (typeRoom.equals("solo")) {
            logger.debug("Création d'une salle solo");
            room = new GameRoom("room-" + nextId++, 1,"layouts/mediumClassic.lay");
            rooms.add(room);
        } else if (typeRoom.equals("duel")) {
            logger.debug("Recherche/création d'une salle duel");
            room = findAvailableRoom();
            if (room == null) {
                room = new GameRoom("room-" + nextId++, 2,"layouts/mediumClassic_twoPacman.lay");
                rooms.add(room);
            }
        }
        if (room == null) {
            logger.warn("Type de salle invalide: {}", typeRoom);
            return null;
        }
        room.join(client);
        return room;
    }

    /**
     * Gère le départ d'un client d'une salle de jeu
     * 
     * @param room
     * @param client
     */
    public synchronized void onLeave(GameRoom room, ClientHandler client) {
        if (room == null) return;
        room.leave(client);

        // option : nettoyage des rooms vides
        if (room.isEmpty()) {
            rooms.remove(room);
        }
    }

    /**
     * Trouve une salle de jeu disponible pour les duels
     * 
     * @return
     */
    private GameRoom findAvailableRoom() {
        for (GameRoom r : rooms) {
            if (r.hasAvailableSlot()) return r;
        }
        return null;
    }
}
