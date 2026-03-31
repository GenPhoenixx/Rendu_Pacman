package com.dao;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public abstract class DAOFactory {

    private static final String FICHIER_PROPERTIES = "/com/dao/dao.properties";
    private static final String PROPERTY_TYPE      = "type";
    public  static final String MYSQL              = "mysql";
    public  static final String POSTGRESQL         = "postgresql";

    public abstract UtilisateurDao   getUtilisateurDao();
    public abstract PartieDao        getPartieDao();
    public abstract ParticipationDao getParticipationDao();

    abstract java.sql.Connection getConnection() throws java.sql.SQLException;

    public static DAOFactory getInstance() throws DAOConfigurationException {

        // Lit les variables injectées par Docker dans l'environnement système
        String dbHost     = System.getenv("DB_HOST");
        String dbPort     = System.getenv("DB_PORT");
        String dbName     = System.getenv("DB_NAME");
        String dbUser     = System.getenv("DB_USER");
        String dbPassword = System.getenv("DB_PASSWORD");

        // Lit dao.properties (type + driver uniquement)
        Properties properties = new Properties();
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        InputStream fichierProperties = classLoader.getResourceAsStream(FICHIER_PROPERTIES);

        if (fichierProperties == null) {
            throw new DAOConfigurationException(
                "Le fichier properties " + FICHIER_PROPERTIES + " est introuvable."
            );
        }
        try {
            properties.load(fichierProperties);
        } catch (IOException e) {
            throw new DAOConfigurationException(
                "Impossible de charger le fichier properties " + FICHIER_PROPERTIES, e
            );
        }

        // Construit l'URL et injecte les credentials dans les properties
        properties.setProperty("url",
            "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName
        );
        properties.setProperty("nomutilisateur", dbUser);
        properties.setProperty("motdepasse",     dbPassword);

        // Construit la bonne fabrique selon le type
        String type = properties.getProperty(PROPERTY_TYPE);
        if (type == null) {
            throw new DAOConfigurationException(
                "La propriété 'type' est manquante dans " + FICHIER_PROPERTIES
            );
        }
        switch (type.toLowerCase()) {
            case MYSQL:
                return new MysqlDAOFactory(properties);
            case POSTGRESQL:
                throw new DAOConfigurationException("PostgreSQL n'est pas encore implémenté.");
            default:
                throw new DAOConfigurationException("Type de DAO inconnu : " + type);
        }
    }
}