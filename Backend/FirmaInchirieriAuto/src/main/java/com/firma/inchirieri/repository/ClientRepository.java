/** Interfata Repository pentru entitatea Client.
 * Gestioneaza operatiunile SQL pentru tabelul 'Clienti'.
 *
 * @author Toea Mariana
 * @version 29 Decembrie 2025
 */

package com.firma.inchirieri.repository;
import com.firma.inchirieri.model.Client;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

// repository vorbeste direct cu baza de date
// controller-ul sau service-ul nu scriu sql, ele ii cer repository-ului
@Repository
public interface ClientRepository extends JpaRepository<Client, Integer> {

    @Query(value = "SELECT * FROM Clienti ORDER BY Nume ASC", nativeQuery = true)
    List<Client> findAllSortedByNameAsc();


    @Query(value = "SELECT * FROM Clienti ORDER BY Nume DESC", nativeQuery = true)
    List<Client> findAllSortedByNameDesc();

    @Query(value = "SELECT * FROM Clienti WHERE Nume LIKE %:term% OR Prenume LIKE %:term%", nativeQuery = true)
    List<Client> searchByName(@Param("term") String term);

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO Clienti (Nume, Prenume, CNP, DataNasterii, Email, NumarTelefon, 
                             Strada, Numar, Oras, Judet, Sector, Tara) 
        VALUES (:nume, :prenume, :cnp, :dataNasterii, :email, :telefon, 
                :strada, :nr, :oras, :judet, :sector, :tara)
    """, nativeQuery = true)
    void insertNative(@Param("nume") String nume, @Param("prenume") String prenume,
                      @Param("cnp") String cnp, @Param("dataNasterii") LocalDate dataNasterii,
                      @Param("email") String email, @Param("telefon") String telefon,
                      @Param("strada") String strada, @Param("nr") String nr,
                      @Param("oras") String oras, @Param("judet") String judet,
                      @Param("sector") String sector, @Param("tara") String tara);

    /*
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM Clienti WHERE ClientID = :id", nativeQuery = true)
    void deleteNative(@Param("id") int id); */
    @Modifying
    @Transactional
    @Query(value = """
        
        DELETE FROM Plati WHERE InchiriereID IN (SELECT InchiriereID FROM Inchirieri WHERE ClientID = :id);
      
        DELETE FROM Inchirieri WHERE ClientID = :id;
       
        UPDATE Utilizatori SET ClientID = NULL WHERE ClientID = :id;
     
        DELETE FROM Clienti WHERE ClientID = :id;
    """, nativeQuery = true)
    void deleteNative(@Param("id") int id);

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE Clienti 
        SET Nume = :nume, Prenume = :prenume, Email = :email, NumarTelefon = :telefon,
            Strada = :strada, Numar = :numar, Oras = :oras, Judet = :judet, 
            Sector = :sector, Tara = :tara
        WHERE ClientID = :id
    """, nativeQuery = true)
    void updateProfilNative(@Param("id") int id,
                            @Param("nume") String nume, @Param("prenume") String prenume,
                            @Param("email") String email, @Param("telefon") String telefon,
                            @Param("strada") String strada, @Param("numar") String numar,
                            @Param("oras") String oras, @Param("judet") String judet,
                            @Param("sector") String sector, @Param("tara") String tara);
}