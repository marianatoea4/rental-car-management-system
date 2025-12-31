/** Clasa pentru gestionarea cererilor web (HTTP) legate de angajati.
 * Actioneaza ca un intermediar intre interfata grafica (REACT) si logica din spate (Service).
 *
 * @author Toea Mariana
 * @version 20 Decembrie 2025
 */

package com.firma.inchirieri.controller;

import com.firma.inchirieri.model.Angajat;
import com.firma.inchirieri.service.AngajatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController // Spune aplicatiei ca aceasta clasa gestioneaza cereri web si raspunde cu date JSON
@RequestMapping("/api/angajati") // Defineste adresa de baza
@CrossOrigin(origins = "http://localhost:5173") // Permite aplicatiei REACT sa acceseze acest backend
public class AngajatController {

    // Injectam service-ul
    @Autowired // nu trebuie sa stie cum se creeaza service-ul, doar il foloseste; in loc sa scriem new AngajatService(), spring cauta o instanta deja facuta a serviciului
    private AngajatService angajatService;

    // GET: lista cu toti angajatii
    @GetMapping
    public List<Angajat> getAll(@RequestParam(required = false) String search, @RequestParam(required = false) String sort) {
        return angajatService.getAngajati(search, sort);  // trimitem la service
    }

    // POST: adaugare angajat nou
    @PostMapping
    public ResponseEntity<?> add(@RequestBody Angajat angajat) {
        try {
            // incercam sa adaugam prin service "creierul" unde se afla si validarile
            angajatService.adaugaAngajat(angajat);
            return ResponseEntity.ok("Angajat adăugat cu succes!");
        } catch (DataIntegrityViolationException e) {
            // prindem constrangerile SQL, cnp sau email unic, Unique - baza de date
            return ResponseEntity.badRequest().body("Eroare: CNP-ul sau email-ul există deja!");
        } catch (IllegalArgumentException e) {
            // prindem erorile de validare aici, campuri invalide, goale
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            // prindem orice alta eroare neprevazuta
            return ResponseEntity.internalServerError().body("Eroare internă: " + e.getMessage());
        }
    }

    // DELETE: stergere angajat pe baza id-ului
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable int id) {
        try {
            angajatService.stergeAngajat(id);
            return ResponseEntity.ok("Angajat șters!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Nu se poate șterge angajatul!");
        }
    }
}