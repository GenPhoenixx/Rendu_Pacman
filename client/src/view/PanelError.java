package view;

import java.awt.*;
import javax.swing.*;

/**
 * PanelError - Panneau d'affichage d'erreur (connexion perdue, serveur inaccessible, etc.)
 *
 * Peut être utilisé de deux façons :
 *  - Intégré dans le CardLayout de ViewPacmanGame (via showError)
 *  - En fenêtre autonome avant que la vue principale soit créée (via showStandaloneError)
 */
public class PanelError extends JPanel {

    private final JLabel titleLabel;
    private final JLabel detailLabel;

    /**
     * Constructeur du PanelError
     */
    public PanelError() {
        setLayout(new BorderLayout());
        setBackground(Color.BLACK);

        // --- Section haute : icône d'erreur ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.BLACK);
        topPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 10, 0));

        JLabel iconLabel = new JLabel("[ ! ]", JLabel.CENTER);
        iconLabel.setFont(new Font("Monospaced", Font.BOLD, 64));
        iconLabel.setForeground(new Color(255, 140, 0));
        topPanel.add(iconLabel, BorderLayout.CENTER);

        // --- Section centrale : titre + détail ---
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.BLACK);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 30));

        titleLabel = new JLabel("Erreur", JLabel.CENTER);
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 36));
        titleLabel.setForeground(new Color(220, 60, 60));

        detailLabel = new JLabel("", JLabel.CENTER);
        detailLabel.setFont(new Font("Monospaced", Font.PLAIN, 18));
        detailLabel.setForeground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 10, 20, 10);
        centerPanel.add(titleLabel, gbc);
        gbc.gridy = 1;
        centerPanel.add(detailLabel, gbc);

        // --- Section basse : indication de fermeture ---
        JLabel hintLabel = new JLabel("Fermez la fenetre pour quitter.", JLabel.CENTER);
        hintLabel.setFont(new Font("Monospaced", Font.ITALIC, 14));
        hintLabel.setForeground(new Color(100, 100, 100));
        hintLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(hintLabel, BorderLayout.SOUTH);
    }

    /**
     * Met à jour le titre et le message de détail affichés par le panel.
     *
     * @param title  Titre court de l'erreur (ex: "Connexion perdue")
     * @param detail Message explicatif (ex: l'adresse du serveur, le message d'exception)
     */
    public void setError(String title, String detail) {
        titleLabel.setText(title);
        detailLabel.setText(detail != null ? detail : "");
    }

    /**
     * Affiche une fenêtre d'erreur autonome (sans ViewPacmanGame).
     * Utilisé quand la connexion échoue avant même que la vue principale soit créée.
     *
     * @param title  Titre court de l'erreur
     * @param detail Message explicatif
     */
    public static void showStandaloneError(String title, String detail) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Pacman - Erreur");
            frame.setSize(700, 420);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            frame.setLocation(
                (screenSize.width  - frame.getWidth())  / 2,
                (screenSize.height - frame.getHeight()) / 2
            );

            PanelError panel = new PanelError();
            panel.setError(title, detail);
            frame.add(panel);
            frame.setVisible(true);
        });
    }
}
