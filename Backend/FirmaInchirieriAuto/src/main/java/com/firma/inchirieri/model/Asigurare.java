/** Clasa care defineste entitatea Asigurare.
 * Mapeaza tabela 'Asigurari' din baza de date.
 * Tine evidenta politelor RCA si CASCO pentru fiecare masina.
 *
 * @author Toea Mariana
 * @version 22 Decembrie 2025
 */

package com.firma.inchirieri.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity // Transforma clasa in tabela
@Table(name = "Asigurari") // Numele tabelei din SQL
public class Asigurare {

    @Id // Cheia primara
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment
    @Column(name = "AsigurareID")
    private Integer asigurareID;

    @Column(name = "MasinaID")
    private Integer masinaID; // Legatura cu masina (foreign key logic)

    @Column(name = "TipAsigurare")
    private String tipAsigurare;

    @Column(name = "Companie")
    private String companie;

    @Column(name = "NumarPolita", unique = true)
    private String numarPolita;

    @Column(name = "DataInceput")
    private LocalDate dataInceput;

    @Column(name = "DataSfarsit")
    private LocalDate dataSfarsit;

    public Asigurare() {}

    public Asigurare(Integer masinaID, String tipAsigurare, String companie, String numarPolita, LocalDate dataInceput, LocalDate dataSfarsit) {
        this.masinaID = masinaID;
        this.tipAsigurare = tipAsigurare;
        this.companie = companie;
        this.numarPolita = numarPolita;
        this.dataInceput = dataInceput;
        this.dataSfarsit = dataSfarsit;
    }

    public Integer getAsigurareID() { return asigurareID; }
    public void setAsigurareID(Integer asigurareID) { this.asigurareID = asigurareID; }

    public Integer getMasinaID() { return masinaID; }
    public void setMasinaID(Integer masinaID) { this.masinaID = masinaID; }

    public String getTipAsigurare() { return tipAsigurare; }
    public void setTipAsigurare(String tipAsigurare) { this.tipAsigurare = tipAsigurare; }

    public String getCompanie() { return companie; }
    public void setCompanie(String companie) { this.companie = companie; }

    public String getNumarPolita() { return numarPolita; }
    public void setNumarPolita(String numarPolita) { this.numarPolita = numarPolita; }

    public LocalDate getDataInceput() { return dataInceput; }
    public void setDataInceput(LocalDate dataInceput) { this.dataInceput = dataInceput; }

    public LocalDate getDataSfarsit() { return dataSfarsit; }
    public void setDataSfarsit(LocalDate dataSfarsit) { this.dataSfarsit = dataSfarsit; }

    @Override
    public String toString() {
        return "Asigurare [ID=" + asigurareID + ", Tip=" + tipAsigurare + ", Expira=" + dataSfarsit + "]";
    }
}