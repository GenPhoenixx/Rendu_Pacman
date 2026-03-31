-- ============================================================
-- Création de la base et des tables
-- ============================================================

CREATE TABLE Utilisateur (
    id               INT(11)     NOT NULL AUTO_INCREMENT,
    email            VARCHAR(60) NOT NULL,
    mot_de_passe     CHAR(56)    NOT NULL,
    nom              VARCHAR(20) NOT NULL,
    date_inscription DATETIME    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE (email)
) ENGINE = INNODB;

CREATE TABLE Partie (
    id          INT      PRIMARY KEY AUTO_INCREMENT,
    date_partie DATETIME NOT NULL DEFAULT NOW()
);

CREATE TABLE Participation (
    id             INT     PRIMARY KEY AUTO_INCREMENT,
    id_partie      INT     NOT NULL,
    id_utilisateur INT     NOT NULL,
    score          INT     NOT NULL DEFAULT 0,
    est_gagnant    BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (id_partie)      REFERENCES Partie(id),
    FOREIGN KEY (id_utilisateur) REFERENCES Utilisateur(id)
);

-- ============================================================
-- Données de test — Utilisateurs
-- ============================================================

INSERT INTO Utilisateur (email, mot_de_passe, nom, date_inscription) VALUES
('coyote@mail.acme',        MD5('bipbip'),        'Coyote',     NOW()),
('jadorejquery@unefois.be', MD5('avecdesfrites'), 'Thunderseb', NOW()),
('michel@mail.com',         MD5('michel123'),     'michel',     NOW()),
('bidule@mail.com',         MD5('bidule123'),     'bidule',     NOW()),
('michou@mail.com',         MD5('michou123'),     'michou',     NOW()),
('truc@mail.com',           MD5('truc123'),       'truc',       NOW()),
('machin@mail.com',         MD5('machin123'),     'machin',     NOW()),
('patoche@mail.com',        MD5('patoche123'),    'patoche',    NOW()),
('miplouf@mail.com',        MD5('miplouf123'),    'miplouf',    NOW());

-- ============================================================
-- Données de test — Parties
-- ============================================================

INSERT INTO Partie (date_partie) VALUES
('2026-03-13 14:00:00'),
('2026-03-14 16:30:00'),
('2026-03-15 10:00:00'),
('2026-03-15 18:00:00'),
('2026-03-16 09:00:00'),
('2026-03-17 20:00:00'),
('2026-03-18 15:00:00'),
('2026-03-19 11:00:00'),
('2026-03-19 17:00:00'),
('2026-03-20 13:00:00');

-- ============================================================
-- Données de test — Participations
-- ============================================================

INSERT INTO Participation (id_partie, id_utilisateur, score, est_gagnant) VALUES
-- Partie 1 : Coyote vs Thunderseb → Coyote gagne
(1, 1, 3200, TRUE),
(1, 2, 1800, FALSE),

-- Partie 2 : michel vs bidule vs michou → michel gagne
(2, 3, 4500, TRUE),
(2, 4, 3100, FALSE),
(2, 5, 2200, FALSE),

-- Partie 3 : Coyote vs truc → truc gagne
(3, 1, 1500, FALSE),
(3, 6, 2900, TRUE),

-- Partie 4 : Thunderseb vs bidule → Thunderseb gagne
(4, 2, 5100, TRUE),
(4, 4, 4800, FALSE),

-- Partie 5 : michel vs patoche vs miplouf → patoche gagne
(5, 3, 2100, FALSE),
(5, 8, 3800, TRUE),
(5, 9, 1900, FALSE),

-- Partie 6 : Coyote vs michou → Coyote gagne
(6, 1, 4200, TRUE),
(6, 5, 3600, FALSE),

-- Partie 7 : truc vs bidule vs Thunderseb → bidule gagne
(7, 6, 2700, FALSE),
(7, 4, 4100, TRUE),
(7, 2, 3900, FALSE),

-- Partie 8 : michel vs miplouf → miplouf gagne
(8, 3, 2800, FALSE),
(8, 9, 3300, TRUE),

-- Partie 9 : Coyote vs patoche vs truc → Coyote gagne
(9, 1, 5500, TRUE),
(9, 8, 4400, FALSE),
(9, 6, 3200, FALSE),

-- Partie 10 : Thunderseb vs michou vs miplouf → michou gagne
(10, 2, 3100, FALSE),
(10,  5, 4700, TRUE),
(10, 9, 2600, FALSE);