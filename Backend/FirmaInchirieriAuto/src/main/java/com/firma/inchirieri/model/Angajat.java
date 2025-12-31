/** Clasa care defineste entitatea Angajat (Model).
 * Mapeaza tabela 'Angajati' din baza de date SQL Server.
 * Fiecare instanta a acestei clase reprezinta un rand in tabel.
 *
 * @author Toea Mariana
 * @version 21 Decembrie 2025
 */

package com.firma.inchirieri.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity // spune lui spring ca aceasta clasa este o tabela in baza de date
@Table(name = "Angajati") // numele exact al tabelului
public class Angajat {
    @Id // primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-increment, baza de date se ocupa de generarea id-ului
    @Column(name = "AngajatID") private Integer angajatID;

    @Column(name = "SuperiorID") private Integer superiorID; // poate fi null (ex: seful)
    @Column(name = "Nume") private String nume;
    @Column(name = "Prenume") private String prenume;
    @Column(name = "Functie") private String functie; // MANAGER, AGENT etc.
    @Column(name = "DataAngajarii") private LocalDate dataAngajarii;
    @Column(name = "CNP", unique = true) private String cnp;
    @Column(name = "Sex") private String sex; // 'M' sau 'F'
    @Column(name = "DataNasterii") private LocalDate dataNasterii;
    @Column(name = "Email", unique = true) private String email;
    @Column(name = "NumarTelefon") private String numarTelefon;

    // adresa
    @Column(name = "Strada") private String strada;
    @Column(name = "Numar") private String numar;
    @Column(name = "Oras") private String oras;
    @Column(name = "Judet") private String judet;
    @Column(name = "Sector") private String sector;
    @Column(name = "Tara") private String tara;
    @Column(name = "Salariu") private BigDecimal salariu;

    // constructor fara parametri
    public Angajat() {}

    // setters si getters
    public Integer getAngajatID() { return angajatID; }
    public void setAngajatID(Integer angajatID) { this.angajatID = angajatID; }

    public Integer getSuperiorID() { return superiorID; }
    public void setSuperiorID(Integer superiorID) { this.superiorID = superiorID; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public String getPrenume() { return prenume; }
    public void setPrenume(String prenume) { this.prenume = prenume; }

    public String getFunctie() { return functie; }
    public void setFunctie(String functie) { this.functie = functie; }

    public LocalDate getDataAngajarii() { return dataAngajarii; }
    public void setDataAngajarii(LocalDate dataAngajarii) { this.dataAngajarii = dataAngajarii; }

    public String getCnp() { return cnp; }
    public void setCnp(String cnp) { this.cnp = cnp; }

    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }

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

    public BigDecimal getSalariu() { return salariu; }
    public void setSalariu(BigDecimal salariu) { this.salariu = salariu; }
}