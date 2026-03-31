# Servers — Déploiement Docker

Orchestration Docker des deux serveurs du projet Pacman :
- **WebPacman** : serveur web Java EE (Tomcat + MySQL)
- **ServerPacman** : serveur de jeu Java (TCP)

> Le `docker-compose.yml` racine de ce dossier lance les deux services sur un réseau Docker partagé.

---

## Prérequis

- Docker et docker-compose installés
- Être dans le dossier `Servers/`

---

## Structure

```
Servers/
├── docker-compose.yml      ← orchestre les deux services (ignoré par git)
├── exemple.env             ← modèle → copier en .env
├── ServerPacman/           ← serveur de jeu
│   ├── Dockerfile
│   ├── docker-compose.yml  ← lancement standalone (ignoré par git)
│   ├── exemple.env         ← modèle → copier en .env
│   └── server/src/
└── WebPacman/              ← serveur web
    ├── Dockerfile
    ├── docker-compose.yml  ← lancement standalone (ignoré par git)
    ├── exemple.env         ← modèle → copier en .env
    ├── sql/01_init.sql     ← initialisation de la base de données
    └── WebPacman/src/
```

---

## Configuration

Copier le modèle et renseigner les valeurs :

```bash
cp exemple.env .env
```

Variables disponibles dans `exemple.env` :

| Variable | Description |
|----------|-------------|
| `MYSQL_IMAGE_VERSION` | Version de l'image MySQL |
| `TOMCAT_IMAGE_VERSION` | Version de l'image Tomcat |
| `JDK_BUILD_VERSION` | Version du JDK pour la compilation |
| `DB_PORT` | Port interne MySQL |
| `DB_NAME` | Nom de la base de données |
| `DB_USER` | Utilisateur MySQL |
| `DB_PASSWORD` | Mot de passe MySQL |
| `MYSQL_ROOT_PASSWORD` | Mot de passe root MySQL |
| `TOMCAT_PORT` | Port exposé pour Tomcat |
| `MYSQL_PORT` | Port exposé pour MySQL |
| `GAME_SERVER_PORT` | Port exposé pour le serveur de jeu |

> ⚠️ Si le port `3306` est déjà utilisé par un MySQL local :
> ```bash
> sudo systemctl stop mysql
> ```

---

## Lancer les deux serveurs

```bash
cd Servers/
sudo docker-compose --env-file .env up --build
```

| Service | Adresse |
|---------|---------|
| Serveur web (Tomcat) | http://localhost:8080 |
| Serveur de jeu | localhost:8081 |

---

## Arrêter

```bash
# Conserver les données MySQL
sudo docker-compose down

# Supprimer les données MySQL (repart de zéro)
sudo docker-compose down -v
```

---

## Logs en temps réel

```bash
# Tous les services
sudo docker-compose logs -f

# Par service
sudo docker-compose logs -f tomcat
sudo docker-compose logs -f gameserver
sudo docker-compose logs -f mysql
```

---

## Réinitialiser la base de données

Le script `WebPacman/sql/01_init.sql` s'exécute automatiquement au premier démarrage (volume vide).
Pour forcer une réinitialisation :

```bash
sudo docker-compose down -v
sudo docker-compose --env-file .env up --build
```

---

## Accès depuis un autre appareil (réseau local)

```bash
ip a | grep "inet " | grep -v "127.0.0.1"
```

Puis depuis n'importe quel appareil du même réseau : `http://<IP>:8080`
