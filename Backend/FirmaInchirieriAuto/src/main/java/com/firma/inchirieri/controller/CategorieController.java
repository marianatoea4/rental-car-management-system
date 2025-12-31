/** Clasa pentru gestionarea categoriilor de masini (ex: SUV, Sedan, Compact).
 * Ofera functionalitati simple de listare si adaugare pentru nomenclatorul de categorii.
 *
 * @author Toea Mariana
 * @version 20 Decembrie 2025
 */

package com.firma.inchirieri.controller;

import com.firma.inchirieri.model.CategorieMasina;
import com.firma.inchirieri.repository.CategorieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException; // <--- IMPORT OBLIGATORIU
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.regex.Pattern;

@RestController // Indica faptul ca aceasta clasa raspunde cu date JSON la cereri HTTP
@RequestMapping("/api/categorii") // Ruta de baza
@CrossOrigin(origins = "http://localhost:5173")
public class CategorieController {

    @Autowired
    private CategorieRepository repo;

    // Lista tuturor categoriilor disponibile
    // Folosite pentru popularea dropdown-urile din formulare
    @GetMapping
    public List<CategorieMasina> getAll() {
        return repo.findAllNative();
    }

    // Adaugare categorie noua
    @PostMapping
    public ResponseEntity<?> add(@RequestBody CategorieMasina c) {
        try {
            // Validare simpla in controller

            /// validare denumire
            String denumireCurata = (c.getDenumire() != null) ? c.getDenumire().trim() : ""; // curat spatiile inutile
            // numele categoriei este obligatoriu
            if (denumireCurata.isEmpty()) {
                return ResponseEntity.badRequest().body("Numele categoriei este obligatoriu!");
            }

            // categoria trebuie sa aiba mai mult de 3 caractere si mai putin de 50
            if (denumireCurata.length() < 3) {
                return ResponseEntity.badRequest().body("Numele categoriei trebuie să aibă minim 3 caractere!");
            }

            if (denumireCurata.length() > 50) {
                return ResponseEntity.badRequest().body("Numele categoriei trebuie să aibă maxim 50 de caractere!");
            }

            // doar litere, cifre, spatii si cratima
            if (!Pattern.matches("^[a-zA-Z0-9 -]+$", denumireCurata)) {
                return ResponseEntity.badRequest().body("Numele categoriei conține caractere invalide! Folosiți doar litere, cifre și cratimă.");
            }

            /// validare descriere
            if (c.getDescriere() != null && c.getDescriere().length() > 255) {
                return ResponseEntity.badRequest().body("Descrierea este prea lungă! (Maxim 250 caractere)");
            }

            // Inserare categorie noua
            repo.insertNative(c.getDenumire(), c.getDescriere());
            return ResponseEntity.ok("Categorie adăugată!");
        } catch (DataIntegrityViolationException e) {
            // Aici prind duplicatul - constrangere Unique din baza de date
            return ResponseEntity.badRequest().body("Categoria '" + c.getDenumire() + "' există deja!");
        } catch (Exception e) {
            // Alte erori neprevazute
            return ResponseEntity.internalServerError().body("Eroare internă la salvare!");
        }
    }
}