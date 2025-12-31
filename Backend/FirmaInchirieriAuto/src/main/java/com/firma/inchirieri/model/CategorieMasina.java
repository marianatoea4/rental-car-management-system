/** Clasa pentru definirea categoriilor de masini (Nomenclator).
 * Mapeaza tabela 'CategoriiMasini'.
 * Ex: SUV, Sedan, Compact, Sport.
 *
 * @author Toea Mariana
 * @version 20 Decembrie 2025
 */

package com.firma.inchirieri.model;

import jakarta.persistence.*;

@Entity
@Table(name = "CategoriiMasini")
public class CategorieMasina {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CategorieID")
    private Integer categorieID;

    @Column(name = "Denumire", nullable = false, unique = true)
    private String denumire;

    @Column(name = "Descriere")
    private String descriere;

    public CategorieMasina() {}

    public CategorieMasina(String denumire, String descriere) {
        this.denumire = denumire;
        this.descriere = descriere;
    }

    public Integer getCategorieID() { return categorieID; }
    public void setCategorieID(Integer categorieID) { this.categorieID = categorieID; }
    public String getDenumire() { return denumire; }
    public void setDenumire(String denumire) { this.denumire = denumire; }
    public String getDescriere() { return descriere; }
    public void setDescriere(String descriere) { this.descriere = descriere; }
}