/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package projettestetudiant;

import java.util.Scanner;
/**
 *
 * @author belmonde
 */

public class factorielle {
    public static void main(String[] args) {
        // Initialisation du Scanner pour lire ce que l'utilisateur à entrer
        Scanner scanner = new Scanner(System.in);
        System.out.print("Entrez un nombre Entier : ");

        while (!scanner.hasNextInt()) {
            System.out.println("Oups ! Vous devez obligatoirement utiliser un nombre entier");
            System.out.println("Entrez in nombre entier : ");
            scanner.next();
        }

        int nbreEntier = scanner.nextInt();

        // Algorithme de factorielle
        long factoriel = 1;
        for (int i = 1; i <= nbreEntier; i++ ){
            factoriel = factoriel * i;
        }
        
        System.out.println("\n Le factoriel du nombre " + nbreEntier + " est " + factoriel); 
        
        
        scanner.close();
    }
}
