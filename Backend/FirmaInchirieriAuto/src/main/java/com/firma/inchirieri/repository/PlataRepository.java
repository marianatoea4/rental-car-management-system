/** Interfata Repository pentru entitatea Plata.
 * @author Toea Mariana
 * @version 29 Decembrie 2025
 */
package com.firma.inchirieri.repository;

import com.firma.inchirieri.model.Plata;
import com.firma.inchirieri.model.PlataDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PlataRepository extends JpaRepository<Plata, Integer> {

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO Plati (InchiriereID, DataPlatii, Suma, MetodaPlata) VALUES (:inchiriereId, GETDATE(), :suma, 'Card')", nativeQuery = true)
    void insertPlata(@Param("inchiriereId") int inchiriereId, @Param("suma") BigDecimal suma);

    @Query(value = """
        SELECT p.PlataID, p.Suma, p.DataPlatii, p.MetodaPlata,
               c.Nume AS NumeClient, c.Prenume AS PrenumeClient,
               m.Marca, m.Model
        FROM Plati p
        INNER JOIN Inchirieri i ON p.InchiriereID = i.InchiriereID
        INNER JOIN Clienti c ON i.ClientID = c.ClientID
        INNER JOIN Masini m ON i.MasinaID = m.MasinaID
        ORDER BY p.DataPlatii DESC
    """, nativeQuery = true)
    List<PlataDTO> findAllPlatiDetaliate();
}