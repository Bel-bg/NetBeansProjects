/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adhesion_aikikai;

import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 *
 * @author belmonde
 */
@Entity
@Table(name = "pratiquant")
@NamedQueries({
    @NamedQuery(name = "Pratiquant.findAll", query = "SELECT p FROM Pratiquant p"),
    @NamedQuery(name = "Pratiquant.findByIdPratiquant", query = "SELECT p FROM Pratiquant p WHERE p.idPratiquant = :idPratiquant"),
    @NamedQuery(name = "Pratiquant.findByNumeroLicence", query = "SELECT p FROM Pratiquant p WHERE p.numeroLicence = :numeroLicence"),
    @NamedQuery(name = "Pratiquant.findByNom", query = "SELECT p FROM Pratiquant p WHERE p.nom = :nom"),
    @NamedQuery(name = "Pratiquant.findByPrenom", query = "SELECT p FROM Pratiquant p WHERE p.prenom = :prenom"),
    @NamedQuery(name = "Pratiquant.findByDateNaissance", query = "SELECT p FROM Pratiquant p WHERE p.dateNaissance = :dateNaissance"),
    @NamedQuery(name = "Pratiquant.findBySexe", query = "SELECT p FROM Pratiquant p WHERE p.sexe = :sexe"),
    @NamedQuery(name = "Pratiquant.findByTelephone", query = "SELECT p FROM Pratiquant p WHERE p.telephone = :telephone"),
    @NamedQuery(name = "Pratiquant.findByAdresse", query = "SELECT p FROM Pratiquant p WHERE p.adresse = :adresse"),
    @NamedQuery(name = "Pratiquant.findByDateInscription", query = "SELECT p FROM Pratiquant p WHERE p.dateInscription = :dateInscription"),
    @NamedQuery(name = "Pratiquant.findByStatut", query = "SELECT p FROM Pratiquant p WHERE p.statut = :statut")})
public class Pratiquant implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_pratiquant")
    private Integer idPratiquant;
    @Basic(optional = false)
    @Column(name = "numero_licence")
    private String numeroLicence;
    @Basic(optional = false)
    @Column(name = "nom")
    private String nom;
    @Basic(optional = false)
    @Column(name = "prenom")
    private String prenom;
    @Column(name = "date_naissance")
    @Temporal(TemporalType.DATE)
    private Date dateNaissance;
    @Column(name = "sexe")
    private String sexe;
    @Column(name = "telephone")
    private String telephone;
    @Column(name = "adresse")
    private String adresse;
    @Basic(optional = false)
    @Column(name = "date_inscription")
    @Temporal(TemporalType.DATE)
    private Date dateInscription;
    @Basic(optional = false)
    @Column(name = "statut")
    private String statut;
    @JoinColumn(name = "id_club", referencedColumnName = "id_club")
    @ManyToOne(optional = false)
    private Club idClub;
    @JoinColumn(name = "id_grade", referencedColumnName = "id_grade")
    @ManyToOne(optional = false)
    private Grade idGrade;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idPratiquant")
    private Collection<Adhesion> adhesionCollection;

    public Pratiquant() {
    }

    public Pratiquant(Integer idPratiquant) {
        this.idPratiquant = idPratiquant;
    }

    public Pratiquant(Integer idPratiquant, String numeroLicence, String nom, String prenom, Date dateInscription, String statut) {
        this.idPratiquant = idPratiquant;
        this.numeroLicence = numeroLicence;
        this.nom = nom;
        this.prenom = prenom;
        this.dateInscription = dateInscription;
        this.statut = statut;
    }

    public Integer getIdPratiquant() {
        return idPratiquant;
    }

    public void setIdPratiquant(Integer idPratiquant) {
        this.idPratiquant = idPratiquant;
    }

    public String getNumeroLicence() {
        return numeroLicence;
    }

    public void setNumeroLicence(String numeroLicence) {
        this.numeroLicence = numeroLicence;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public Date getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(Date dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public Date getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(Date dateInscription) {
        this.dateInscription = dateInscription;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Club getIdClub() {
        return idClub;
    }

    public void setIdClub(Club idClub) {
        this.idClub = idClub;
    }

    public Grade getIdGrade() {
        return idGrade;
    }

    public void setIdGrade(Grade idGrade) {
        this.idGrade = idGrade;
    }

    public Collection<Adhesion> getAdhesionCollection() {
        return adhesionCollection;
    }

    public void setAdhesionCollection(Collection<Adhesion> adhesionCollection) {
        this.adhesionCollection = adhesionCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idPratiquant != null ? idPratiquant.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Pratiquant)) {
            return false;
        }
        Pratiquant other = (Pratiquant) object;
        if ((this.idPratiquant == null && other.idPratiquant != null) || (this.idPratiquant != null && !this.idPratiquant.equals(other.idPratiquant))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "adhesion_aikikai.Pratiquant[ idPratiquant=" + idPratiquant + " ]";
    }
    
}
