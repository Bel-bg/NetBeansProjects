package adhesion_aikikai;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class DepartementController implements Initializable {

    @FXML private TextField txtCode;
    @FXML private TextField txtNom;
    @FXML private TextArea txtDescription;
    @FXML private Label lblMessage;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblMessage.setText("");
    }

    @FXML
    private void handleEnregistrer(ActionEvent event) {
        String code = txtCode.getText().trim().toUpperCase();
        String nom = txtNom.getText().trim();
        String description = txtDescription.getText().trim();

        if (code.isEmpty() || nom.isEmpty()) {
            afficher("Le code et le nom sont obligatoires.", false);
            return;
        }
        if (code.length() > 10) {
            afficher("Le code ne doit pas dépasser 10 caractères.", false);
            return;
        }

        // TODO : INSERT via JDBC (PreparedStatement)
        System.out.println("Département : " + code + " | " + nom + " | " + description);

        afficher("Département enregistré.", true);
        viderChamps();
    }

    @FXML
    private void handleEffacer(ActionEvent event) {
        viderChamps();
        lblMessage.setText("");
    }

    private void viderChamps() {
        txtCode.clear();
        txtNom.clear();
        txtDescription.clear();
        txtCode.requestFocus();
    }

    private void afficher(String texte, boolean succes) {
        lblMessage.setText(texte);
        lblMessage.getStyleClass().remove("succes");
        if (succes) {
            lblMessage.getStyleClass().add("succes");
        }
    }
}