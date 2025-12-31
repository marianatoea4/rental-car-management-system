/** Clasa care defineste entitatea Inchiriere (Tranzactia principala).
 * Mapeaza tabela 'Inchirieri'.
 * Leaga un Client de o Masina pentru o perioada de timp determinata (DataInceput - DataFinal).
 *
 * @author Toea Mariana
 * @version 29 Decembrie 2025
 */

package com.firma.inchirieri.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Inchirieri")
public class Inchiriere {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "InchiriereID")
    private Integer inchiriereID;

    @Column(name = "AngajatID") private Integer angajatID;

    @Column(name = "ClientID") private Integer clientID;
    @Column(name = "MasinaID") private Integer masinaID;

    @Column(name = "DataInceput") private LocalDateTime dataInceput;
    @Column(name = "DataFinal") private LocalDateTime dataFinal;


    @Column(name = "PretTotal") private BigDecimal pretTotal;
    @Column(name = "Status") private String status; // 'Activ' sau 'Finalizat'

    public Inchiriere() {}

    // Getters si Setters
    public Integer getInchiriereID() { return inchiriereID; }
    public void setInchiriereID(Integer id) { this.inchiriereID = id; }
    public Integer getAngajatID() { return angajatID; }
    public void setAngajatID(Integer id) { this.angajatID = id; }
    public Integer getClientID() { return clientID; }
    public void setClientID(Integer id) { this.clientID = id; }
    public Integer getMasinaID() { return masinaID; }
    public void setMasinaID(Integer id) { this.masinaID = id; }
    public LocalDateTime getDataInceput() { return dataInceput; }
    public void setDataInceput(LocalDateTime date) { this.dataInceput = date; }
    public LocalDateTime getDataFinal() { return dataFinal; }
    public void setDataFinal(LocalDateTime date) { this.dataFinal = date; }
    public BigDecimal getPretTotal() { return pretTotal; }
    public void setPretTotal(BigDecimal pret) { this.pretTotal = pret; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}