/** Interfata de tip Proiectie (Projection) pentru raportul financiar.
 * Actioneaza ca un DTO (Data Transfer Object).
 * Mapeaza rezultatele interogarii complexe care leaga Plata de Client si Masina.
 * Folosit exclusiv in Dashboard-ul Managerului.
 *
 * @author Toea Mariana
 * @version 20 Decembrie 2025
 */

package com.firma.inchirieri.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface PlataDTO {
    Integer getPlataID();
    BigDecimal getSuma();
    LocalDateTime getDataPlatii();
    String getMetodaPlata();
    String getNumeClient();
    String getPrenumeClient();
    String getMarca();
    String getModel();
}