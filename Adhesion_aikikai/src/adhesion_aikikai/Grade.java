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
import javax.persistence.Lob;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;

/**
 *
 * @author belmonde
 */
@Entity
@Table(name = "grade")
@NamedQueries({
    @NamedQuery(name = "Grade.findAll", query = "SELECT g FROM Grade g"),
    @NamedQuery(name = "Grade.findByIdGrade", query = "SELECT g FROM Grade g WHERE g.idGrade = :idGrade"),
    @NamedQuery(name = "Grade.findByNom", query = "SELECT g FROM Grade g WHERE g.nom = :nom"),
    @NamedQuery(name = "Grade.findByNiveau", query = "SELECT g FROM Grade g WHERE g.niveau = :niveau"),
    @NamedQuery(name = "Grade.findByCategorie", query = "SELECT g FROM Grade g WHERE g.categorie = :categorie"),
    @NamedQuery(name = "Grade.findByActif", query = "SELECT g FROM Grade g WHERE g.actif = :actif")})
public class Grade implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_grade")
    private Integer idGrade;
    @Basic(optional = false)
    @Column(name = "nom")
    private String nom;
    @Basic(optional = false)
    @Column(name = "niveau")
    private int niveau;
    @Column(name = "categorie")
    private String categorie;
    @Lob
    @Column(name = "description")
    private String description;
    @Basic(optional = false)
    @Column(name = "actif")
    private boolean actif;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idGrade")
    private Collection<Pratiquant> pratiquantCollection;

    public Grade() {
    }

    public Grade(Integer idGrade) {
        this.idGrade = idGrade;
    }

    public Grade(Integer idGrade, String nom, int niveau, boolean actif) {
        this.idGrade = idGrade;
        this.nom = nom;
        this.niveau = niveau;
        this.actif = actif;
    }

    public Integer getIdGrade() {
        return idGrade;
    }

    public void setIdGrade(Integer idGrade) {
        this.idGrade = idGrade;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getNiveau() {
        return niveau;
    }

    public void setNiveau(int niveau) {
        this.niveau = niveau;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean getActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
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
        hash += (idGrade != null ? idGrade.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Grade)) {
            return false;
        }
        Grade other = (Grade) object;
        if ((this.idGrade == null && other.idGrade != null) || (this.idGrade != null && !this.idGrade.equals(other.idGrade))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "adhesion_aikikai.Grade[ idGrade=" + idGrade + " ]";
    }
    
}
