/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adhesion_aikikai;

import java.io.Serializable;
import java.util.Collection;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;

/**
 *
 * @author belmonde
 */
@Entity
@Table(name = "club")
@NamedQueries({
    @NamedQuery(name = "Club.findAll", query = "SELECT c FROM Club c"),
    @NamedQuery(name = "Club.findByIdClub", query = "SELECT c FROM Club c WHERE c.idClub = :idClub"),
    @NamedQuery(name = "Club.findByNom", query = "SELECT c FROM Club c WHERE c.nom = :nom"),
    @NamedQuery(name = "Club.findByAdresse", query = "SELECT c FROM Club c WHERE c.adresse = :adresse"),
    @NamedQuery(name = "Club.findByTelephone", query = "SELECT c FROM Club c WHERE c.telephone = :telephone"),
    @NamedQuery(name = "Club.findByEmail", query = "SELECT c FROM Club c WHERE c.email = :email")})
public class Club implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_club")
    private Integer idClub;
    @Basic(optional = false)
    @Column(name = "nom")
    private String nom;
    @Column(name = "adresse")
    private String adresse;
    @Column(name = "telephone")
    private String telephone;
    @Column(name = "email")
    private String email;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idClub")
    private Collection<Pratiquant> pratiquantCollection;

    public Club() {
    }

    public Club(Integer idClub) {
        this.idClub = idClub;
    }

    public Club(Integer idClub, String nom) {
        this.idClub = idClub;
        this.nom = nom;
    }

    public Integer getIdClub() {
        return idClub;
    }

    public void setIdClub(Integer idClub) {
        this.idClub = idClub;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Collection<Pratiquant> getPratiquantCollection() {
        return pratiquantCollection;
    }

    public void setPratiquantCollection(Collection<Pratiquant> pratiquantCollection) {
        this.pratiquantCollection = pratiquantCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idClub != null ? idClub.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Club)) {
            return false;
        }
        Club other = (Club) object;
        if ((this.idClub == null && other.idClub != null) || (this.idClub != null && !this.idClub.equals(other.idClub))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "adhesion_aikikai.Club[ idClub=" + idClub + " ]";
    }
    
}
