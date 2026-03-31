package pacman.model;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.util.ArrayList;

import pacman.model.agent.Agent;
import pacman.model.agent.PositionAgent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Classe représentant le labyrinthe du jeu Pacman.
 */
public class Maze implements Serializable, Cloneable {

	private static final Logger logger = LogManager.getLogger(Maze.class);

	/**
	 * Enumération des directions possibles pour les agents
	 */
	public enum Direction {
		NORTH, SOUTH, EAST, WEST, STOP
	}

	protected static final long serialVersionUID = 1L;

	protected int size_x;
	protected int size_y;

	/**
	 * Les elements du labyrinthe
	 */
	protected boolean walls[][];
	protected boolean food[][];
	protected boolean capsules[][];

	/**
	 * Les positions initiales des agents
	 */
	protected ArrayList<PositionAgent> pacmans;
	protected ArrayList<PositionAgent> ghosts;

	/**
	 * Constructeur du Maze à partir d'un fichier de layout
	 * 
	 * @param filename
	 * @throws Exception
	 */
	public Maze(String filename) throws Exception {
		try {
			logger.info("Layout file is {}", filename);
			// Lecture du fichier pour determiner la taille du labyrinthe
			InputStream ips = new FileInputStream(filename);
			InputStreamReader ipsr = new InputStreamReader(ips);
			BufferedReader br = new BufferedReader(ipsr);
			String ligne;
			int nbX = 0;
			int nbY = 0;
			while ((ligne = br.readLine()) != null) {
				ligne = ligne.trim();
				if (nbX == 0) {
					nbX = ligne.length();
				} else if (nbX != ligne.length()) {
					ips.close();
					br.close();
					throw new Exception("Wrong Input Format: all lines must have the same size");
				}
				nbY++;
			}
			br.close();
			logger.debug("### Size of maze is {};{}", nbX, nbY);

			// Initialisation du labyrinthe
			size_x = nbX;
			size_y = nbY;
			walls = new boolean[size_x][size_y];
			food = new boolean[size_x][size_y];
			capsules = new boolean[size_x][size_y];

			pacmans = new ArrayList<PositionAgent>();
			ghosts = new ArrayList<PositionAgent>();

			// Lecture du fichier pour mettre a jour le labyrinthe
			ips = new FileInputStream(filename);
			ipsr = new InputStreamReader(ips);
			br = new BufferedReader(ipsr);
			int y = 0;
			while ((ligne = br.readLine()) != null) {
				ligne = ligne.trim();

				for (int x = 0; x < ligne.length(); x++) {
					if (ligne.charAt(x) == '%')
						walls[x][y] = true;
					else
						walls[x][y] = false;
					if (ligne.charAt(x) == '.')
						food[x][y] = true;
					else
						food[x][y] = false;
					if (ligne.charAt(x) == 'o')
						capsules[x][y] = true;
					else
						capsules[x][y] = false;
					if (ligne.charAt(x) == 'P') {
						pacmans.add(new PositionAgent(x, y));
					}
					if (ligne.charAt(x) == 'G') {
						ghosts.add(new PositionAgent(x, y));
					}
				}
				y++;
			}
			br.close();

			if (pacmans.size() == 0)
				throw new Exception("Wrong input format: must specify a Pacman start");

			// On verifie que le labyrinthe est clos
			for (int x = 0; x < size_x; x++)
				if (!walls[x][0])
					throw new Exception("Wrong input format: the maze must be closed");
			for (int x = 0; x < size_x; x++)
				if (!walls[x][size_y - 1])
					throw new Exception("Wrong input format: the maze must be closed");
			for (y = 0; y < size_y; y++)
				if (!walls[0][y])
					throw new Exception("Wrong input format: the maze must be closed");
			for (y = 0; y < size_y; y++)
				if (!walls[size_x - 1][y])
					throw new Exception("Wrong input format: the maze must be closed");
			logger.info("### Maze loaded.");

		} catch (Exception e) {
			logger.error("Problème à la lecture du fichier", e);
			throw new Exception("Probleme a la lecture du fichier: " + e.getMessage());
		}
	}

	/**
	 * Getter pour la taille X du labyrinthe
	 */
	public int getSizeX() {
		return (size_x);
	}

	/**
	 * Getter pour la taille Y du labyrinthe
	 */
	public int getSizeY() {
		return (size_y);
	}

	/**
	 * Permet de savoir si il y a un mur
	 * 
	 * @param x
	 * @param y
	 */
	public boolean isWall(int x, int y) {
		assert ((x >= 0) && (x < size_x));
		assert ((y >= 0) && (y < size_y));
		return (walls[x][y]);
	}

	/**
	 * Permet de savoir si il y a de la nourriture
	 * 
	 * @param x
	 * @param y
	 */
	public boolean isFood(int x, int y) {
		assert ((x >= 0) && (x < size_x));
		assert ((y >= 0) && (y < size_y));
		return (food[x][y]);
	}

	/**
	 * Permet de manger la nourriture à la position (x,y)
	 * 
	 * @param x
	 * @param y
	 */
	public void eatFood(int x, int y) {
		food[x][y] = false;
	}
	
	/**
	 * Vérifie s'il reste de la nourriture dans le labyrinthe
	 */
	public boolean hasFood() {
		for (int i = 0; i < size_x; i++) {
			for (int j = 0; j < size_y; j++) {
				if (food[i][j]) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Permet de savoir si il y a une capsule
	 */
	public boolean isCapsule(int x, int y) {
		assert ((x >= 0) && (x < size_x));
		assert ((y >= 0) && (y < size_y));
		return (capsules[x][y]);
	}

	/**
	 * Permet de manger la capsule à la position (x,y)
	 * 
	 * @param x
	 * @param y
	 */
	public void eatCapsule(int x, int y) {
		capsules[x][y] = false;
	}
	
	/**
	 * Getter de la liste des positions des pacmans
	 * 
	 * @return
	 */
	public ArrayList<PositionAgent> getPacmans() {
		return pacmans;
	}

	/**
	 * Getter de la liste des positions des fantômes
	 * 
	 * @return
	 */
	public ArrayList<PositionAgent> getGhosts() {
		return ghosts;
	}

	/**
	 * Vérifie si un mouvement est légal pour un agent donné dans une direction donnée
	 * 
	 * @param agent
	 * @param direction
	 * @return
	 */
	public boolean isLegalMove(Agent agent, Direction direction) {
        PositionAgent pos = agent.getPos();
        int dx = 0, dy = 0;
        switch(direction) {
            case NORTH: dy = -1; break;
            case SOUTH: dy = 1; break;
            case EAST: dx = 1; break;
            case WEST: dx = -1; break;
            case STOP: break;
        }
        int x = pos.getX() + dx;
        int y = pos.getY() + dy;

        // Hors limites ?
        if (x < 0 || x >= this.getSizeX() || y < 0 || y >= this.getSizeY()){
            return false;
        }

        // Mur ?
        return(!this.isWall(x, y));
    }
}
