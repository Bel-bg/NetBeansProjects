/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database_connect;

/**
 *
 * @author belmonde
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class test {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/bel_db"; 
        String user = "belmonde";
        String password = "belmonde";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            System.out.println("Tentative de connexion...");
            Connection conn = DriverManager.getConnection(url, user, password);
            
            System.out.println("Succès ! Connecté à la base de données MySQL via phpMyAdmin.");
            conn.close();
            
        } catch (ClassNotFoundException e) {
            System.out.println("Erreur : Le driver JAR n'est pas bien intégré dans le dossier Libraries.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Erreur : Impossible de joindre la base. Vérifie phpMyAdmin, le nom de la BDD ou tes identifiants.");
            e.printStackTrace();
        }
    }
}

