package database_connect;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;
import javax.swing.JOptionPane;

public class LogicForm {

    private final EtuForm form;

    public LogicForm(EtuForm form) {
        this.form = form;
        initController();
    }
    
    private void initController() {
        // Cache la barre et le label de succès au démarrage
        form.getChargementProgressBar().setVisible(false);
        form.getSucessLabel().setVisible(false);
        
        // On attache l'action d'enregistrement sur ton bouton SendButton
        form.getSendButton().addActionListener(evt -> enregistrerEtudiant());
    }
    
    private void enregistrerEtudiant() {
        // Extraction des valeurs de tes champs exacts
        String nom = form.getNameTextField().getText().trim();
        String prenom = form.getPrenomTextField().getText().trim();
        int age = (int) form.getSexeSpinner().getValue();
        
        // CORRECTION DE L'ERREUR : Utilisation d'une variable final pour le Thread
        final String sexe;
        if (form.getMasculinRadioButton().isSelected()) {
            sexe = "Masculin";
        } else if (form.getFemininRadioButton().isSelected()) {
            sexe = "Féminin";
        } else {
            sexe = ""; // Aucun choix fait
        }
        
        // Validation
        if (nom.isEmpty() || prenom.isEmpty()) {
            JOptionPane.showMessageDialog(form, "Veuillez remplir le nom et le prénom !", "Oups !", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (sexe.isEmpty()) {
            JOptionPane.showMessageDialog(form, "Veuillez sélectionner un sexe !", "Oups !", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Animation de chargement
        form.getSendButton().setEnabled(false);
        form.getChargementProgressBar().setVisible(true);
        form.getSucessLabel().setVisible(false);
        
        new Thread(() -> {
            Properties props = new Properties();
            
            try (InputStream input = getClass().getResourceAsStream("config.properties")) {
                if (input == null) {
                    throw new IOException("Fichier config.properties introuvable !");
                }
                props.load(input);
                
                String driver = props.getProperty("jdbc.driver");
                String baseUrl = props.getProperty("jdbc.url");
                String dbname = props.getProperty("jdbc.dbname");
                String user = props.getProperty("jdbc.username");
                String password = props.getProperty("jdbc.password");
                String fullUrl = baseUrl + dbname;
                
                Class.forName(driver);
                String query = "INSERT INTO Etudiant (nom, prenom, age, sexe) VALUES (?, ?, ?, ?)";
                
                try (Connection conn = DriverManager.getConnection(fullUrl, user, password);
                     PreparedStatement pstmt = conn.prepareStatement(query)) {
                    
                    pstmt.setString(1, nom);
                    pstmt.setString(2, prenom);
                    pstmt.setInt(3, age);
                    pstmt.setString(4, sexe);
                    
                    pstmt.executeUpdate();
                    
                    java.awt.EventQueue.invokeLater(() -> {
                        form.getChargementProgressBar().setVisible(false);
                        form.getSucessLabel().setVisible(true); // Affiche ton message de succès direct sur l'interface
                        
                        // Réinitialisation des composants
                        form.getNameTextField().setText("");
                        form.getPrenomTextField().setText("");
                        form.getSexeSpinner().setValue(0);
                        form.getMasculinRadioButton().setSelected(false);
                        form.getFemininRadioButton().setSelected(false);
                        form.getSendButton().setEnabled(true);
                    });
                } 
            } catch (IOException | ClassNotFoundException | SQLException e) {
                java.awt.EventQueue.invokeLater(() -> {
                    JOptionPane.showMessageDialog(form, "Erreur d'enregistrement : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                    form.getChargementProgressBar().setVisible(false);
                    form.getSendButton().setEnabled(true);
                });
                e.printStackTrace();
            }
        }).start();
    }
}
