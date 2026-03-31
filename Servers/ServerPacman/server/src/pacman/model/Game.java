package pacman.model;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pacman.model.utils.Observable;

/**
 * Classe abstraite Game - Modèle dans le pattern MVC
 */
public abstract class Game extends Observable implements Runnable{
    private static final Logger logger = LogManager.getLogger(Game.class);

    protected int turn;           // Tour actuel du jeu
    protected int maxTurn;        // Nombre maximum de tours
    protected boolean isRunning;  // État d'exécution (en cours ou en pause)
    protected boolean isGameOver; // État de fin de partie
    protected Thread thread;      // Thread d'exécution du jeu
    protected long time = 1000;   // Temps (ms) entre chaque tour

    /**
     * Constructeur du Game
     * 
     * @param maxTurn
     */
    public Game(int maxTurn){
        this.maxTurn = maxTurn;
        init();
    }
    
    /**
     * Initialise le jeu (agents, maze, etc.)
     * Méthode abstraite à implémenter dans les sous-classes.
     */
    public abstract void initializeGame();
    
    /**
     * Exécute un tour de jeu (déplacements, collisions, etc.)
     * Méthode abstraite à implémenter dans les sous-classes.
     */
    public abstract void takeTurn();
    
    /**
     * Vérifie si le jeu doit continuer
     * Méthode abstraite à implémenter dans les sous-classes.
     * 
     * @return
     */
    public abstract boolean gameContinue();
    
    /**
     * Gère la fin du jeu (affichage résultats, nettoyage, etc.)
     * Méthode abstraite à implémenter dans les sous-classes.
     */
    public abstract void gameOver();

    
    /**
     * Getter de tour actuel
     * 
     * @return
     */
    public int getTurn(){
        return turn;
    }

    /**
     * Getter du nombre maximum de tours
     * 
     * @return
     */
    public int maxTurn(){
        return maxTurn;
    }

    /**
     * Getter de l'état d'exécution du jeu
     * 
     * @return
     */
    public boolean getIsRunning(){
        return isRunning;
    }

    /**
     * Getter de l'état de fin de partie
     * 
     * @return
     */
    public boolean isGameOver(){
        return isGameOver;
    }

    /**
     * Getter du temps entre chaque tour
     * 
    * @return
    */
    public long getTime(){
        return time;
    }

    /**
     * Setter du temps entre chaque tour (contrôle la vitesse du jeu)
     * 
     * @param time
     */
    public void setTime(long time){
        this.time = time;
    }

    /**
     * Réinitialise le jeu à son état initial
     */
    public void init(){
        isRunning = false;
        isGameOver = false;
        this.turn = 0;
        notifierObservateurs();
    }

    /**
     * Avance d'un tour de jeu (Step)
     * 
     * LOGIQUE DU JEU:
     * 1. Incrémente le compteur de tours
     * 2. Vérifie si le jeu peut continuer et si maxTurn n'est pas atteint
     * 3. Exécute un tour (takeTurn) ou déclenche game over
     * 4. Notifie les observateurs du changement
     */
    public void step(){
        ++this.turn;
        takeTurn();

        notifierObservateurs();
        if (!gameContinue() || turn >= maxTurn) {
            isRunning = false;
            isGameOver = true;
            if (turn >= maxTurn) {
                logger.info("maxTurn atteint ({}) - Passage en mode endgame", maxTurn);
            }
            gameOver();
        }
    }

    /**
     * Met le jeu en pause
     */
    public void pause(){
        isRunning = false;
    }

    /**
     * Boucle principale du jeu (exécutée dans un thread séparé)
     * 
     * MULTITHREADING:
     * Cette méthode est appelée par thread.start() dans launch().
     * Elle exécute une boucle tant que isRunning est true.
     * 
     * SYNCHRONISATION:
     * Le temps entre chaque frame est contrôlé pour éviter les "téléportations".
     * Si step() prend trop de temps, on attend quand même un minimum.
     */
    @Override
    public void run(){ // est appelé par thread.start()
        while(isRunning){
            long startTime = System.currentTimeMillis();
            step();
            long elapsedTime = System.currentTimeMillis() - startTime;
            long sleepTime = time - elapsedTime;
            
            // Garantir un minimum de temps entre les frames pour éviter les téléportations
            // Si le calcul a pris trop de temps, on dort quand même un peu
            if(sleepTime <= 0) {
                sleepTime = time;
            }
            
            try {
                Thread.sleep(sleepTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Lance le jeu dans un thread séparé
     * 
     * MULTITHREADING:
     * Crée un nouveau thread qui exécute run().
     * Cela permet au jeu de tourner en arrière-plan sans bloquer l'UI.
     */
    public void launch(){ // lance le jeu
        if (isRunning || (thread != null && thread.isAlive())) {
            return;
        }
        isRunning = true;
        notifierObservateurs();
        thread = new Thread(this);
        thread.start();
    }

    /**
     * Arrête le jeu
     */
    public void stop() {
        isRunning = false;
        isGameOver = true;
        gameOver();
    }
    
}

