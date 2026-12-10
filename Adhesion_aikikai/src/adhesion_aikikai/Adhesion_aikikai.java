/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package adhesion_aikikai;

import com.formdev.flatlaf.FlatLightLaf;

/**
 *
 * @author belmonde
 */
public class Adhesion_aikikai {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        
        FlatLightLaf.setup();
        // TODO code application logic here
        java.awt.EventQueue.invokeLater(() -> {
            Loading splash = new Loading();
            splash.setVisible(true);
            splash.demarrerChargement(); 
        });
    }
    
}
