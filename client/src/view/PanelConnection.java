package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.border.Border;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * PanelConnection - Vue pour la connexion du client au serveur, permettant à l'utilisateur de saisir son pseudo et mot de passe, et de se connecter.
 */
public class PanelConnection extends JPanel {

    /**
     * Classe interne représentant les informations d'identification de l'utilisateur.
     */
    public static class Credentials {
        private final String pseudo;
        private final String password;

        /**
         * Constructeur de Credentials
         * 
         * @param pseudo
         * @param password
         */
        public Credentials(String pseudo, String password) {
            this.pseudo = pseudo;
            this.password = password;
        }

        /**
         * Getters pour les informations d'identification
         * 
         * @return
         */
        public String getPseudo() {
            return pseudo;
        }

        /**
         * Getter du mot de passe
         * 
         * @return
         */
        public String getPassword() {
            return password;
        }
    }

    private JTextField pseudoField;
    private JPasswordField passwordField;
    private JButton connectButton;
    private JLabel modeLabel;
    private JLabel errorLabel;
    private Consumer<Credentials> onConnect;
    private Runnable onRequestRemoteFocus;
    private int selectedIndex = 0;
    private boolean editMode = false;

    private static final Color COLOR_SELECTED = new Color(100, 200, 255);
    private static final Color COLOR_NORMAL_BORDER = new Color(120, 120, 120);
    private static final Color COLOR_EDIT = new Color(255, 255, 255);
    private static final int BORDER_THICKNESS = 3;
    private static final int CONTROL_WIDTH = 360;
    private static final int FIELD_HEIGHT = 38;
    private static final int BUTTON_HEIGHT = 44;
    private static final int MODE_LABEL_HEIGHT = 24;
    private static final int ERROR_LABEL_HEIGHT = 28;
    private static final int FORM_WIDTH = 500;
    private static final int FORM_HEIGHT = 260;

    /**
     * Constructeur de PanelConnection
     */
    public PanelConnection() {
        initUI();
    }

    /**
     * Initialise l'interface utilisateur
     */
    private void initUI() {
        // Configuration du layout et des couleurs de base
        setLayout(new BorderLayout());
        setBackground(new Color(0, 0, 128));

        // Création du titre
        JPanel titleContainer = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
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

        // Titre centré avec une bordure
        JLabel titleLabel = new JLabel("CONNECTION", JLabel.CENTER);
        titleLabel.setFont(new Font("Monospaced", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        titleContainer.add(titleLabel, BorderLayout.CENTER);

        // Création du formulaire de connexion
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setOpaque(false);

        // Formulaire centré avec une bordure
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.BLACK);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(150, 150, 150), 2),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));
        Dimension formSize = new Dimension(FORM_WIDTH, FORM_HEIGHT);
        formPanel.setPreferredSize(formSize);
        formPanel.setMinimumSize(formSize);
        formPanel.setMaximumSize(formSize);

        // Configuration des contraintes pour le placement des éléments du formulaire
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(8, 8, 8, 8);

        // Espace vertical en haut du formulaire
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        formPanel.add(Box.createVerticalStrut(1), gbc);

        // Création des labels et champs de saisie pour le pseudo et le mot de passe, ainsi que du bouton de connexion
        JLabel pseudoLabel = new JLabel("Pseudo");
        pseudoLabel.setFont(new Font("Monospaced", Font.BOLD, 20));
        pseudoLabel.setForeground(Color.WHITE);

        pseudoField = new JTextField();
        pseudoField.setFont(new Font("Monospaced", Font.PLAIN, 18));
        pseudoField.setBackground(Color.WHITE);
        pseudoField.setForeground(Color.BLACK);
        pseudoField.setCaretColor(Color.BLACK);
        Dimension fieldSize = new Dimension(CONTROL_WIDTH, FIELD_HEIGHT);
        pseudoField.setPreferredSize(fieldSize);
        pseudoField.setMinimumSize(fieldSize);
        pseudoField.setMaximumSize(fieldSize);

        JLabel passwordLabel = new JLabel("Mot de passe");
        passwordLabel.setFont(new Font("Monospaced", Font.BOLD, 20));
        passwordLabel.setForeground(Color.WHITE);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Monospaced", Font.PLAIN, 18));
        passwordField.setBackground(Color.WHITE);
        passwordField.setForeground(Color.BLACK);
        passwordField.setCaretColor(Color.BLACK);
        passwordField.setPreferredSize(fieldSize);
        passwordField.setMinimumSize(fieldSize);
        passwordField.setMaximumSize(fieldSize);

        connectButton = new JButton("Connexion");
        connectButton.setFont(new Font("Monospaced", Font.BOLD, 20));
        connectButton.setBackground(new Color(100, 200, 255));
        connectButton.setForeground(Color.BLACK);
        connectButton.setFocusPainted(false);
        Dimension buttonSize = new Dimension(CONTROL_WIDTH, BUTTON_HEIGHT);
        connectButton.setPreferredSize(buttonSize);
        connectButton.setMinimumSize(buttonSize);
        connectButton.setMaximumSize(buttonSize);
        connectButton.setBorder(createStateBorder(COLOR_NORMAL_BORDER));

        gbc.gridy = 1;
        gbc.weighty = 0.0;
        formPanel.add(pseudoLabel, gbc);

        gbc.gridy = 2;
        formPanel.add(pseudoField, gbc);

        gbc.gridy = 3;
        formPanel.add(passwordLabel, gbc);

        gbc.gridy = 4;
        formPanel.add(passwordField, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(16, 8, 0, 8);
        formPanel.add(connectButton, gbc);

        // Label d'instructions pour la navigation et la saisie
        modeLabel = new JLabel("Navigation: fleches | A/START: saisir", JLabel.CENTER);
        modeLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        modeLabel.setForeground(Color.WHITE);
        Dimension modeLabelSize = new Dimension(CONTROL_WIDTH, MODE_LABEL_HEIGHT);
        modeLabel.setPreferredSize(modeLabelSize);
        modeLabel.setMinimumSize(modeLabelSize);
        modeLabel.setMaximumSize(modeLabelSize);

        gbc.gridy = 6;
        gbc.insets = new Insets(14, 8, 0, 8);
        formPanel.add(modeLabel, gbc);

        gbc.gridy = 7;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(8, 8, 8, 8);
        formPanel.add(Box.createVerticalStrut(1), gbc);

        formContainer.add(formPanel);

        errorLabel = new JLabel("", JLabel.CENTER);
        errorLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        errorLabel.setForeground(new Color(255, 90, 90));
        Dimension errorSize = new Dimension(FORM_WIDTH, ERROR_LABEL_HEIGHT);
        errorLabel.setPreferredSize(errorSize);
        errorLabel.setMinimumSize(errorSize);
        errorLabel.setMaximumSize(errorSize);

        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.setOpaque(false);
        centerContainer.add(errorLabel, BorderLayout.NORTH);
        centerContainer.add(formContainer, BorderLayout.CENTER);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        mainPanel.add(titleContainer, BorderLayout.NORTH);
        mainPanel.add(centerContainer, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        connectButton.addActionListener(e -> triggerConnectAndReturnRemoteFocus());
        pseudoField.addActionListener(e -> submitConnection());
        passwordField.addActionListener(e -> submitConnection());

        pseudoField.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                activateFieldByMouse(0);
            }
        });
        passwordField.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                activateFieldByMouse(1);
            }
        });
        connectButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                selectedIndex = 2;
                editMode = false;
                updateVisualState();
            }
        });

        updateVisualState();
    }

    /**
     * Déclenche la connexion en utilisant les informations d'identification saisies.
     */
    private void triggerConnect() {
        if (onConnect == null) {
            return;
        }
        clearErrorMessage();
        String pseudo = pseudoField.getText() == null ? "" : pseudoField.getText().trim();
        String password = new String(passwordField.getPassword());
        onConnect.accept(new Credentials(pseudo, password));
    }

    /**
     * Déclenche la connexion et retourne le focus à distance.
     */
    private void triggerConnectAndReturnRemoteFocus() {
        selectedIndex = 2;
        editMode = false;
        updateVisualState();
        triggerConnect();
        requestRemoteFocus();
    }

    /**
     * Setter pour la fonction de connexion, qui sera appelée avec les informations d'identification lorsque l'utilisateur soumettra le formulaire.
     * 
     * @param onConnect
     */
    public void setOnConnect(Consumer<Credentials> onConnect) {
        this.onConnect = onConnect;
    }

    /**
     * Setter pour la fonction de demande de focus à distance, qui sera appelée pour redonner le focus à l'interface de connexion après une action (comme la soumission du formulaire).
     * 
     * @param onRequestRemoteFocus
     */
    public void setOnRequestRemoteFocus(Runnable onRequestRemoteFocus) {
        this.onRequestRemoteFocus = onRequestRemoteFocus;
    }

    /**
     * Demande que le focus soit mis sur le formulaire de connexion, en activant le champ de pseudo.
     */
    public void requestConnectionFocus() {
        selectedIndex = 0;
        editMode = false;
        updateVisualState();
    }

    /**
     * Déplace le focus vers l'élément suivant du formulaire.
     */
    public void focusNext() {
        if (editMode) {
            return;
        }
        selectedIndex = (selectedIndex + 1) % 3;
        applyFocus();
    }

    /**
     * Déplace le focus vers l'élément précédent du formulaire.
     */
    public void focusPrevious() {
        if (editMode) {
            return;
        }
        selectedIndex = (selectedIndex + 2) % 3;
        applyFocus();
    }

    /**
     * Soumet le formulaire de connexion.
     */
    public void submitConnection() {
        if (selectedIndex == 2) {
            triggerConnect();
            requestRemoteFocus();
            return;
        }
        boolean wasEditMode = editMode;
        editMode = !editMode;
        applyFocus();
        if (wasEditMode && !editMode) {
            requestRemoteFocus();
        }
    }

    /**
     * Applique les changements visuels en fonction de l'index sélectionné et du mode d'édition, en mettant à jour les bordures, l'état d'édition des champs et le label d'instructions.
     */
    private void applyFocus() {
        updateVisualState();

        if (selectedIndex == 0) {
            if (editMode) {
                focusConnectionWindow();
                pseudoField.requestFocusInWindow();
                pseudoField.selectAll();
            }
            return;
        }
        if (selectedIndex == 1) {
            if (editMode) {
                focusConnectionWindow();
                passwordField.requestFocusInWindow();
                passwordField.selectAll();
            }
            return;
        }
        connectButton.requestFocusInWindow();
    }

    /**
     * Met à jour l'état visuel des composants en fonction de l'index sélectionné et du mode d'édition.
     */
    private void updateVisualState() {
        Border normalBorder = createStateBorder(COLOR_NORMAL_BORDER);
        Border selectedBorder = createStateBorder(COLOR_SELECTED);
        Border editBorder = createStateBorder(COLOR_EDIT);

        pseudoField.setBorder(selectedIndex == 0 ? (editMode ? editBorder : selectedBorder) : normalBorder);
        passwordField.setBorder(selectedIndex == 1 ? (editMode ? editBorder : selectedBorder) : normalBorder);
        connectButton.setBorder(selectedIndex == 2 ? selectedBorder : normalBorder);

        pseudoField.setEditable(selectedIndex == 0 && editMode);
        passwordField.setEditable(selectedIndex == 1 && editMode);

        if (selectedIndex == 2) {
            modeLabel.setText("Navigation: fleches | A/START: connecter ");
        } else if (editMode) {
            modeLabel.setText("Mode saisie: tapez, puis A/START sortir");
        } else {
            modeLabel.setText("Navigation: fleches | A/START: saisir   ");
        }
    }

    /**
     * Demande que le focus soit mis sur la fenêtre de connexion, en la mettant au premier plan et en lui donnant le focus.
     */
    private void focusConnectionWindow() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.toFront();
            window.requestFocus();
        }
    }

    /**
     * Demande que le focus soit mis sur un composant distant, en appelant la fonction correspondante si elle est définie.
     */
    private void requestRemoteFocus() {
        if (onRequestRemoteFocus != null) {
            onRequestRemoteFocus.run();
        }
    }

    /**
     * Crée une bordure pour les composants en fonction de l'état (normal, sélectionné, édition).
     * 
     * @param color
     * @return
     */
    private Border createStateBorder(Color color) {
        return BorderFactory.createLineBorder(color, BORDER_THICKNESS);
    }

    /**
     * Active le champ correspondant à l'index donné en mode édition, en mettant à jour l'état et les visuels.
     * 
     * @param fieldIndex
     */
    private void activateFieldByMouse(int fieldIndex) {
        selectedIndex = fieldIndex;
        editMode = true;
        applyFocus();
    }

    /**
     * Setter pour le message d'erreur, qui affiche un message d'erreur dans l'interface si la connexion échoue ou si les informations d'identification sont invalides.
     * 
     * @param errorMessage
     */
    public void setErrorMessage(String errorMessage) {
        if (errorMessage == null || errorMessage.isBlank()) {
            errorLabel.setText(" ");
            return;
        }
        errorLabel.setText(errorMessage);
    }

    /**
     * Efface le message d'erreur affiché dans l'interface.
     */
    public void clearErrorMessage() {
        errorLabel.setText(" ");
    }
}