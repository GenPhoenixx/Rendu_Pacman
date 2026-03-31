package view;

import java.awt.*;
import javax.swing.*;

import message.GameUpdateMsg;
import message.RequestMsg.LevelInfo;

import java.util.List;
import java.util.function.Consumer;

import utils.Maze;
import utils.PositionAgent;

/**
 * Classe ViewPacmanGame - Vue principale du jeu Pacman
 */
public class ViewPacmanGame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    protected PanelConnection connectionPanel; // Panel de connexion
    protected PanelSelectorRoom selectorPanel; // Panel de sélection de niveau
    protected PanelPacmanGame gamePanel;       // Panel de rendu du labyrinthe
    protected PanelError errorPanel;           // Panel d'affichage d'erreur

    /**
     * Constructeur de ViewPacmanGame
     * 
     * @param levelInfos
     */
    public ViewPacmanGame() {
        super("Pacman Game");
        
        setSize(20*50, 11*50);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (screenSize.width - getWidth()) / 2;
        int y = 0;
        setLocation(x, y);


        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        connectionPanel = new PanelConnection();
        selectorPanel = new PanelSelectorRoom();
        gamePanel = new PanelPacmanGame();
        errorPanel = new PanelError();

        mainPanel.add(connectionPanel, "CONNECTION");
        mainPanel.add(selectorPanel, "SELECTOR");
        mainPanel.add(gamePanel, "GAME");
        mainPanel.add(errorPanel, "ERROR");
        add(mainPanel);

        setVisible(true);
    }

    /**
     * Met à jour le labyrinthe affiché dans le panel de jeu
     * 
     * @param maze
     */
    public void update(Maze maze) {
        gamePanel.setMaze(maze);
        // Repaint synchrone pour éviter l'accumulation
        gamePanel.repaint();
    }

    /**
     * Met à jour les positions des agents et les éléments du labyrinthe en fonction du message de mise à jour du jeu
     * 
     * @param update
     */
    public void update(GameUpdateMsg update) {
        Maze maze = gamePanel.getMaze();

        if (update.eatenFood != null) {
            for (PositionAgent p : update.eatenFood) {
                if (p.getX() >= 0 && p.getX() < maze.getSizeX() && p.getY() >= 0 && p.getY() < maze.getSizeY()) {
                    maze.eatFood(p.getX(), p.getY());
                }
            }
        }

        if (update.eatenCapsules != null) {
            for (PositionAgent p : update.eatenCapsules) {
                if (p.getX() >= 0 && p.getX() < maze.getSizeX() && p.getY() >= 0 && p.getY() < maze.getSizeY()) {
                    maze.eatCapsule(p.getX(), p.getY());
                }
            }
        }

        if (update.pacmans != null) {
            gamePanel.setPacmans_pos(update.pacmans);
        }
        if (update.ghosts != null) {
            gamePanel.setGhosts_pos(update.ghosts);
        }
        gamePanel.setGhostsScarred(update.ghostsScared);

        gamePanel.repaint();
    }

    /**
     * Met à jour le type de fin de jeu affiché dans le panel de jeu (victoire, défaite, etc.)
     *
     * @param endText
     * @param score
     */
    public void update(String endText, int score) {
        gamePanel.setGameEndType(endText, score);
        gamePanel.repaint();
    }

    /**
     * Met à jour le texte du compte à rebours affiché dans le panel de jeu (par exemple, pour le temps restant avant la fin du jeu)
     * 
     * @param text
     */
    public void updateCountdown(String text) {
        gamePanel.setCountdownText(text);
        gamePanel.repaint();
    }

    /**
     * Affiche le panel d'erreur avec un titre et un message de détail.
     * Peut être appelé depuis n'importe quel thread.
     *
     * @param title  Titre court de l'erreur
     * @param detail Message explicatif
     */
    public void showError(String title, String detail) {
        SwingUtilities.invokeLater(() -> {
            errorPanel.setError(title, detail);
            cardLayout.show(mainPanel, "ERROR");
        });
    }

    /**
     * Affiche l'état de déconnexion dans le panel d'erreur
     */
    public void disconnect() {
        showError("Connexion perdue", "Le serveur a ferme la connexion.");
    }

    /**
     * Initialise le panel de jeu avec un nouveau labyrinthe
     * 
     * @param maze
     */
    public void set(Maze maze) {
        gamePanel.setGameEndType(null);
        gamePanel.setCountdownText(null);
        gamePanel.setMaze(maze);
        gamePanel.repaint();
        cardLayout.show(mainPanel, "GAME");
    }

    /**
     * Affiche le panel de sélection de niveau et configure le callback pour la confirmation du niveau sélectionné
     * 
     * @param onLevelConfirmed
     */
    public void selectLevel(Consumer<LevelInfo> onLevelConfirmed) {
        selectorPanel.selectLevel(onLevelConfirmed);
    }

    /**
     * Affiche le panel de connexion et configure les callbacks pour la connexion et la demande de focus à distance
     * 
     * @param onConnect
     * @param onRequestRemoteFocus
     */
    public void showConnection(Consumer<PanelConnection.Credentials> onConnect, Runnable onRequestRemoteFocus) {
        connectionPanel.setOnConnect(onConnect);
        connectionPanel.setOnRequestRemoteFocus(onRequestRemoteFocus);
        cardLayout.show(mainPanel, "CONNECTION");
        connectionPanel.requestConnectionFocus();
    }

    /**
     * Méthodes de navigation et de soumission pour le panel de connexion
     */
    public void navigateConnectionNext() {
        connectionPanel.focusNext();
    }

    /**
     * Méthodes de navigation et de soumission pour le panel de connexion
     */
    public void navigateConnectionPrevious() {
        connectionPanel.focusPrevious();
    }

    /**
     * Méthodes de navigation et de soumission pour le panel de connexion
     */
    public void submitConnection() {
        connectionPanel.submitConnection();
    }

    /**
     * Affiche un message d'erreur dans le panel de connexion
     * 
     * @param errorMessage
     */
    public void showConnectionError(String errorMessage) {
        connectionPanel.setErrorMessage(errorMessage);
    }

    /**
     * Affiche le panel de sélection de niveau et initialise l'interface utilisateur avec les informations des niveaux
     * 
     * @param levelInfos
     */
    public void showSelector(List<LevelInfo> levelInfos) {
        selectorPanel.initUI(levelInfos);
        cardLayout.show(mainPanel, "SELECTOR");
        selectorPanel.requestSelectorFocus();
    }

    /**
     * Navigue vers le niveau précédent dans le panel de sélection de niveau
     */
    public void navigateSelectorLeft() {
        selectorPanel.navigateLeft();
        selectorPanel.requestSelectorFocus();
    }

    /**
     * Navigue vers le niveau suivant dans le panel de sélection de niveau
     */
    public void navigateSelectorRight() {
        selectorPanel.navigateRight();
        selectorPanel.requestSelectorFocus();
    }

    /**
     * Confirme le niveau sélectionné dans le panel de sélection de niveau
     */
    public void confirmSelectorLevel() {
        selectorPanel.selectCurrentLevel();
        selectorPanel.requestSelectorFocus();
    }
}
