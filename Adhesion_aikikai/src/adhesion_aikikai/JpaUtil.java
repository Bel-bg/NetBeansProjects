/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adhesion_aikikai;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
/**
 *
 * @author belmonde
 */
public class JpaUtil {
        private static EntityManagerFactory emf;

    private JpaUtil() {
    }

    public static synchronized EntityManager em() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory("Adhesion_aikikaiPU");
        }
        return emf.createEntityManager();
    }
}
