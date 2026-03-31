package view;

import utils.Maze;
import utils.PositionAgent;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import javax.swing.JPanel;

/**
 * Classe PanelPacmanGame - Panneau de visualisation du jeu Pacman
 */
public class PanelPacmanGame extends JPanel {

	protected static final long serialVersionUID = 1L;

	protected Color wallColor = Color.BLUE;
	protected Color wallColor2 = Color.CYAN;

	protected double sizePacman = 1.1;
	protected Color pacmansColor = Color.yellow;

	protected Color ghostsColor = Color.white;
	protected Color ghostScarredColor = Color.pink;

	protected double sizeFood = 0.3;
	protected Color colorFood = Color.white;

	protected double sizeCapsule = 0.7;
	protected Color colorCapsule = Color.red;

	protected Maze m;

	protected ArrayList<PositionAgent> pacmans_pos;
	protected ArrayList<PositionAgent> ghosts_pos;

	protected boolean ghostsScarred;
	
	protected static int sa = 0;
	protected static int fa = 0;
	
	// État de fin de jeu
	protected String gameEndType = null; // "VICTORY", "DEFEAT", "TIMEOUT", ou null si jeu en cours
	protected int gameEndScore = 0;      // Score final du joueur
	
	// Message temporaire (ex: compte a rebours de debut)
	protected String countdownText = null;

	/**
	 * Constructeur de PanelPacmanGame
	 */
	public PanelPacmanGame() {
		this.m = null;
		pacmans_pos = new ArrayList<>();
		ghosts_pos = new ArrayList<>();
		ghostsScarred = false;
	}

	/**
	 * Méthode de dessin du panneau de jeu, appelée automatiquement par Swing lors du rafraîchissement de l'affichage
	 * 
	 * @param g
	 */
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		int dx = getSize().width;
		int dy = getSize().height;
		g.setColor(Color.black);
		g.fillRect(0, 0, dx, dy);

		if (m == null) {
			return;
		}

		int sx = m.getSizeX();
		int sy = m.getSizeY();
		double stepx = dx / (double) sx;
		double stepy = dy / (double) sy;
		double posx = 0;

		for (int x = 0; x < sx; x++) {
			double posy = 0;
			for (int y = 0; y < sy; y++) {
				if (m.isWall(x, y)) {
					g.setColor(wallColor2);
					g.fillRect((int) posx, (int) posy, (int) (stepx + 1),
							(int) (stepy + 1));
					g.setColor(wallColor);
					double nsx = stepx * 0.5;
					double nsy = stepy * 0.5;
					double npx = (stepx - nsx) / 2.0;
					double npy = (stepy - nsy) / 2.0;
					g.fillRect((int) (npx + posx), (int) (npy + posy),
							(int) (nsx), (int) nsy);
				}
				if (m.isFood(x, y)) {
					g.setColor(colorFood);
					double nsx = stepx * sizeFood;
					double nsy = stepy * sizeFood;
					double npx = (stepx - nsx) / 2.0;
					double npy = (stepy - nsy) / 2.0;
					g.fillOval((int) (npx + posx), (int) (npy + posy),
							(int) (nsx), (int) nsy);
				}
				if (m.isCapsule(x, y)) {
					g.setColor(colorCapsule);
					double nsx = stepx * sizeCapsule;
					double nsy = stepy * sizeCapsule;
					double npx = (stepx - nsx) / 2.0;
					double npy = (stepy - nsy) / 2.0;
					g.fillOval((int) (npx + posx), (int) (npy + posy),
							(int) (nsx), (int) nsy);
				}
				posy += stepy;
			}
			posx += stepx;
		}

		for (int i = 0; i < pacmans_pos.size(); i++) {
			PositionAgent pos = pacmans_pos.get(i);
			drawPacmans(g, pos.getX(), pos.getY(), pos.getDir(), pacmansColor);
		}

		for (int i = 0; i < ghosts_pos.size(); i++) {
			PositionAgent pos = ghosts_pos.get(i);
			if (ghostsScarred) {
				drawGhosts(g, pos.getX(), pos.getY(), ghostScarredColor);
			} else {
				drawGhosts(g, pos.getX(), pos.getY(), ghostsColor);
			}
		}
		
		// Dessiner le compte a rebours par-dessus tout si necessaire
		if (countdownText != null && !countdownText.isEmpty()) {
			drawMsg(g, countdownText);
		} else {
			// Dessiner l'écran de fin de jeu par-dessus tout si nécessaire
			drawGameEnd(g);
		}
	}

	/**
	 * Méthode de dessin des Pacmans sur le panneau de jeu
	 * 
	 * @param g
	 * @param px
	 * @param py
	 * @param pacmanDirection
	 * @param color
	 */
	void drawPacmans(Graphics g, int px, int py, Maze.Direction pacmanDirection,
			Color color) {

		// si pacman est en vie
		if((px != -1) || (py != -1)){
		
			int dx = getSize().width;
			int dy = getSize().height;
	
			int sx = m.getSizeX();
			int sy = m.getSizeY();
			double stepx = dx / (double) sx;
			double stepy = dy / (double) sy;
	
			double posx = px * stepx;
			double posy = py * stepy;
	
			g.setColor(color);
			double nsx = stepx * sizePacman;
			double nsy = stepy * sizePacman;
			double npx = (stepx - nsx) / 2.0;
			double npy = (stepy - nsy) / 2.0;
			
	
			if (pacmanDirection == Maze.Direction.NORTH) {
				sa = 70;
				fa = -320;
			}
			if (pacmanDirection == Maze.Direction.SOUTH) {
				sa = 250;
				fa = -320;
			}
			if (pacmanDirection == Maze.Direction.EAST) {
				sa = 340;
				fa = -320;
			}
			if (pacmanDirection == Maze.Direction.WEST) {
				sa = 160;
				fa = -320;
			}
			if(pacmanDirection == Maze.Direction.STOP){
				sa = 0;
				fa = 360;
			}
			
	
			g.fillArc((int) (npx + posx), (int) (npy + posy), (int) (nsx),
					(int) nsy, sa, fa);
		}

	}

	/**
	 * Méthode de dessin des fantômes sur le panneau de jeu
	 * 
	 * @param g
	 * @param px
	 * @param py
	 * @param color
	 */
	void drawGhosts(Graphics g, int px, int py, Color color) {

		if((px != -1) || (py != -1)){
			int dx = getSize().width;
			int dy = getSize().height;
	
			int sx = m.getSizeX();
			int sy = m.getSizeY();
			double stepx = dx / (double) sx;
			double stepy = dy / (double) sy;
	
			double posx = px * stepx;
			double posy = py * stepy;
	
			g.setColor(color);
	
			double nsx = stepx * sizePacman;
			double nsy = stepy * sizePacman;
			double npx = (stepx - nsx) / 2.0;
			double npy = (stepy - nsy) / 2.0;
	
			g.fillArc((int) (posx + npx), (int) (npy + posy), (int) (nsx),
					(int) (nsy), 0, 180);
			g.fillRect((int) (posx + npx), (int) (npy + posy + nsy / 2.0 - 1),
					(int) (nsx), (int) (nsy * 0.666));
			g.setColor(Color.BLACK);
			g.fillOval((int) (posx + npx + nsx / 5.0),
					(int) (npy + posy + nsy / 3.0), 4, 4);
			g.fillOval((int) (posx + npx + 3 * nsx / 5.0),
					(int) (npy + posy + nsy / 3.0), 4, 4);
	
			g.setColor(Color.black);
		}

	}

	/**
	 * Méthode de dessin de l'écran de déconnexion
	 */
	void drawDisconected() {
		drawMsg(getGraphics(), "CONNEXION PERDUE");
	}

	/**
	 * Méthode de dessin d'un message temporaire (ex: compte à rebours)
	 * 
	 * @param g
	 * @param msg
	 */
	void drawMsg(Graphics g, String msg) {
		int width = getSize().width;
		int height = getSize().height;

		// Fond semi-transparent
		g.setColor(new Color(0, 0, 0, 200));
		g.fillRect(0, 0, width, height);

		// Configuration selon le type de fin
		Color color = Color.WHITE;

		// Dessiner le texte principal
		g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 72));
		g.setColor(color);
		java.awt.FontMetrics fm = g.getFontMetrics();
		int TextWidth = fm.stringWidth(msg);
		int TextX = (width - TextWidth) / 2;
		int TextY = height / 2;
		
		// Ombre du texte principal
		g.setColor(Color.BLACK);
		g.drawString(msg, TextX + 3, TextY + 3);
		g.setColor(color);
		g.drawString(msg, TextX, TextY);
		
	}
	
	/**
	 * Méthode de dessin de l'écran de fin de jeu (victoire, défaite, timeout)
	 * 
	 * @param g
	 */
	void drawGameEnd(Graphics g) {
		if(gameEndType == null) return; // Jeu en cours, rien à afficher
		
		int width = getSize().width;
		int height = getSize().height;
		
		// Fond semi-transparent
		g.setColor(new Color(0, 0, 0, 200));
		g.fillRect(0, 0, width, height);
		
		// Configuration selon le type de fin
		String mainText = "";
		String subText = "";
		Color mainColor = Color.WHITE;
		
		switch(gameEndType) {
			case "VICTORY":
				mainText = "VICTOIRE !";
				subText = "Toute la nourriture a été mangée!";
				mainColor = Color.GREEN;
				break;
			case "DEFEAT":
				mainText = "DÉFAITE !";
				subText = "Tous les Pacmans ont été mangés...";
				mainColor = Color.RED;
				break;
			case "TIMEOUT":
				mainText = "TEMPS ÉCOULÉ !";
				subText = "Le temps maximum a été atteint";
				mainColor = Color.ORANGE;
				break;
			default:
				mainText = "GAME OVER";
				subText = "";
				break;
		}
		
		// Dessiner le texte principal
		g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 72));
		g.setColor(mainColor);
		java.awt.FontMetrics fm = g.getFontMetrics();
		int mainTextWidth = fm.stringWidth(mainText);
		int mainTextX = (width - mainTextWidth) / 2;
		int mainTextY = height / 2 - 50;
		
		// Ombre du texte principal
		g.setColor(Color.BLACK);
		g.drawString(mainText, mainTextX + 3, mainTextY + 3);
		g.setColor(mainColor);
		g.drawString(mainText, mainTextX, mainTextY);
		
		// Dessiner le sous-texte
		if(!subText.isEmpty()) {
			g.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 24));
			g.setColor(Color.WHITE);
			fm = g.getFontMetrics();
			int subTextWidth = fm.stringWidth(subText);
			int subTextX = (width - subTextWidth) / 2;
			int subTextY = mainTextY + 60;
			
			g.drawString(subText, subTextX, subTextY);
		}

		// Dessiner le score final
		String scoreText = "Score : " + gameEndScore;
		g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 32));
		g.setColor(Color.YELLOW);
		fm = g.getFontMetrics();
		int scoreTextWidth = fm.stringWidth(scoreText);
		int scoreTextX = (width - scoreTextWidth) / 2;
		int scoreTextY = mainTextY + 110;
		g.setColor(Color.BLACK);
		g.drawString(scoreText, scoreTextX + 2, scoreTextY + 2);
		g.setColor(Color.YELLOW);
		g.drawString(scoreText, scoreTextX, scoreTextY);
	}

	/**
	 * Getter de la Maze actuellement affichée dans le panneau de jeu
	 * 
	 * @return
	 */
	public Maze getMaze(){
		return m;
	}
	
	/**
	 * Méthode pour communiquer au panneau du jeu la Maze à afficher, ainsi que les positions initiales des agents
	 * 
	 * @param maze
	 */
	public void setMaze(Maze maze){
		this.m = maze;
		pacmans_pos = this.m.getPacmans();
		ghosts_pos = this.m.getGhosts();
		ghostsScarred = false;
	}
	
	/**
	 * Méthode pour définir si les fantômes sont effrayés
	 * 
	 * @param ghostsScarred
	 */
	public void setGhostsScarred(boolean ghostsScarred) {
		this.ghostsScarred = ghostsScarred;
	}

	/**
	 * Getter des positions des Pacmans
	 * 
	 * @return
	 */
	public ArrayList<PositionAgent> getPacmans_pos() {
		return pacmans_pos;
	}

	/**
	 * Méthode pour communiquer au panneau du jeu les nouvelles positions des agents pacman
	 * 
	 * @param pacmans_pos
	 */
	public void setPacmans_pos(ArrayList<PositionAgent> pacmans_pos) {
		this.pacmans_pos = pacmans_pos;				
	}

	/**
	 * Getter des positions des fantômes
	 * 
	 * @return
	 */
	public ArrayList<PositionAgent> getGhosts_pos() {
		return ghosts_pos;
	}

	/**
	 * Méthode pour communiquer au panneau du jeu les nouvelles positions des agents fantôme
	 * 
	 * @param ghosts_pos
	 */
	public void setGhosts_pos(ArrayList<PositionAgent> ghosts_pos) {
		this.ghosts_pos = ghosts_pos;
	}
	
	/**
	 * Méthode pour définir le type de fin de jeu et le score final
	 *
	 * @param endType
	 * @param score
	 */
	public void setGameEndType(String endType, int score) {
		this.gameEndType = endType;
		this.gameEndScore = score;
	}

	/**
	 * Méthode pour définir le type de fin de jeu (score remis à zéro)
	 *
	 * @param endType
	 */
	public void setGameEndType(String endType) {
		setGameEndType(endType, 0);
	}

	/**
	 * Méthode pour définir le texte du compte à rebours
	 * 
	 * @param text
	 */
	public void setCountdownText(String text) {
		this.countdownText = text;
	}

	
}
