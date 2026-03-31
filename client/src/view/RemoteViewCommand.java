package view;

import javax.swing.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.Receiver;
import state.CliState;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * RemoteViewCommand - Contrôleur de vue personnalisé pour Pacman
 * 
 * RESPONSABILITÉS:
 * - Créer et gérer l'interface de la manette NES
 * - Router les inputs utilisateur (clavier/boutons) vers le Controller ou les agents
 * - Gérer la sélection de niveau avant le démarrage du jeu
 * - Maintenir le focus sur la manette pour capturer les événements
 */
public class RemoteViewCommand {
    // === ATTRIBUTS ===
    private static final Logger logger = LogManager.getLogger(RemoteViewCommand.class);

    private NESRemotePanel remotePanel;      // Panneau visuel de la manette NES
    private JFrame nesFrame;                  // Fenêtre contenant la manette
    private JFrame jFrame = new JFrame();
    private final Receiver receiver;
    
    /**
     * Constructeur de RemoteViewCommand
     * 
     * @param game
     * @param controller
     */
    public RemoteViewCommand(Receiver receiver) {
        this.receiver = receiver;
        
        // Fermer la fenêtre ViewCommand standard (on utilise une manette personnalisée)
        jFrame.setVisible(false);
        jFrame.dispose();
        
        // === CRÉATION DE L'INTERFACE GRAPHIQUE ===
        nesFrame = new JFrame("Pacman Remote Controller");
        nesFrame.setSize(800, 350);
        nesFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        nesFrame.setResizable(false);
        
        remotePanel = new NESRemotePanel();
        nesFrame.add(remotePanel);
        
        // Positionner la fenêtre en bas au centre de l'écran
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = (screenSize.width - nesFrame.getWidth()) / 2;
        int y = screenSize.height - nesFrame.getHeight() - 50;
        nesFrame.setLocation(x, y);
        
        nesFrame.setVisible(true);
                
        // Forcer le focus sur le remote panel pour capturer les événements clavier
        // SwingUtilities.invokeLater garantit que cela s'exécute après l'affichage complet
        SwingUtilities.invokeLater(() -> {
            remotePanel.requestFocusInWindow();
        });
    }

    /**
     * Méthode pour envoyer les inputs de la manette au Controller ou aux agents
     * Chaque bouton de la manette correspond à une action spécifique dans le jeu:
     * - UP/DOWN/LEFT/RIGHT: déplacements de Pacman
     * - A: Play/Run
     * - B: Step (avancer d'un tour)
     * - START: Toggle Play/Pause
     * - SELECT: Restart
     * 
     * @param button
     */
    private void send(CliState.Button button) {
        receiver.handleInput(button);
    }
    
    /**
     * Méthode pour demander le focus sur le panneau de la manette NES
     */
    public void requestRemoteFocus() {
        if (remotePanel != null) {
            logger.debug("Requesting focus for NES Remote Panel...");
            SwingUtilities.invokeLater(() -> {
                nesFrame.toFront();                      // Mettre la fenêtre au premier plan
                remotePanel.requestFocusInWindow();      // Donner le focus au panneau pour capturer les touches
            });
        }
    }
    
    /**
     * NESRemotePanel - Classe interne représentant le panneau visuel de la manette NES
     */
    protected class NESRemotePanel extends JPanel {

        // === BOUTONS DE LA MANETTE ===
        private NESButton upButton;       // Flèche haut du D-Pad
        private NESButton downButton;     // Flèche bas du D-Pad
        private NESButton leftButton;     // Flèche gauche du D-Pad
        private NESButton rightButton;    // Flèche droite du D-Pad
        private NESButton startButton;    // Bouton START (Pause)
        private NESButton selectButton;   // Bouton SELECT (Restart)
        private NESButton aButton;        // Bouton A rouge (Play/Select niveau)
        private NESButton bButton;        // Bouton B rouge (Step)
        
        /**
         * Constructeur du NESRemotePanel
         */
        public NESRemotePanel() {
            setLayout(null);  // Layout absolu pour positionner les boutons précisément
            setBackground(new Color(169, 169, 169));  // Gris pour ressembler à une vraie manette NES
            setFocusable(true);  // IMPORTANT: permet de capturer les événements clavier
            
            // === CRÉATION DU D-PAD (CROIX DIRECTIONNELLE) ===
            upButton = new NESButton("↑");
            downButton = new NESButton("↓");
            leftButton = new NESButton("←");
            rightButton = new NESButton("→");
            
            // Positionnement en forme de croix
            upButton.setBounds(120, 90, 60, 60);
            downButton.setBounds(120, 210, 60, 60);
            leftButton.setBounds(60, 150, 60, 60);
            rightButton.setBounds(180, 150, 60, 60);
            
            // === CRÉATION DES BOUTONS START ET SELECT ===
            selectButton = new NESButton("SELECT", new Color(40, 40, 40));
            startButton = new NESButton("START", new Color(40, 40, 40));
            
            selectButton.setBounds(310, 190, 90, 35);
            startButton.setBounds(410, 190, 90, 35);
            
            // === CRÉATION DES BOUTONS A ET B (ROUGES COMME SUR UNE VRAIE NES) ===
            bButton = new NESButton("B", new Color(200, 30, 30));
            aButton = new NESButton("A", new Color(200, 30, 30));
            
            bButton.setBounds(580, 150, 70, 70);
            aButton.setBounds(670, 120, 70, 70);
            
            // Ajouter tous les boutons au panneau
            add(upButton);
            add(downButton);
            add(leftButton);
            add(rightButton);
            add(selectButton);
            add(startButton);
            add(aButton);
            add(bButton);
            
            // Actions clavier
            
            // === CONFIGURATION DES ACTIONS ===
            setupKeyboardActions();  // Associer les touches du clavier aux actions
            setupButtonActions();    // Associer les clics de boutons aux actions
            
            // Demander le focus pour recevoir les événements clavier
            requestFocusInWindow();
        }
        
        /**
         * Configure les actions du clavier pour contrôler le jeu
         */
        private void setupKeyboardActions() {
            addKeyListener(new java.awt.event.KeyAdapter() {
                @Override
                public void keyPressed(java.awt.event.KeyEvent evt) {                    
                    // === MODE JEU NORMAL ===
                    // Transmission des inputs au Controller ou directement aux agents
                    switch (evt.getKeyCode()) {
                        case KeyEvent.VK_Z:
                            send(CliState.Button.UP);
                            break;
                        case KeyEvent.VK_S:
                            send(CliState.Button.DOWN);
                            break;
                        case KeyEvent.VK_Q:
                            send(CliState.Button.LEFT);
                            break;
                        case KeyEvent.VK_D:
                            send(CliState.Button.RIGHT);
                            break;
                        case KeyEvent.VK_ENTER:
                            send(CliState.Button.A);
                            break;
                        case KeyEvent.VK_SPACE:
                            send(CliState.Button.START);
                            break;
                        case KeyEvent.VK_ESCAPE:
                            send(CliState.Button.SELECT);
                            break;
                    }
                }
            });
        }


        /**
         * Configure les actions des boutons de la manette pour contrôler le jeu
         * Chaque bouton envoie une commande spécifique au Controller ou aux agents
         * - UP/DOWN/LEFT/RIGHT: déplacements de Pacman
         * - A: Play/Run
         * - B: Step (avancer d'un tour)
         * - START: Toggle Play/Pause
         * - SELECT: Restart
         * Les boutons LEFT et RIGHT ont une double fonction selon le mode:
         * - En mode sélection de niveau: LEFT = précédent, RIGHT = suivant
         * - En mode jeu: LEFT = gauche, RIGHT = droite
         */
        private void setupButtonActions() {
            // === BOUTONS D-PAD ===
            // UP et DOWN: seulement actifs en mode jeu
            upButton.addActionListener(e -> {
                send(CliState.Button.UP);
                requestFocusInWindow();  // Garder le focus pour les prochains inputs
            });
            downButton.addActionListener(e -> {
                send(CliState.Button.DOWN);
                requestFocusInWindow();
            });
            
            // LEFT et RIGHT: double fonction selon le mode
            leftButton.addActionListener(e -> {
                send(CliState.Button.LEFT);
                requestFocusInWindow();
            });
            rightButton.addActionListener(e -> {
                send(CliState.Button.RIGHT);
                requestFocusInWindow();
            });
            
            // === BOUTON START ===
            startButton.addActionListener(e -> {
                send(CliState.Button.START);
                requestFocusInWindow();
            });
            
            // === BOUTON SELECT ===
            selectButton.addActionListener(e -> {
                send(CliState.Button.SELECT);
                requestFocusInWindow();
            });
            
            // === BOUTON A ===
            aButton.addActionListener(e -> {
                send(CliState.Button.A);
                requestFocusInWindow();
            });
            
            // === BOUTON B ===
            bButton.addActionListener(e -> {
                send(CliState.Button.B);
                requestFocusInWindow();
            });
        }
        
        /**
         * Méthode de dessin personnalisée pour rendre la manette NES avec un style rétro
         * 
         * @param g 
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            // Activation de l'antialiasing pour un rendu plus lisse
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Dessiner le corps de la manette avec gradient pour effet 3D
            // Gradient du gris clair (haut) au gris foncé (bas)
            GradientPaint gradient = new GradientPaint(0, 0, new Color(200, 200, 200), 
                                                       0, getHeight(), new Color(140, 140, 140));
            g2d.setPaint(gradient);
            
            // Rectangle arrondi pour le boîtier
            RoundRectangle2D manette = new RoundRectangle2D.Double(10, 10, getWidth() - 20, getHeight() - 20, 40, 40);
            g2d.fill(manette);
            
            // Bordure sombre pour l'effet de profondeur
            g2d.setColor(new Color(100, 100, 100));
            g2d.setStroke(new BasicStroke(4));
            g2d.draw(manette);
            
            // Texte "PACMAN" pour identifier la manette
            g2d.setColor(new Color(60, 60, 60));
            g2d.setFont(new Font("Arial", Font.BOLD, 32));
            g2d.drawString("PACMAN", 330, 120);
        }
    }
    
    /**
     * Classe interne représentant un bouton personnalisé style NES
     */
    private class NESButton extends JButton {
        private Color baseColor;        // Couleur de base du bouton
        private boolean isHovered = false;      // État du survol souris
        private boolean isBeingPressed = false;  // État d'appui sur le bouton
        
        /**
         * Constructeur par défaut avec couleur gris foncé
         * 
         * @param text
         */
        public NESButton(String text) {
            this(text, new Color(60, 60, 60));
        }
        
        /**
         * Constructeur avec couleur personnalisée
         * 
         * @param text
         * @param color
         */
        public NESButton(String text, Color color) {
            super(text);
            this.baseColor = color;
            setBackground(color);
            setForeground(Color.WHITE);
            setFocusPainted(false);  // Pas de bordure de focus
            setFont(new Font("Arial", Font.BOLD, 12));
            
            // Configuration spéciale pour les boutons circulaires A et B
            // On désactive le rendu par défaut pour le remplacer par un rendu personnalisé
            if (text.equals("A") || text.equals("B")) {
                setBorderPainted(false);
                setContentAreaFilled(false);
                setOpaque(false);
            } else {
                // Les autres boutons gardent le rendu standard avec bordure
                setBorderPainted(true);
            }
            
            // === GESTION DES INTERACTIONS SOURIS ===
            // MouseAdapter permet de gérer les événements hover et press
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        if (getText().equals("A") || getText().equals("B")) {
                            // Pour A et B: marquer le hover et redessiner
                            isHovered = true;
                            repaint();
                        } else {
                            // Pour les autres: éclaircir le fond
                            setBackground(baseColor.brighter());
                        }
                    }
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    if (getText().equals("A") || getText().equals("B")) {
                        // Réinitialiser les états pour A et B
                        isHovered = false;
                        isBeingPressed = false;
                        repaint();
                    } else {
                        // Restaurer la couleur de base pour les autres
                        setBackground(baseColor);
                    }
                }
                
                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        if (getText().equals("A") || getText().equals("B")) {
                            // Marquer l'appui pour A et B
                            isBeingPressed = true;
                            repaint();
                        } else {
                            // Assombrir le fond pour les autres
                            setBackground(baseColor.darker());
                        }
                    }
                }
                
                @Override
                public void mouseReleased(MouseEvent e) {
                    if (isEnabled()) {
                        if (getText().equals("A") || getText().equals("B")) {
                            // Fin de l'appui pour A et B
                            isBeingPressed = false;
                            repaint();
                        } else {
                            // Restaurer la couleur selon l'état de hover
                            setBackground(isHovered ? baseColor.brighter() : baseColor);
                        }
                    }
                }
            });
        }
        
        /**
         * Dessine le bouton avec un rendu personnalisé pour les boutons A et B (cercles rouges) et un rendu standard pour les autres
         * 
         * @param g
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g;
            // Antialiasing pour des cercles lisses
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Rendu spécial pour les boutons circulaires A et B
            if (getText().equals("A") || getText().equals("B")) {
                // === DÉTERMINATION DE LA COULEUR SELON L'ÉTAT ===
                Color buttonColor = baseColor;
                if (!isEnabled()) {
                    // Bouton désactivé: très sombre
                    buttonColor = baseColor.darker().darker();
                } else if (isBeingPressed) {
                    // Bouton en cours d'appui: sombre
                    buttonColor = baseColor.darker();
                } else if (isHovered) {
                    // Survol souris: clair
                    buttonColor = baseColor.brighter();
                }
                
                // === DESSIN DU CERCLE ===
                // Remplir le cercle avec la couleur déterminée
                g2d.setColor(buttonColor);
                g2d.fillOval(5, 5, getWidth() - 10, getHeight() - 10);
                
                // === DESSIN DE LA BORDURE ===
                // Bordure très sombre pour faire ressortir le bouton
                g2d.setColor(buttonColor.darker().darker());
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(5, 5, getWidth() - 10, getHeight() - 10);
                
                // === DESSIN DU TEXTE CENTRÉ ===
                // Calcul de la position pour centrer le texte dans le cercle
                g2d.setColor(getForeground());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 2;
                g2d.drawString(getText(), x, y);
            } else {
                // Pour les autres boutons: rendu standard de JButton
                super.paintComponent(g);
            }
        }
    }
}
