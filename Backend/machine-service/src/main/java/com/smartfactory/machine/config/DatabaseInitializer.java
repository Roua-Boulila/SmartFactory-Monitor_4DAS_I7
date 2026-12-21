package com.smartfactory.machine.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Configuration pour initialiser automatiquement la base de données PostgreSQL
 * S'exécute AVANT l'initialisation de JPA
 */
@Configuration
@Slf4j
public class DatabaseInitializer {

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Value("${database.name:machine_service}")
    private String databaseName;

    @Value("${database.host:localhost}")
    private String dbHost;

    @Value("${database.port:5432}")
    private String dbPort;

    /**
     * Crée la base de données si elle n'existe pas
     * S'exécute avant la création du DataSource principal
     */
    @Bean(initMethod = "init")
    @org.springframework.context.annotation.DependsOn
    @org.springframework.core.annotation.Order(value = org.springframework.core.Ordered.HIGHEST_PRECEDENCE)
    public DatabaseCreator databaseCreator() {
        return new DatabaseCreator(dbHost, dbPort, databaseName, dbUsername, dbPassword);
    }

    public static class DatabaseCreator {
        private final String dbHost;
        private final String dbPort;
        private final String databaseName;
        private final String dbUsername;
        private final String dbPassword;

        public DatabaseCreator(String dbHost, String dbPort, String databaseName, 
                             String dbUsername, String dbPassword) {
            this.dbHost = dbHost;
            this.dbPort = dbPort;
            this.databaseName = databaseName;
            this.dbUsername = dbUsername;
            this.dbPassword = dbPassword;
        }

        public void init() {
            log.info("=== Vérification de la base de données '{}' ===", databaseName);
            
            String postgresUrl = String.format("jdbc:postgresql://%s:%s/postgres", dbHost, dbPort);
            
            try (Connection conn = DriverManager.getConnection(postgresUrl, dbUsername, dbPassword);
                 Statement stmt = conn.createStatement()) {
                
                // Vérifier si la base de données existe
                String checkDbQuery = String.format(
                    "SELECT 1 FROM pg_database WHERE datname = '%s'", databaseName
                );
                
                ResultSet rs = stmt.executeQuery(checkDbQuery);
                
                if (!rs.next()) {
                    // La base de données n'existe pas, la créer
                    log.info(">>> Base de données '{}' inexistante. Création en cours...", databaseName);
                    String createDbQuery = String.format("CREATE DATABASE %s", databaseName);
                    stmt.executeUpdate(createDbQuery);
                    log.info(">>> Base de données '{}' créée avec succès !", databaseName);
                } else {
                    log.info(">>> Base de données '{}' existe déjà. OK !", databaseName);
                }
                
                log.info("=== Vérification terminée ===");
                
            } catch (Exception e) {
                log.error("============================================");
                log.error("ERREUR lors de la création de la base de données !");
                log.error("Message : {}", e.getMessage());
                log.error("============================================");
                log.error("Vérifiez que :");
                log.error("1. PostgreSQL est démarré");
                log.error("2. L'utilisateur '{}' existe", dbUsername);
                log.error("3. Le mot de passe est correct");
                log.error("4. L'utilisateur a les droits pour créer des bases");
                log.error("============================================");
                log.error("Solution manuelle : CREATE DATABASE {};", databaseName);
                log.error("============================================");
                
                throw new RuntimeException("Impossible de créer la base de données", e);
            }
        }
    }
}
