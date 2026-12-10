/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package university;

import com.formdev.flatlaf.FlatLightLaf;

/**
 *
 * @author belmonde
 */
public class University {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        FlatLightLaf.setup();
        
        java.awt.EventQueue.invokeLater(() -> {
            SplashFrame splash = new SplashFrame();
            splash.setVisible(true);
            splash.demarrerChargement(); 
        });
    }
    
}
