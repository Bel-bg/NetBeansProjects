/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package gestion_universite;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * @author belmonde
 */
public class Gestion_universite extends Application {

        @Override
    public void start(Stage stage) {
        try {
            // Utilisation d'un chargement direct par flux pour contourner les restrictions de module du ClassLoader
            java.net.URL fxmlLocation = getClass().getResource("/gestion_universite/Departement.fxml");
            if (fxmlLocation == null) {
                // Secours au cas où la ressource est lue avec une casse différente
                fxmlLocation = getClass().getResource("/gestion_universite/departement.fxml");
            }
            
            if (fxmlLocation == null) {
                throw new java.io.FileNotFoundException("Impossible de localiser le fichier FXML dans le build.");
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            Scene scene = new Scene(root, 1600, 1000);
            stage.setTitle("Gestion des départements");
            stage.setScene(scene);
            stage.show();
            
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement de l'interface FXML : " + e.getMessage());
            e.printStackTrace();
        }
    }


    /**
     * 
     * @param args 
     */
    public static void main(String[] args) {
        launch(args);
    }
}
