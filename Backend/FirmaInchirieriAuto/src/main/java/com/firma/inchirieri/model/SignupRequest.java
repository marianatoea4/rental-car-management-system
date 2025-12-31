/** Clasa de tip DTO (Data Transfer Object) folosita la Inregistrare (Signup).
 * Nu este o entitate (tabela) in baza de date.
 * Rolul ei este sa transporte datele combinate (Cont + Date Personale) din formularul React catre Controller.
 *
 * @author Toea Mariana
 * @version 22 Noiembrie 2025
 */

package com.firma.inchirieri.model;

import java.util.Date;

public class SignupRequest {
    private String email;
    private String parola;


    private String nume;
    private String prenume;
    private String cnp;
    private Date dataNasterii;
    private String numarTelefon;
    private String strada;
    private String numar;
    private String oras;
    private String judet;
    private String sector;
    private String tara;

    public SignupRequest() {}

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getParola() { return parola; }
    public void setParola(String parola) { this.parola = parola; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public String getPrenume() { return prenume; }
    public void setPrenume(String prenume) { this.prenume = prenume; }

    public String getCnp() { return cnp; }
    public void setCnp(String cnp) { this.cnp = cnp; }

    public Date getDataNasterii() { return dataNasterii; }
    public void setDataNasterii(Date dataNasterii) { this.dataNasterii = dataNasterii; }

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
