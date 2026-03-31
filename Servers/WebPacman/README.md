# WebPacman — Serveur web

Serveur web Java EE tournant sur Tomcat 8.5 avec une base de données MySQL 8.  
Gère les comptes utilisateurs, l'authentification et l'historique des parties.

---

## Prérequis

- Docker et docker-compose installés
- Être dans le dossier `WebPacman/`

---

## Structure

```
WebPacman/
├── Dockerfile
├── docker-compose.yml          ← lancement standalone (ignoré par git)
├── exemple.env                 ← modèle → copier en .env
├── sql/
│   └── 01_init.sql             ← création des tables + données de test
└── WebPacman/src/main/
    ├── java/com/               ← sources Java (servlets, DAO, beans, filtres)
    ├── ressources/             ← log4j2.xml, dao.properties
    └── webapp/                 ← JSP, WEB-INF (web.xml, lib/)
```

---

## Configuration

```bash
cp exemple.env .env
```

| Variable | Description |
|----------|-------------|
| `MYSQL_IMAGE_VERSION` | Version de l'image MySQL (ex: `8.0`) |
| `TOMCAT_IMAGE_VERSION` | Version de l'image Tomcat (ex: `8.5-jdk17`) |
| `JDK_BUILD_VERSION` | Version du JDK pour la compilation (ex: `17-jdk`) |
| `DB_PORT` | Port interne MySQL |
| `DB_NAME` | Nom de la base de données |
| `DB_USER` | Utilisateur MySQL |
| `DB_PASSWORD` | Mot de passe MySQL |
| `MYSQL_ROOT_PASSWORD` | Mot de passe root MySQL |
| `TOMCAT_PORT` | Port exposé pour Tomcat (ex: `8080`) |
| `MYSQL_PORT` | Port exposé pour MySQL (ex: `3306`) |

> ⚠️ Si le port `3306` est déjà utilisé par un MySQL local :
> ```bash
> sudo systemctl stop mysql
> ```

---

## Lancer uniquement le serveur web

```bash
cd WebPacman/
sudo docker-compose --env-file .env up --build
```

Accessible sur : **http://localhost:8080**

> ⚠️ Lancé seul, le serveur web est fonctionnel de façon autonome.
> Le serveur de jeu ne sera pas disponible. Pour tout lancer, utiliser le
> `docker-compose.yml` situé dans `Servers/`.

---

## Arrêter

```bash
# Conserver les données MySQL
sudo docker-compose down

# Supprimer les données MySQL (repart de zéro)
sudo docker-compose down -v
```

---

## Base de données

Le script `sql/01_init.sql` est exécuté automatiquement par MySQL au **premier démarrage** (volume vide).
Il crée les tables `Utilisateur`, `Partie`, `Participation` et insère des données de test.

Pour forcer une réinitialisation complète :

```bash
sudo docker-compose down -v
sudo docker-compose --env-file .env up --build
```

---

## Points importants

- La connexion à MySQL est configurée via `System.getenv()` dans le `DAOFactory`
- `DB_HOST` est forcé à `mysql` (nom du service Docker) dans le `docker-compose.yml`
- Le WAR est construit dans le Dockerfile (compilation + packaging)
