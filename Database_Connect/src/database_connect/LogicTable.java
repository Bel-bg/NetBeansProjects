package database_connect;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class LogicTable {

    private final TableEtu frame;

    public LogicTable(TableEtu frame) {
        this.frame = frame;
        initController();
    }

    private void initController() {
        // Au démarrage, charge les données automatiquement
        chargerDonnees();

        // Écoute le clic sur le bouton Actualiser
        frame.getActualisationButton().addActionListener(evt -> chargerDonnees());
    }

    private void chargerDonnees() {
        // Désactive le bouton pendant le chargement pour éviter le spam
        frame.getActualisationButton().setEnabled(false);
        frame.getjProgressBar1().setIndeterminate(true);
        frame.getjProgressBar1().setVisible(true);

        new Thread(() -> {
            Properties props = new Properties();
            DefaultTableModel model = (DefaultTableModel) frame.getjTable1().getModel();
            
            // On vide le tableau avant de recharger
            java.awt.EventQueue.invokeLater(() -> model.setRowCount(0));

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
                String query = "SELECT nom, prenom, sexe, age FROM Etudiant";

                try (Connection conn = DriverManager.getConnection(fullUrl, user, password);
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(query)) {

                    while (rs.next()) {
                        String nom = rs.getString("nom");
                        String prenom = rs.getString("prenom");
                        String sexe = rs.getString("sexe");
                        int age = rs.getInt("age");

                        java.awt.EventQueue.invokeLater(() -> {
                            model.addRow(new Object[]{nom, prenom, sexe, age});
                        });
                    }

                    // Fin du traitement : on remet l'interface à jour
                    java.awt.EventQueue.invokeLater(() -> {
                        frame.getjProgressBar1().setVisible(false);
                        frame.getActualisationButton().setEnabled(true);
                    });

                }
            } catch (IOException | ClassNotFoundException | SQLException e) {
                java.awt.EventQueue.invokeLater(() -> {
                    JOptionPane.showMessageDialog(frame, "Erreur d'actualisation : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                    frame.getjProgressBar1().setVisible(false);
                    frame.getActualisationButton().setEnabled(true);
                });
                e.printStackTrace();
            }
        }).start();
    }
}
