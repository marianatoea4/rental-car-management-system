/** Interfata Repository pentru entitatea Masina.
 * @author Toea Mariana
 * @version 29 Decembrie 2025
 */
package com.firma.inchirieri.repository;

import com.firma.inchirieri.model.Masina;
import com.firma.inchirieri.model.MasinaDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface MasinaRepository extends JpaRepository<Masina, Integer> {

    @Query(value = """
        SELECT m.MasinaID, m.CategorieID, m.Marca, m.Model, m.AnFabricatie, 
               m.NumarInmatriculare, m.PretZi, c.Denumire AS NumeCategorie
        FROM Masini m
        INNER JOIN CategoriiMasini c ON m.CategorieID = c.CategorieID
        ORDER BY m.Marca ASC
    """, nativeQuery = true)
    List<MasinaDTO> findAllMasiniCuCategorii();

    // SORTARI
    @Query(value = """
        SELECT m.MasinaID, m.CategorieID, m.Marca, m.Model, m.AnFabricatie, 
               m.NumarInmatriculare, m.PretZi, c.Denumire AS NumeCategorie
        FROM Masini m
        INNER JOIN CategoriiMasini c ON m.CategorieID = c.CategorieID
        ORDER BY m.PretZi ASC
    """, nativeQuery = true)
    List<MasinaDTO> findAllMasiniSortedByPriceAsc();

    @Query(value = """
        SELECT m.MasinaID, m.CategorieID, m.Marca, m.Model, m.AnFabricatie, 
               m.NumarInmatriculare, m.PretZi, c.Denumire AS NumeCategorie
        FROM Masini m
        INNER JOIN CategoriiMasini c ON m.CategorieID = c.CategorieID
        ORDER BY m.PretZi DESC
    """, nativeQuery = true)
    List<MasinaDTO> findAllMasiniSortedByPriceDesc();

    // FILTRARE DISPONIBILITATE (DTO)
    @Query(value = """
        SELECT m.MasinaID, m.CategorieID, m.Marca, m.Model, m.AnFabricatie, 
               m.NumarInmatriculare, m.PretZi, c.Denumire AS NumeCategorie
        FROM Masini m
        INNER JOIN CategoriiMasini c ON m.CategorieID = c.CategorieID
        WHERE m.MasinaID NOT IN (
            SELECT i.MasinaID FROM Inchirieri i
            WHERE i.Status = 'Activ'
        )
        ORDER BY m.Marca ASC
    """, nativeQuery = true)
    List<MasinaDTO> findMasiniDisponibile();

    // MODIFICARI DATE (INSERT, UPDATE, DELETE)
    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO Masini (CategorieID, Marca, Model, AnFabricatie, NumarInmatriculare, PretZi)
        VALUES (:categorieId, :marca, :model, :an, :nrInmatriculare, :pret)
    """, nativeQuery = true)
    void insertMasinaNative(@Param("categorieId") int categorieId,
                            @Param("marca") String marca,
                            @Param("model") String model,
                            @Param("an") int an,
                            @Param("nrInmatriculare") String nrInmatriculare,
                            @Param("pret") BigDecimal pret);

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE Masini 
        SET CategorieID = :categorieId, Marca = :marca, Model = :model, 
            AnFabricatie = :an, NumarInmatriculare = :nrInmatriculare, PretZi = :pret
        WHERE MasinaID = :id
    """, nativeQuery = true)
    void updateMasinaNative(@Param("id") int id,
                            @Param("categorieId") int categorieId,
                            @Param("marca") String marca,
                            @Param("model") String model,
                            @Param("an") int an,
                            @Param("nrInmatriculare") String nrInmatriculare,
                            @Param("pret") BigDecimal pret);

    /*
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM Masini WHERE MasinaID = :id", nativeQuery = true)
    void deleteMasinaNative(@Param("id") int id); */
    @Modifying
    @Transactional
    @Query(value = """
        
        DELETE FROM Plati 
        WHERE InchiriereID IN (SELECT InchiriereID FROM Inchirieri WHERE MasinaID = :id);

        
        DELETE FROM Inchirieri WHERE MasinaID = :id;

        
        DELETE FROM Asigurari WHERE MasinaID = :id;

        
        DELETE FROM Masini WHERE MasinaID = :id;
    """, nativeQuery = true)
    void deleteMasinaNative(@Param("id") int id);

    // interogare complexa
    // gaseste masinile care au asigurarea expirata sau expira in urmatoarele 30 de zile
    @Query(value = """
        SELECT m.Marca, m.Model, m.NumarInmatriculare, a.DataSfarsit as ExpirareAsigurare, a.Companie
        FROM Masini m
        JOIN Asigurari a ON m.MasinaID = a.MasinaID
        WHERE a.DataSfarsit < DATEADD(day, 30, GETDATE())
        ORDER BY a.DataSfarsit ASC
    """, nativeQuery = true)
    List<Object[]> findMasiniCuAsigurareExpirata();


    // cauta masini sub un anumit pret, dintr-o categorie optionala, care nu sunt inchiriate acum
    @Query(value = """
        SELECT * FROM Masini m
        WHERE m.PretZi <= :bugetMax
        AND (:categorieId IS NULL OR m.CategorieID = :categorieId)
        AND m.MasinaID NOT IN (
            SELECT i.MasinaID FROM Inchirieri i WHERE i.Status = 'Activ'
        )
        ORDER BY m.PretZi DESC
    """, nativeQuery = true)
    List<Masina> findMasiniRecomandate(@Param("bugetMax") double bugetMax,
                                       @Param("categorieId") Integer categorieId);

    // numara masinile care nu sunt in inchirieri active
    @Query(value = """
        SELECT COUNT(*) FROM Masini m 
        WHERE m.MasinaID NOT IN (SELECT MasinaID FROM Inchirieri WHERE Status = 'Activ')
    """, nativeQuery = true)
    int countMasiniDisponibileTotal();


    @Query(value = """
        SELECT m.MasinaID, m.CategorieID, m.Marca, m.Model, m.AnFabricatie, 
               m.NumarInmatriculare, m.PretZi, c.Denumire AS NumeCategorie
        FROM Masini m
        INNER JOIN CategoriiMasini c ON m.CategorieID = c.CategorieID
        WHERE m.MasinaID NOT IN (
            SELECT i.MasinaID 
            FROM Inchirieri i 
            WHERE i.DataInceput > DATEADD(month, -:luni, GETDATE())
        )
        ORDER BY m.PretZi DESC
    """, nativeQuery = true)
    List<MasinaDTO> findMasiniNeutilizate(@Param("luni") int luni);
}