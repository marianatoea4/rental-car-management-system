/** Clasa care defineste entitatea User (Contul de utilizator).
 * Mapeaza tabela 'Utilizatori'.
 * Gestioneaza datele de autentificare (Email, Parola) si Rolul (MANAGER, AGENT, CLIENT).
 * Face legatura cu profilul de Client sau de Angajat.
 *
 * @author Toea Mariana
 * @version 25 Noiembrie 2025
 */

package com.firma.inchirieri.model;

import jakarta.persistence.*;

@Entity // Entitate JPA
@Table(name = "Utilizatori") // Numele tabelei din SQL
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UtilizatorID")
    private Integer utilizatorID;

    @Column(name = "Email", nullable = false, unique = true)
    private String email;

    @Column(name = "Parola", nullable = false)
    private String parola;

    @Column(name = "Rol", nullable = false)
    private String rol;

    @Column(name = "ClientID")
    private Integer clientID; // Null daca userul este Angajat

    @Column(name = "AngajatID")
    private Integer angajatID; // Null daca userul este Client

    public User() {}

    public User(String email, String parola, String rol, Integer clientID, Integer angajatID) {
        this.email = email;
        this.parola = parola;
        this.rol = rol;
        this.clientID = clientID;
        this.angajatID = angajatID;
    }


    public Integer getUtilizatorID() { return utilizatorID; }
    public void setUtilizatorID(Integer utilizatorID) { this.utilizatorID = utilizatorID; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getParola() { return parola; }
    public void setParola(String parola) { this.parola = parola; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Integer getClientID() { return clientID; }
    public void setClientID(Integer clientID) { this.clientID = clientID; }

    public Integer getAngajatID() { return angajatID; }
    public void setAngajatID(Integer angajatID) { this.angajatID = angajatID; }


    // pt. debug
    @Override
    public String toString() {
        return "User [ID=" + utilizatorID + ", Email=" + email + ", Rol=" + rol + "]";
    }
}