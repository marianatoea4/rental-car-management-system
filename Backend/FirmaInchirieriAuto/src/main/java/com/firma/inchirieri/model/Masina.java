/** Clasa care defineste entitatea Masina (Model).
 * Mapeaza tabela 'Masini' din baza de date.
 * Aceasta este entitatea centrala a aplicatiei.
 *
 * @author Toea Mariana
 * @version 29 Decembrie 2025
 */

package com.firma.inchirieri.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Masini") // Numele exact din SQL Server
public class Masina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MasinaID")
    private Integer masinaID;

    @Column(name = "CategorieID", nullable = false)
    private Integer categorieID;

    @Column(name = "Marca", nullable = false)
    private String marca;

    @Column(name = "Model", nullable = false)
    private String model;

    @Column(name = "AnFabricatie", nullable = false)
    private Integer anFabricatie;

    @Column(name = "NumarInmatriculare", nullable = false, unique = true)
    private String numarInmatriculare;

    @Column(name = "PretZi", nullable = false)
    private BigDecimal pretZi;

    // constructor gol obligatoriu pentru JPA
    public Masina() {}

    // constructor cu parametri
    public Masina(Integer categorieID, String marca, String model, Integer anFabricatie, String numarInmatriculare, BigDecimal pretZi) {
        this.categorieID = categorieID;
        this.marca = marca;
        this.model = model;
        this.anFabricatie = anFabricatie;
        this.numarInmatriculare = numarInmatriculare;
        this.pretZi = pretZi;
    }

    public Integer getMasinaID() { return masinaID; }
    public void setMasinaID(Integer masinaID) { this.masinaID = masinaID; }

    public Integer getCategorieID() { return categorieID; }
    public void setCategorieID(Integer categorieID) { this.categorieID = categorieID; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getAnFabricatie() { return anFabricatie; }
    public void setAnFabricatie(Integer anFabricatie) { this.anFabricatie = anFabricatie; }

    public String getNumarInmatriculare() { return numarInmatriculare; }
    public void setNumarInmatriculare(String numarInmatriculare) { this.numarInmatriculare = numarInmatriculare; }

    public BigDecimal getPretZi() { return pretZi; }
    public void setPretZi(BigDecimal pretZi) { this.pretZi = pretZi; }
}
