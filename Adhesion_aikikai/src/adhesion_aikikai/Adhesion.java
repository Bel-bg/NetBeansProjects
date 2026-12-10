/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adhesion_aikikai;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 *
 * @author belmonde
 */
@Entity
@Table(name = "adhesion")
@NamedQueries({
    @NamedQuery(name = "Adhesion.findAll", query = "SELECT a FROM Adhesion a"),
    @NamedQuery(name = "Adhesion.findByIdAdhesion", query = "SELECT a FROM Adhesion a WHERE a.idAdhesion = :idAdhesion"),
    @NamedQuery(name = "Adhesion.findByNumeroAdhesion", query = "SELECT a FROM Adhesion a WHERE a.numeroAdhesion = :numeroAdhesion"),
    @NamedQuery(name = "Adhesion.findByDateDebut", query = "SELECT a FROM Adhesion a WHERE a.dateDebut = :dateDebut"),
    @NamedQuery(name = "Adhesion.findByDateFin", query = "SELECT a FROM Adhesion a WHERE a.dateFin = :dateFin"),
    @NamedQuery(name = "Adhesion.findByDatePaiement", query = "SELECT a FROM Adhesion a WHERE a.datePaiement = :datePaiement"),
    @NamedQuery(name = "Adhesion.findByMontant", query = "SELECT a FROM Adhesion a WHERE a.montant = :montant"),
    @NamedQuery(name = "Adhesion.findByStatut", query = "SELECT a FROM Adhesion a WHERE a.statut = :statut")})
public class Adhesion implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_adhesion")
    private Integer idAdhesion;
    @Basic(optional = false)
    @Column(name = "numero_adhesion")
    private String numeroAdhesion;
    @Basic(optional = false)
    @Column(name = "date_debut")
    @Temporal(TemporalType.DATE)
    private Date dateDebut;
    @Basic(optional = false)
    @Column(name = "date_fin")
    @Temporal(TemporalType.DATE)
    private Date dateFin;
    @Column(name = "date_paiement")
    @Temporal(TemporalType.DATE)
    private Date datePaiement;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Basic(optional = false)
    @Column(name = "montant")
    private BigDecimal montant;
    @Basic(optional = false)
    @Column(name = "statut")
    private String statut;
    @JoinColumn(name = "id_pratiquant", referencedColumnName = "id_pratiquant")
    @ManyToOne(optional = false)
    private Pratiquant idPratiquant;

    public Adhesion() {
    }

    public Adhesion(Integer idAdhesion) {
        this.idAdhesion = idAdhesion;
    }

    public Adhesion(Integer idAdhesion, String numeroAdhesion, Date dateDebut, Date dateFin, BigDecimal montant, String statut) {
        this.idAdhesion = idAdhesion;
        this.numeroAdhesion = numeroAdhesion;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.montant = montant;
        this.statut = statut;
    }

    public Integer getIdAdhesion() {
        return idAdhesion;
    }

    public void setIdAdhesion(Integer idAdhesion) {
        this.idAdhesion = idAdhesion;
    }

    public String getNumeroAdhesion() {
        return numeroAdhesion;
    }

    public void setNumeroAdhesion(String numeroAdhesion) {
        this.numeroAdhesion = numeroAdhesion;
    }

    public Date getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(Date dateDebut) {
        this.dateDebut = dateDebut;
    }

    public Date getDateFin() {
        return dateFin;
    }

    public void setDateFin(Date dateFin) {
        this.dateFin = dateFin;
    }

    public Date getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(Date datePaiement) {
        this.datePaiement = datePaiement;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Pratiquant getIdPratiquant() {
        return idPratiquant;
    }

    public void setIdPratiquant(Pratiquant idPratiquant) {
        this.idPratiquant = idPratiquant;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idAdhesion != null ? idAdhesion.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Adhesion)) {
            return false;
        }
        Adhesion other = (Adhesion) object;
        if ((this.idAdhesion == null && other.idAdhesion != null) || (this.idAdhesion != null && !this.idAdhesion.equals(other.idAdhesion))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "adhesion_aikikai.Adhesion[ idAdhesion=" + idAdhesion + " ]";
    }
    
}
