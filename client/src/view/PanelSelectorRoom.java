package view;

import javax.swing.*;

import message.RequestMsg;
import message.RequestMsg.LevelInfo;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * PanelSelectorRoom - Panneau de sélection de niveau avec carrousel de cartouches NES
 */
public class PanelSelectorRoom extends JPanel {
    // Liste de tous les niveaux disponibles
    private List<RequestMsg.LevelInfo> levels;
    // Index du niveau actuellement affiché au centre
    private int currentIndex = 0;
    // Panel personnalisé qui affiche le carrousel
    private CarouselPanel carouselPanel;
    // Callback appelé lorsqu'un niveau est sélectionné
    private Consumer<LevelInfo> onLevelConfirmed;
    // Variables pour l'animation de transition (0.0 = début, 1.0 = fin)
    private float transitionProgress = 0.0f;
    private int targetIndex = 0;           // Index cible de la transition
    private Timer transitionTimer;         // Timer pour animer la transition

    /**
     * Constructeur du PanelSelectorRoom
     * 
     * @param levels
     */
    public void initUI(List<RequestMsg.LevelInfo> levels) {
        this.levels = levels;
        setLayout(new BorderLayout());
        setBackground(new Color(0, 0, 128)); // Bleu NES
        
        // Titre du jeu sélectionné avec fond noir
        JPanel titleContainer = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(new Color(150, 150, 150));
                g.drawRect(130, 10, getWidth() - 260, getHeight() - 20);
            }
        };
        titleContainer.setOpaque(false);
        titleContainer.setPreferredSize(new Dimension(1000, 70));
        titleContainer.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("SELECT LEVEL", JLabel.CENTER);
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        titleContainer.add(titleLabel, BorderLayout.CENTER);
        
        // Panel principal avec carrousel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        mainPanel.add(titleContainer, BorderLayout.NORTH);
        
        // Panel du carrousel
        carouselPanel = new CarouselPanel(titleLabel);
        mainPanel.add(carouselPanel, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
        
        setFocusable(true);
        carouselPanel.setFocusable(true);
    }

    /**
     * Méthode pour demander le focus sur le sélecteur de niveau
     */
    public void requestSelectorFocus() {
        requestFocusInWindow();
        carouselPanel.requestFocusInWindow();
    }

    /**
     * Méthode pour définir le callback lorsqu'un niveau est sélectionné
     * 
     * @param onLevelConfirmed Callback à appeler lorsque le niveau est confirmé
     */
    public void selectLevel(Consumer<LevelInfo> onLevelConfirmed) {
        this.onLevelConfirmed = onLevelConfirmed;
    }
    
    /**
     * Méthode pour naviguer vers le niveau précédent
     */
    public void navigateLeft() {
        if (currentIndex > 0 && !levels.isEmpty() && transitionProgress == 0.0f) {
            targetIndex = currentIndex - 1;
            startTransition();
        }
    }
    
    /**
     * Méthode pour naviguer vers le niveau suivant
     */
    public void navigateRight() {
        if (currentIndex < levels.size() - 1 && !levels.isEmpty() && transitionProgress == 0.0f) {
            targetIndex = currentIndex + 1;
            startTransition();
        }
    }
    
    /**
     * Méthode pour démarrer la transition entre les niveaux
     */
    private void startTransition() {
        if (transitionTimer != null && transitionTimer.isRunning()) {
            return;
        }
        
        transitionProgress = 0.0f;
        transitionTimer = new Timer(15, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                transitionProgress += 0.08f;
                if (transitionProgress >= 1.0f) {
                    transitionProgress = 0.0f;
                    currentIndex = targetIndex;
                    transitionTimer.stop();
                }
                carouselPanel.repaint();
            }
        });
        transitionTimer.start();
    }
    
    /**
     * Méthode pour sélectionner le niveau actuel
     */
    public void selectCurrentLevel() {
        if (levels == null || levels.isEmpty()) {
            return;
        }
        LevelInfo selectedLevel = levels.get(currentIndex);
        if (selectedLevel != null && onLevelConfirmed != null) {
            onLevelConfirmed.accept(selectedLevel);
        }
    }
    
    /**
     * Classe interne CarouselPanel - Affichage du carrousel de niveaux
     */
    private class CarouselPanel extends JPanel {
        private static final int CARD_WIDTH = 240;
        private static final int CARD_HEIGHT = 260;
        private static final int SPACING = 10;
        private JLabel titleLabel;  // Référence au label du titre pour le mettre à jour
        
        /**
         * Constructeur du CarouselPanel
         * 
         * @param titleLabel
         */
        public CarouselPanel(JLabel titleLabel) {
            this.titleLabel = titleLabel;
            setOpaque(false);
            setPreferredSize(new Dimension(1000, 420));
        }
        
        /**
         * Dessine le carrousel de cartouches NES
         * 
         * ALGORITHME:
         * 1. Calcule le décalage de transition (si animation en cours)
         * 2. Dessine 5 cartouches (index -2 à +2 par rapport au centre)
         * 3. Applique opacité et échelle selon la position
         * 4. Met à jour le titre avec le niveau central
         * 
         * TRANSITIONS:
         * Pendant l'animation, décale progressivement toutes les cartouches
         * pour créer l'effet de glissement fluide.
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            if (levels.isEmpty()) {
                g.setColor(Color.WHITE);
                g.setFont(new Font("Monospaced", Font.BOLD, 24));
                g.drawString("NO GAMES AVAILABLE", getWidth() / 2 - 150, getHeight() / 2);
                return;
            }
            
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int centerX = getWidth() / 2;
            int centerY = getHeight() / 2;
            
            // Mettre à jour le titre avec le niveau cible pendant la transition
            int displayIndex = transitionProgress > 0 ? targetIndex : currentIndex;
            RequestMsg.LevelInfo currentLevel = levels.get(displayIndex);
            String levelName = currentLevel.name.replace(".png", "").replace("_", " ").toUpperCase();
            if (levelName.length() > 30) {
                levelName = levelName.substring(0, 28) + "...";
            }
            titleLabel.setText(levelName);
            
            // Calculer le décalage de transition
            float transitionOffset = 0;
            if (transitionProgress > 0) {
                int direction = targetIndex > currentIndex ? 1 : -1;
                if (Math.abs(targetIndex - currentIndex) > levels.size() / 2) {
                    direction = -direction;
                }
                transitionOffset = direction * transitionProgress * (CARD_WIDTH + SPACING);
            }
            
            // Dessiner 5 cartouches
            for (int i = -2; i <= 2; i++) {
                int index = (currentIndex + i);
                if (index < 0 || index >= levels.size()){ continue; }

                RequestMsg.LevelInfo level = levels.get(index);
                
                // Position - toutes les cartouches ont la même taille
                float effectivePos = i - (transitionOffset / (CARD_WIDTH + SPACING));
                int offsetX = (int)(effectivePos * (CARD_WIDTH + SPACING));
                int scaledWidth = CARD_WIDTH;
                int scaledHeight = CARD_HEIGHT;
                
                int x = centerX + offsetX - scaledWidth / 2;
                int y = centerY - scaledHeight / 2;
                
                // Opacité
                float alpha = Math.abs(effectivePos) < 0.5 ? 1.0f : 0.6f - Math.abs(effectivePos) * 0.15f;
                alpha = Math.max(0.1f, Math.min(1.0f, alpha));
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                
                // Dessiner la cartouche
                drawNESGameCartridge(g2d, x, y, scaledWidth, scaledHeight, level.name, Math.abs(effectivePos) < 0.5);
            }
            
            // Réinitialiser la composition
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
        
        /**
         * Dessine une cartouche NES individuelle
         * 
         * COMPOSANTS:
         * - Fond blanc arrondi (corps de la cartouche)
         * - Bordure (bleue si sélectionnée, noire sinon)
         * - Zone d'image noire contenant la miniature du maze
         * - Miniature dessinée avec drawMazeMiniature()
         * 
         * STYLE:
         * Design inspiré des vraies cartouches NES avec coins arrondis.
         * 
         * @param isSelected true si cette cartouche est au centre (sélectionnée)
         */
        private void drawNESGameCartridge(Graphics2D g2d, int x, int y, int width, int height, String levelName, boolean isSelected) {
            // Fond blanc de la cartouche
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect(x, y, width, height, 8, 8);
            
            // Bordure
            if (isSelected) {
                g2d.setColor(new Color(100, 200, 255));
                g2d.setStroke(new BasicStroke(4));
            } else {
                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(2));
            }
            g2d.drawRoundRect(x, y, width, height, 8, 8);
            
            // Zone d'image avec miniature du maze - remplit presque toute la cartouche
            int imageHeight = (int)(height * 0.95);
            int imageY = y + 10;
            
            // Fond noir pour la miniature
            g2d.setColor(Color.BLACK);
            g2d.fillRoundRect(x + 10, imageY, width - 20, imageHeight, 5, 5);
            
            // Dessiner la miniature du maze
            for (LevelInfo f : levels) {
                if (f.name.equals(levelName)) {
                    Image image = f.getImage();
                    if (image != null) {
                        g2d.drawImage(image, x + 10, imageY, width - 20, imageHeight, null);
                    }
                    break;
                }
            }
            
            // Bord de l'image
            g2d.setColor(isSelected ? new Color(100, 200, 255) : new Color(100, 100, 100));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(x + 10, imageY, width - 20, imageHeight, 5, 5);
        }
    }
}