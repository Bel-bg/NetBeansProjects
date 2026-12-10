/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adhesion_aikikai;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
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
@Table(name = "acces")
@NamedQueries({
    @NamedQuery(name = "Acces.findAll", query = "SELECT a FROM Acces a"),
    @NamedQuery(name = "Acces.findByIdAcces", query = "SELECT a FROM Acces a WHERE a.idAcces = :idAcces"),
    @NamedQuery(name = "Acces.findByEmail", query = "SELECT a FROM Acces a WHERE a.email = :email"),
    @NamedQuery(name = "Acces.findByCle", query = "SELECT a FROM Acces a WHERE a.cle = :cle"),
    @NamedQuery(name = "Acces.findByDateExpiration", query = "SELECT a FROM Acces a WHERE a.dateExpiration = :dateExpiration")})
public class Acces implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_acces")
    private Integer idAcces;
    @Basic(optional = false)
    @Column(name = "email")
    private String email;
    @Basic(optional = false)
    @Column(name = "cle")
    private String cle;
    @Column(name = "date_expiration")
    @Temporal(TemporalType.DATE)
    private Date dateExpiration;

    public Acces() {
    }

    public Acces(Integer idAcces) {
        this.idAcces = idAcces;
    }

    public Acces(Integer idAcces, String email, String cle) {
        this.idAcces = idAcces;
        this.email = email;
        this.cle = cle;
    }

    public Integer getIdAcces() {
        return idAcces;
    }

    public void setIdAcces(Integer idAcces) {
        this.idAcces = idAcces;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCle() {
        return cle;
    }

    public void setCle(String cle) {
        this.cle = cle;
    }

    public Date getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(Date dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (idAcces != null ? idAcces.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Acces)) {
            return false;
        }
        Acces other = (Acces) object;
        if ((this.idAcces == null && other.idAcces != null) || (this.idAcces != null && !this.idAcces.equals(other.idAcces))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "adhesion_aikikai.Acces[ idAcces=" + idAcces + " ]";
    }
    
}
