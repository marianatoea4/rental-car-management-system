/** Clasa care defineste entitatea Plata (Model).
 * Mapeaza tabela 'Plati' din baza de date.
 * Reprezinta tranzactia financiara finala asociata unei inchirieri.
 *
 * @author Toea Mariana
 * @version 29 Decembrie 2025
 */

package com.firma.inchirieri.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Plati")
public class Plata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PlataID")
    private Integer plataID;

    @Column(name = "InchiriereID")
    private Integer inchiriereID;

    @Column(name = "DataPlatii")
    private LocalDateTime dataPlatii;

    @Column(name = "Suma")
    private BigDecimal suma;

    @Column(name = "MetodaPlata")
    private String metodaPlata; // Ex: "Card", "Cash"


    public Plata() {}

    public Plata(Integer inchiriereID, LocalDateTime dataPlatii, BigDecimal suma, String metodaPlata) {
        this.inchiriereID = inchiriereID;
        this.dataPlatii = dataPlatii;
        this.suma = suma;
        this.metodaPlata = metodaPlata;
    }


    public Integer getPlataID() {
        return plataID;
    }

    public void setPlataID(Integer plataID) {
        this.plataID = plataID;
    }

    public Integer getInchiriereID() {
        return inchiriereID;
    }

    public void setInchiriereID(Integer inchiriereID) {
        this.inchiriereID = inchiriereID;
    }

    public LocalDateTime getDataPlatii() {
        return dataPlatii;
    }

    public void setDataPlatii(LocalDateTime dataPlatii) {
        this.dataPlatii = dataPlatii;
    }

    public BigDecimal getSuma() {
        return suma;
    }

    public void setSuma(BigDecimal suma) {
        this.suma = suma;
    }

    public String getMetodaPlata() {
        return metodaPlata;
    }

    public void setMetodaPlata(String metodaPlata) {
        this.metodaPlata = metodaPlata;
    }
}