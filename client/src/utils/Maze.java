package utils;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * Classe représentant le labyrinthe du jeu Pacman.
 */
public class Maze implements Serializable, Cloneable {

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
	 * Constructeur du Maze
	 * 
	 * @param size_x
	 * @param size_y
	 * @param walls
	 * @param food
	 * @param capsules
	 * @param pacmans
	 * @param ghosts
	 */
	public Maze(int size_x, int size_y, boolean walls[][], boolean food[][], boolean capsules[][],
			ArrayList<PositionAgent> pacmans, ArrayList<PositionAgent> ghosts) {
		this.size_x = size_x;
		this.size_y = size_y;
		this.walls = walls;
		this.food = food;
		this.capsules = capsules;
		this.pacmans = pacmans;
		this.ghosts = ghosts;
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
	
}
