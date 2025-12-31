/** Interfata Repository pentru entitatea CategorieMasina.
 * Gestioneaza operatiunile SQL pentru tabelul 'CategoriiMasini'.
 *
 * @author Toea Mariana
 * @version 28 Decembrie 2025
 */

package com.firma.inchirieri.repository;

import com.firma.inchirieri.model.CategorieMasina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface CategorieRepository extends JpaRepository<CategorieMasina, Integer> {

    @Query(value = "SELECT * FROM CategoriiMasini ORDER BY Denumire ASC", nativeQuery = true)
    List<CategorieMasina> findAllNative();

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO CategoriiMasini (Denumire, Descriere) VALUES (:denumire, :descriere)", nativeQuery = true)
    void insertNative(@Param("denumire") String denumire, @Param("descriere") String descriere);
}
