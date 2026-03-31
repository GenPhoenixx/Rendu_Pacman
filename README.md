# Pacman — Projet multijoueur en réseau

Jeu Pacman multijoueur développé en Java, composé de trois parties distinctes :

| Composant | Technologie | Rôle |
|-----------|-------------|------|
| **Client** | Java Swing | Interface graphique, se connecte au serveur de jeu via TCP |
| **ServerPacman** | Java standalone | Serveur de jeu TCP, gère les salles et les parties |
| **WebPacman** | Java EE (Tomcat + MySQL) | Gestion des comptes, authentification, classement |

---

## Structure du dépôt

```
Pacman/
├── client/                  ← Application cliente (Java Swing)
│   ├── src/
│   ├── lib/
│   └── exemple.env          ← modèle → copier en .env
└── Servers/
    ├── exemple.env          ← modèle → copier en .env  (lancement global)
    ├── docker-compose.yml   ← orchestre les deux serveurs (ignoré par git)
    ├── ServerPacman/        ← serveur de jeu
    │   ├── exemple.env      ← modèle → copier en .env
    │   ├── Dockerfile
    │   └── server/src/
    └── WebPacman/           ← serveur web
        ├── exemple.env      ← modèle → copier en .env
        ├── Dockerfile
        └── WebPacman/src/
```

---

## Mise en place

### 1. Copier et remplir les variables d'environnement

```bash
# Depuis la racine du projet
cp Servers/exemple.env             Servers/.env
cp Servers/ServerPacman/exemple.env Servers/ServerPacman/.env
cp Servers/WebPacman/exemple.env   Servers/WebPacman/.env
cp client/exemple.env              client/.env
```

Éditer chaque `.env` selon votre environnement (mots de passe, IP, ports).

### 2. Lancer les serveurs via Docker

```bash
cd Servers/
sudo docker-compose --env-file .env up --build
```

| Service | URL |
|---------|-----|
| Serveur web (Tomcat) | http://localhost:8080 |
| Serveur de jeu | localhost:8081 |

### 3. Lancer le client

```bash
cd client/
# Renseigner SERVER_HOST et SERVER_PORT dans client/.env
java -cp "bin:lib/*" ClientMain
```

Voir [client/README.md](client/README.md) pour plus de détails.

---

## Prérequis

- Java 17+
- Docker et docker-compose (pour les serveurs)

---

## Arrêter les serveurs

```bash
cd Servers/

# Conserver les données MySQL
sudo docker-compose down

# Supprimer les données MySQL (repart de zéro)
sudo docker-compose down -v
```
