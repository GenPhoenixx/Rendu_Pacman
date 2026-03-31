# Client Pacman — Application cliente

Application Java Swing permettant de se connecter à un serveur de jeu Pacman et d'y jouer en multijoueur.

---

## Prérequis

- Java 17+
- Un serveur de jeu (`ServerPacman`) en cours d'exécution

---

## Structure

```
client/
├── src/
│   ├── ClientMain.java       ← point d'entrée
│   ├── net/                  ← gestion de la connexion TCP
│   ├── state/                ← machine à états côté client
│   ├── message/              ← protocole de messages
│   ├── view/                 ← interface graphique (Swing)
│   └── utils/                ← utilitaires (Maze, PositionAgent)
├── lib/                      ← dépendances : dotenv-java, gson, log4j2
├── bin/                      ← classes compilées (ignoré par git)
└── exemple.env               ← modèle → copier en .env
```

---

## Configuration

```bash
cp exemple.env .env
```

| Variable | Description |
|----------|-------------|
| `SERVER_HOST` | Adresse IP ou hostname du serveur de jeu |
| `SERVER_PORT` | Port TCP du serveur de jeu (doit correspondre à `PORT` dans `ServerPacman/.env`) |

Exemple :
```env
SERVER_HOST=192.168.1.42
SERVER_PORT=8081
```

---

## Compiler

```bash
cd client/
find src -name "*.java" > sources.txt
javac -cp "lib/*" -d bin @sources.txt
```

---

## Lancer

```bash
cd client/
java -cp "bin:lib/*" -Dlog4j2.configurationFile=src/log4j2.xml ClientMain
```

Le client lit automatiquement le fichier `.env` dans le répertoire courant.

---

## Fonctionnement

1. Le client se connecte au serveur de jeu via TCP
2. Une fois connecté, une fenêtre de connexion apparaît (login / création de compte via le serveur web)
3. Après authentification, le joueur choisit une salle de jeu
4. La partie commence dès que la salle est complète
