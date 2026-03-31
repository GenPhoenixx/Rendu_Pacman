package message;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;

import javax.imageio.ImageIO;

/**
 * Message envoyé par le client pour faire une requête au serveur (ex: demander la liste des niveaux disponibles).
 */
public class RequestMsg extends Message {

    /**
     * Codes possibles pour les différentes requêtes que le client peut faire au serveur.
     */
    public enum Code {
        NAME,
        ROOM
    }

    /**
     * Classe interne pour représenter les informations d'un niveau (nom et image) dans une requête de type ROOM.
     */
    public static class LevelInfo {
        public String name;
        public String imageBase64;
        public transient BufferedImage image;

        /**
         * Constructeur avec nom et image spécifiés.
         * 
         * @param name
         * @param imageBase64
         */
        public LevelInfo(String name, String imageBase64) {
            this.name = name;
            this.imageBase64 = imageBase64;
        }

        /**
         * Méthode pour obtenir l'image du niveau à partir de la chaîne Base64. L'image est mise en cache après la première décodage.
         * 
         * @return
         */
        public BufferedImage getImage() {
            if (image != null) {
                return image;
            }
            if (imageBase64 == null || imageBase64.isEmpty()) {
                return null;
            }
            try {
                byte[] bytes = Base64.getDecoder().decode(imageBase64);
                image = ImageIO.read(new ByteArrayInputStream(bytes));
                return image;
            } catch (IllegalArgumentException | IOException e) {
                return null;
            }
        }
    };
    
    public Code code;

    public List<LevelInfo> levels;

    /**
     * Constructeur par défaut.
     */
    public RequestMsg() { this.type = Type.REQUEST; }

    /**
     * Constructeur avec code spécifié.
     * 
     * @param code
     */
    public RequestMsg(Code code) {
        this.type = Type.REQUEST;
        this.code = code;
    }

    /**
     * Constructeur avec code et niveaux spécifiés.
     * 
     * @param code
     * @param levels
     */
    public RequestMsg(Code code, List<LevelInfo> levels) {
        this.type = Type.REQUEST;
        this.code = code;
        this.levels = levels;
    }
    
}
