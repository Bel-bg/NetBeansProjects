/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/module-info.java to edit this template
 */

module gestion_universite {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens gestion_universite to javafx.fxml;
    exports gestion_universite;
}

