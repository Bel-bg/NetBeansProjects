/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database_connect;
import java.util.List; 
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Query;

/**
 *
 * @author belmonde
 */
public class JavaTestJpa {
    private static final EntityManagerFactory emf = javax.persistence.Persistence.createEntityManagerFactory("Database_ConnectPU");
    
            
            
            
     private static final EntityManager entitymanager = emf.createEntityManager();



     public static void main(String[] args){
     
         for(Etudiant etudiant:retourneEtudiants()){
         
         System.err.append("Etudiant: " +etudiant.getNom()+" "+etudiant.getPrenom());
         }
     
     }
     
     public static List<Etudiant> retourneEtudiants() {
         Query jpql = entitymanager.createNamedQuery("Etudiant.findAll");
         return jpql.getResultList();
     }
}
