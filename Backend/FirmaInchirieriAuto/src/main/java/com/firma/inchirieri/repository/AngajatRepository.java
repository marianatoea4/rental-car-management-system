/** Interfata Repository pentru entitatea Angajat.
 * Contine interogari SQL Native (CRUD manual).
 *
 * @author Toea Mariana
 * @version 26 Decembrie 2025
 */

package com.firma.inchirieri.repository;

import com.firma.inchirieri.model.Angajat;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface AngajatRepository extends JpaRepository<Angajat, Integer> {

    @Query(value = "SELECT * FROM Angajati ORDER BY Nume ASC", nativeQuery = true)
    List<Angajat> findAllSortedByNameAsc();

    @Query(value = "SELECT * FROM Angajati ORDER BY Nume DESC", nativeQuery = true)
    List<Angajat> findAllSortedByNameDesc();

    @Query(value = "SELECT * FROM Angajati WHERE Nume LIKE %:term% OR Prenume LIKE %:term%", nativeQuery = true)
    List<Angajat> searchByName(@Param("term") String term);

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO Angajati (SuperiorID, Nume, Prenume, Functie, DataAngajarii, CNP, Sex, 
                              DataNasterii, Email, NumarTelefon, Strada, Numar, Oras, 
                              Judet, Sector, Tara, Salariu) 
        VALUES (:superiorId, :nume, :prenume, :functie, :dataAngajarii, :cnp, :sex, 
                :dataNasterii, :email, :telefon, :strada, :nr, :oras, 
                :judet, :sector, :tara, :salariu)
    """, nativeQuery = true)
    void insertNative(@Param("superiorId") Integer superiorId, @Param("nume") String nume,
                      @Param("prenume") String prenume, @Param("functie") String functie,
                      @Param("dataAngajarii") LocalDate dataAngajarii, @Param("cnp") String cnp,
                      @Param("sex") String sex, @Param("dataNasterii") LocalDate dataNasterii,
                      @Param("email") String email, @Param("telefon") String telefon,
                      @Param("strada") String strada, @Param("nr") String nr,
                      @Param("oras") String oras, @Param("judet") String judet,
                      @Param("sector") String sector, @Param("tara") String tara,
                      @Param("salariu") BigDecimal salariu);

    /*
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM Angajati WHERE AngajatID = :id", nativeQuery = true)
    void deleteNative(@Param("id") int id); */
    @Modifying
    @Transactional
    @Query(value = """

        UPDATE Inchirieri SET AngajatID = NULL WHERE AngajatID = :id;
       
        UPDATE Utilizatori SET AngajatID = NULL WHERE AngajatID = :id;
        
        DELETE FROM Angajati WHERE AngajatID = :id;
    """, nativeQuery = true)
    void deleteNative(@Param("id") int id);
}
