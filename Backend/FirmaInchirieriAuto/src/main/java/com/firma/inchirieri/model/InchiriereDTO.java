/** Interfata de tip Proiectie (Projection) pentru afisarea datelor despre Inchirieri.
 * Actioneaza ca un DTO (Data Transfer Object).
 * Mapeaza rezultatele interogarilor SQL complexe (JOIN intre Inchirieri, Clienti, Masini, Angajati).
 *
 * @author Toea Mariana
 * @version 30 Decembrie 2025
 */

package com.firma.inchirieri.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// aceasta nu este o clasa, ci o interfata
// Spring Boot va crea automat o clasa in spate care implementeaza aceste metode
// si le va umple cu datele venite din SQL.
public interface InchiriereDTO {
    Integer getInchiriereID();
    String getNumeClient();
    String getPrenumeClient();
    String getMarca();
    String getModel();
    String getNumarInmatriculare();
    LocalDateTime getDataInceput();
    LocalDateTime getDataFinal();
    BigDecimal getPretTotal();
    String getStatus();
    String getNumeAngajat(); // Poate fi null daca AngajatID e null
}