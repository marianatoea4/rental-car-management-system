/** Interfata de tip Proiectie (Projection) pentru afisarea masinilor.
 * Actioneaza ca un DTO (Data Transfer Object).
 * Include toate datele masinii, plus numele categoriei (rezultat din JOIN-ul cu tabela CategoriiMasini).
 *
 * @author Toea Mariana
 * @version 29 Decembrie 2025
 */

package com.firma.inchirieri.model;

import java.math.BigDecimal;

// Aceasta clasa este "forma" datelor pe care le trimitem la Frontend
// Contine tot ce are masina, plus numele categoriei (SQL JOIN)
public interface MasinaDTO {
    Integer getMasinaID();
    Integer getCategorieID();
    String getMarca();
    String getModel();
    Integer getAnFabricatie();
    String getNumarInmatriculare();
    BigDecimal getPretZi();
    String getNumeCategorie(); // asta vine din tabelul CategoriiMasini
}