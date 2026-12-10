/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package gestion_universite;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * FXML Controller class avec stockage en mémoire locale.
 * @author belmonde
 */
public class DepartementController implements Initializable {

    @FXML private TextField txtNom;
    @FXML private TextField txtSigle;
    @FXML private TableView<Departement> tableDepartement;
    @FXML private TableColumn<Departement, String> colNom;
    @FXML private TableColumn<Departement, String> colSigle;
    @FXML private Button btnEnregistrer;
    @FXML private Button btnModifier;
    @FXML private Button btnSupprimer;
    @FXML private Button btnActualiser;

    
    private final ObservableList<Departement> liste = FXCollections.observableArrayList();
    private Departement selected = null;
    private int idCompteur = 1; 

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colSigle.setCellValueFactory(new PropertyValueFactory<>("sigle"));
        
        
        tableDepartement.setItems(liste);

        

        
        tableDepartement.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selected = newSelection;
                txtNom.setText(selected.getNom());
                txtSigle.setText(selected.getSigle());
            }
        });

        
        btnEnregistrer.setOnAction(e -> enregistrer());
        btnModifier.setOnAction(e -> modifier());
        btnSupprimer.setOnAction(e -> supprimer());
        btnActualiser.setOnAction(e -> rafraichir());
    }

    private void rafraichir() {
        tableDepartement.refresh();
        clear();
    }

    private void enregistrer() {
        String nom = txtNom.getText().trim();
        String sigle = txtSigle.getText().trim();

        if (nom.isEmpty() || sigle.isEmpty()) {
            alert("Remplis tous les champs bro !");
            return;
        }

        // Vérification de l'unicité du SIGLE 
        for (Departement d : liste) {
            if (d.getSigle().equalsIgnoreCase(sigle)) {
                alert("Ce sigle existe déjà !");
                return;
            }
        }

        // Ajout direct dans notre mémoire locale
        liste.add(new Departement(idCompteur++, nom, sigle));
        clear();
    }

    private void modifier() {
        if (selected == null) { 
            alert("Sélectionne un département d'abord !"); 
            return; 
        }

        String nom = txtNom.getText().trim();
        String sigle = txtSigle.getText().trim();

        if (nom.isEmpty() || sigle.isEmpty()) {
            alert("Les champs ne doivent pas être vides !");
            return;
        }

        // Mise à jour de l'objet en mémoire
        selected.setNom(nom);
        selected.setSigle(sigle);
        
        tableDepartement.refresh(); 
        clear();
    }

    private void supprimer() {
        if (selected == null) {
            alert("Sélectionne un département à supprimer !");
            return;
        }
        liste.remove(selected);
        clear();
    }

    private void clear() {
        txtNom.clear();
        txtSigle.clear();
        selected = null;
        tableDepartement.getSelectionModel().clearSelection();
    }

    private void alert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).show();
    }

    
    public static class Departement {
        private int id; 
        private String nom; 
        private String sigle;
        
        public Departement(int id, String nom, String sigle) { 
            this.id = id; 
            this.nom = nom; 
            this.sigle = sigle; 
        }
        
        public int getId() { return id; }
        public String getNom() { return nom; }
        public String getSigle() { return sigle; }
        
        public void setNom(String nom) { this.nom = nom; }
        public void setSigle(String sigle) { this.sigle = sigle; }
    }
}
