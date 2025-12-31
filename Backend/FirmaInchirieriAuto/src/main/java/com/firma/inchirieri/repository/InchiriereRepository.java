/** Interfata Repository pentru entitatea Inchiriere.
 * @author Toea Mariana
 * @version 29 Decembrie 2025
 */
package com.firma.inchirieri.repository;

import com.firma.inchirieri.model.Inchiriere;
import com.firma.inchirieri.model.InchiriereDTO;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InchiriereRepository extends JpaRepository<Inchiriere, Integer> {

    @Query(value = """
        SELECT i.InchiriereID, c.Nume AS NumeClient, c.Prenume AS PrenumeClient,
               m.Marca, m.Model, m.NumarInmatriculare,
               i.DataInceput, i.DataFinal, i.PretTotal, i.Status,
               a.Nume AS NumeAngajat
        FROM Inchirieri i
        INNER JOIN Clienti c ON i.ClientID = c.ClientID
        INNER JOIN Masini m ON i.MasinaID = m.MasinaID
        LEFT JOIN Angajati a ON i.AngajatID = a.AngajatID
        WHERE (:status IS NULL OR i.Status = :status)
        ORDER BY 
            CASE WHEN i.Status = 'Activ' THEN 1 ELSE 2 END, -- Activele primele
            i.DataInceput DESC
    """, nativeQuery = true)
    List<InchiriereDTO> findInchirieriDetaliate(@Param("status") String status);

    @Query(value = """
        SELECT COUNT(*) FROM Masini m
        WHERE m.MasinaID = :masinaId
        AND m.MasinaID NOT IN (
            SELECT sub.MasinaID FROM Inchirieri sub
            WHERE sub.Status = 'Activ'
            AND (
                (sub.DataInceput BETWEEN :start AND :end) OR 
                (sub.DataFinal BETWEEN :start AND :end) OR
                (:start BETWEEN sub.DataInceput AND sub.DataFinal)
            )
        )
    """, nativeQuery = true)
    int verificaDisponibilitate(@Param("masinaId") int masinaId,
                                @Param("start") LocalDateTime start,
                                @Param("end") LocalDateTime end);


    @Modifying
    @Transactional
    @Query(value = "UPDATE Inchirieri SET Status = 'Finalizat', AngajatID = :angajatId WHERE InchiriereID = :id", nativeQuery = true)
    void finalizeazaSiAsigneazaAngajat(@Param("id") int id, @Param("angajatId") int angajatId);

    @Query(value = """
        SELECT i.InchiriereID, c.Nume AS NumeClient, c.Prenume AS PrenumeClient,
               m.Marca, m.Model, m.NumarInmatriculare,
               i.DataInceput, i.DataFinal, i.PretTotal, i.Status,
               a.Nume AS NumeAngajat
        FROM Inchirieri i
        INNER JOIN Clienti c ON i.ClientID = c.ClientID
        INNER JOIN Masini m ON i.MasinaID = m.MasinaID
        LEFT JOIN Angajati a ON i.AngajatID = a.AngajatID
        WHERE i.ClientID = :clientId
        ORDER BY i.DataInceput DESC
    """, nativeQuery = true)
    List<InchiriereDTO> findIstoricClient(@Param("clientId") int clientId);


    // STATISTICA 1: Venit total generat (SUM)
    @Query(value = "SELECT COALESCE(SUM(PretTotal), 0) FROM Inchirieri WHERE Status = 'Finalizat'", nativeQuery = true)
    BigDecimal calculateVenitTotal();

    // STATISTICA 2: Top 3 cele mai inchiriate masini (complexa: JOIN + GROUP BY + ORDER BY + TOP)
    @Query(value = """
        SELECT TOP 3 CONCAT(m.Marca, ' ', m.Model) as Masina, COUNT(i.InchiriereID) as NrInchirieri
        FROM Inchirieri i
        JOIN Masini m ON i.MasinaID = m.MasinaID
        GROUP BY m.Marca, m.Model
        ORDER BY NrInchirieri DESC
    """, nativeQuery = true)
    List<Object[]> findTopMasiniInchiriate();

    // STATISTICA 3: Venituri pe categorii (complexa: JOIN Multiplu + GROUP BY)
    @Query(value = """
        SELECT c.Denumire, SUM(i.PretTotal) as Venit
        FROM Inchirieri i
        JOIN Masini m ON i.MasinaID = m.MasinaID
        JOIN CategoriiMasini c ON m.CategorieID = c.CategorieID
        WHERE i.Status = 'Finalizat'
        GROUP BY c.Denumire
    """, nativeQuery = true)
    List<Object[]> findVenitPeCategorii();

    // Numarul de inchirieri active
    @Query(value = "SELECT COUNT(*) FROM Inchirieri WHERE Status = 'Activ'", nativeQuery = true)
    int countInchirieriActive();

    // Numar total rezervari ale unui client
    @Query(value = "SELECT COUNT(*) FROM Inchirieri WHERE ClientID = :clientId", nativeQuery = true)
    int countTotalByClient(@Param("clientId") int clientId);

    // Numar rezervari active ale unui client
    @Query(value = "SELECT COUNT(*) FROM Inchirieri WHERE ClientID = :clientId AND Status = 'Activ'", nativeQuery = true)
    int countActiveByClient(@Param("clientId") int clientId);
}