package com.brasilburger.config;


import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class Db {

    private static String url;
    private static String user;
    private static String password;

    static {
        try (InputStream is = Db.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (is == null) {
                throw new RuntimeException("application.properties introuvable dans src/main/resources");
            }
            Properties p = new Properties();
            p.load(is);

            url = p.getProperty("db.url");
            user = p.getProperty("db.user");
            password = p.getProperty("db.password");

            if (url == null || user == null || password == null) {
                throw new RuntimeException("db.url / db.user / db.password manquant dans application.properties");
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur chargement application.properties", e);
        }
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            throw new RuntimeException("Erreur connexion à la base", e);
        }
    }
}
