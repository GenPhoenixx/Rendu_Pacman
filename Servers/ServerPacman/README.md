# ServerPacman — Serveur de jeu

Serveur de jeu Java standalone pour le projet Pacman.  
Gère les salles de jeu, les connexions clients (TCP) et communique avec le serveur web via HTTP.

---

## Prérequis

- Docker et docker-compose installés
- Être dans le dossier `ServerPacman/`

---

## Structure

```
ServerPacman/
├── Dockerfile
├── docker-compose.yml      ← lancement standalone (ignoré par git)
├── exemple.env             ← modèle → copier en .env
└── server/
    ├── src/                ← sources Java
    │   ├── ServerMain.java
    │   ├── lobby/          ← gestion des salles et connexions
    │   ├── pacman/         ← logique du jeu (modèle, contrôleur, agents)
    │   ├── state/          ← machine à états côté serveur
    │   └── message/        ← protocole de messages
    ├── lib/                ← dépendances : dotenv-java, gson, log4j2
    ├── layouts/            ← fichiers de maps (.lay)
    ├── icons/              ← icônes du jeu
    └── exemple.env         ← modèle pour lancement local (sans Docker)
```

---

## Configuration

### Lancement via Docker (depuis `Servers/`)

Le `.env` utilisé est `ServerPacman/.env`, copié dans l'image Docker lors du build.

```bash
cp exemple.env .env
```

| Variable | Description |
|----------|-------------|
| `JDK_BUILD_VERSION` | Version du JDK pour la compilation (ex: `17-jdk`) |
| `PORT` | Port TCP du serveur de jeu |
| `API_BASE_URL` | URL de base du serveur web (`http://tomcat:8080/api` dans Docker) |
| `CONNECT_ENDPOINT` | Endpoint d'authentification (ex: `/connexion`) |
| `SAVE_GAME_ENDPOINT` | Endpoint de sauvegarde de partie (ex: `/partie`) |

> ⚠️ Dans Docker, utiliser `http://tomcat:8080/api` (nom du service Docker).  
> En local, utiliser `http://localhost:8080/api`.

### Lancement local (sans Docker)

```bash
cp server/exemple.env server/.env
```

Renseigner les mêmes variables dans `server/.env`.

---

## Lancer uniquement le serveur de jeu

```bash
cd ServerPacman/
sudo docker-compose --env-file .env up --build
```

Accessible sur : **localhost:8081** (ou le port configuré dans `PORT`)

> ⚠️ Lancé seul, le serveur de jeu ne pourra pas contacter le serveur web
> (réseaux Docker séparés). Pour un fonctionnement complet, lancer depuis `Servers/`.

---

## Arrêter

```bash
sudo docker-compose down
```

---

## Points importants

- Le serveur lit sa configuration via **dotenv-java** (fichier `.env` embarqué dans l'image)
- Le point d'entrée est la classe `ServerMain`
- Les dépendances sont dans `server/lib/` : `dotenv-java`, `gson`, `log4j2`
- Log4j2 est configuré via `-Dlog4j2.configurationFile=log4j2.xml`
