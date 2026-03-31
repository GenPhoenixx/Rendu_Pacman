package pacman.model.agent;

import pacman.model.strategy.Strategy;

/**
 * Classe abstraite Agent - Représente un personnage du jeu
 */
public abstract class Agent {
    protected PositionAgent pos;  // Position actuelle

    // ID unique pour chaque agent
    protected int id;
    static int compteur_id = 0;

    protected Strategy strategy;

    protected PositionAgent previousPos; // Position au tour précédent pour détection des collisions

    /**
     * Constructeur d'un Agent
     * 
     * Initialise la position, la stratégie et assigne un ID unique.
     * 
     * @param pos
     * @param strategy
     */
    public Agent(PositionAgent pos, Strategy strategy){
        this.pos = pos;
        this.id = compteur_id;
        this.strategy = strategy;
        compteur_id++;
    }
    
    /**
     * Geter pour la position actuelle de l'agent
     * 
     * @return
     */
    public PositionAgent getPos() {
        return pos;
    }

    /**
     * Setter pour la position de l'agent
     * 
     * @param pos
     */
    public void setPos(PositionAgent pos) {
        this.pos = pos;
    }

    /**
     * Geter pour l'identifiant unique de l'agent
     * 
     * @return
     */
    public int getId() {
        return id;
    }

    /**
     * Geter pour la stratégie de comportement de l'agent
     * 
     * @return
     */
    public Strategy getStrategy() {
        return strategy;
    }
    
    /**
     * Setter pour la stratégie de comportement de l'agent
     * 
     * @param s La nouvelle stratégie à appliquer
     */
    public void setStrategy(Strategy s) {
        this.strategy = s;
    }

    /**
     * "Tue" l'agent en le plaçant hors du labyrinthe
     */
    public void kill(){
        pos.setX(-1);
        pos.setY(-1);
        // Libérer la référence pour aider le GC
        previousPos = null;
    }

    /**
     * Geter pour la position précédente de l'agent
     * 
     * @return
     */
    public PositionAgent getPreviousPos(){
        return previousPos;
    }

    /**
     * Sauvegarde la position actuelle comme position précédente
     */
    public void savePreviousPos(){
        previousPos = new PositionAgent(pos.getX(), pos.getY(), pos.getDir());
    }
}
