/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package produit;

import static java.time.Clock.system;
import static java.time.InstantSource.system;
import java.time.LocalDate;

/**
 *
 * @author belmonde
 */
public class ProduitPerrissable {

    private int code;
    private String nom;
    private double prix;
    private int stock;

    public ProduitPerrissable(int code, String nom, double prix, int stock) {
        this.code = code;
        this.nom = nom;
        this.prix = prix;
        this.stock = stock;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
    
    
    public boolean estDisponible(){
        return this.stock > 0;
    };
    
    
    // Classes filles
    
}
