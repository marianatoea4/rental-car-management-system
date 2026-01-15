/** Clasa pentru gestionarea parcului auto (Masini).
 * Ofera functionalitati de CRUD (pentru Manageri) si de Cautare/Recomandare (pentru Clienti).
 *
 * @author Toea Mariana
 * @version 20 Decembrie 2025
 */

package com.firma.inchirieri.controller;

import com.firma.inchirieri.model.CategorieMasina;
import com.firma.inchirieri.model.Masina;
import com.firma.inchirieri.model.MasinaDTO;
import com.firma.inchirieri.service.MasinaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // raspunde cu JSON
@RequestMapping("/api/masini") // ruta de baza
@CrossOrigin(origins = "http://localhost:5173")
public class MasinaController {

    @Autowired
    private MasinaService masinaService;

    // returneaza lista masinilor cu optiuni de filtrare si sortare
    @GetMapping
    public List<MasinaDTO> getAllMasini(@RequestParam(required = false) String sort, @RequestParam(defaultValue = "false") boolean available) {
        return masinaService.getToateMasinile(sort, available);
    }


    // adaugare masina noua, doar manager/angajat, verificare header
    @PostMapping
    public ResponseEntity<?> addMasina(@RequestBody Masina masina, @RequestHeader("X-User-Role") String rol) {
        try {
            masinaService.adaugaMasina(masina, rol);
            return ResponseEntity.ok("Mașina a fost adăugată cu succes!");
        } catch (DataIntegrityViolationException e) {
            // constrangere unique din baza de date
            return ResponseEntity.badRequest().body("Numărul de înmatriculare există deja!");
        } catch (IllegalArgumentException e) {
            // alte erori de validare
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            // erori de securitate, acces interzis
            return ResponseEntity.status(403).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("A apărut o eroare internă!");
        }
    }

    // actualizare date masina existenta, doar manager/angajat
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMasina(@PathVariable int id, @RequestBody Masina masina, @RequestHeader("X-User-Role") String rol) {
        try {
            masinaService.modificaMasina(id, masina, rol);
            return ResponseEntity.ok("Mașina a fost actualizată!");
        } catch (DataIntegrityViolationException e) {
            // constrangere baza de date - unique
            return ResponseEntity.badRequest().body("Numărul de înmatriculare există deja la o altă mașină!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // stergere masina din parcul auto, doar manager/angajat
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMasina(@PathVariable int id, @RequestHeader("X-User-Role") String rol) {
        try {
            masinaService.stergeMasina(id, rol);
            return ResponseEntity.ok("Mașina a fost ștearsă!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        }
    }

    // recomandari masini pe baza bugetului si categoriei, pentru dashboard-ul clientului
    @GetMapping("/recomandari")
    public List<Masina> getRecomandari(@RequestParam double buget, @RequestParam(required = false) Integer categorieId) {
        return masinaService.getRecomandari(buget, categorieId);
    }

    @GetMapping("/categorii")
    public List<CategorieMasina> getCategorii() {
        return masinaService.getToateCategoriile();
    }
}