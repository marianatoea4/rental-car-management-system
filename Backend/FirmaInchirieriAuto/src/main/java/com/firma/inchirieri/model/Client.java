/** Clasa care defineste entitatea Client (Model).
 * Mapeaza tabela 'Clienti' din baza de date.
 * Contine datele personale si de contact ale clientilor care inchiriaza masini.
 *
 * @author Toea Mariana
 * @version 20 Decembrie 2025
 */
package com.firma.inchirieri.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity // aceasta clasa corespunde unei tabele
@Table(name = "Clienti") // specific numele tabelului din sql server
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ClientID")
    private Integer clientID;

    @Column(name = "Nume") private String nume; // maparea coloanelor
    @Column(name = "Prenume") private String prenume;
    @Column(name = "CNP", unique = true) private String cnp;
    @Column(name = "DataNasterii") private LocalDate dataNasterii;
    @Column(name = "Email", unique = true) private String email;
    @Column(name = "NumarTelefon") private String numarTelefon; // Corectat conform SQL

    // Adresa
    @Column(name = "Strada") private String strada;
    @Column(name = "Numar") private String numar;
    @Column(name = "Oras") private String oras;
    @Column(name = "Judet") private String judet;
    @Column(name = "Sector") private String sector;
    @Column(name = "Tara") private String tara;

    public Client() {}

    // getters si setters pentru toate campurile
    public Integer getClientID() { return clientID; }
    public void setClientID(Integer clientID) { this.clientID = clientID; }
    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }
    public String getPrenume() { return prenume; }
    public void setPrenume(String prenume) { this.prenume = prenume; }
    public String getCnp() { return cnp; }
    public void setCnp(String cnp) { this.cnp = cnp; }
    public LocalDate getDataNasterii() { return dataNasterii; }
    public void setDataNasterii(LocalDate dataNasterii) { this.dataNasterii = dataNasterii; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNumarTelefon() { return numarTelefon; }
    public void setNumarTelefon(String numarTelefon) { this.numarTelefon = numarTelefon; }
    public String getStrada() { return strada; }
    public void setStrada(String strada) { this.strada = strada; }
    public String getNumar() { return numar; }
    public void setNumar(String numar) { this.numar = numar; }
    public String getOras() { return oras; }
    public void setOras(String oras) { this.oras = oras; }
    public String getJudet() { return judet; }
    public void setJudet(String judet) { this.judet = judet; }
    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }
    public String getTara() { return tara; }
    public void setTara(String tara) { this.tara = tara; }
}
