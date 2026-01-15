/** Clasa pentru gestionarea procesului de inchiriere (rezervari).
 * Permite crearea de rezervari noi, vizualizarea istoricului si finalizarea inchirierilor active.
 *
 * @author Toea Mariana
 * @version 28 Decembrie 2025
 */

package com.firma.inchirieri.controller;

import com.firma.inchirieri.model.Inchiriere;
import com.firma.inchirieri.model.InchiriereDTO;
import com.firma.inchirieri.service.InchiriereService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // raspunde cu JSON
@RequestMapping("/api/inchirieri") // ruta de baza
@CrossOrigin(origins = "http://localhost:5173")
public class InchiriereController {

    @Autowired private InchiriereService service;

    // lista tuturor inchirierilor, pentru anagajati
    @GetMapping
    public List<InchiriereDTO> getAll(@RequestParam(required = false) String status) {
        return service.getInchirieri(status);
    }

    // creaza o rezervare noua
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Inchiriere inchiriere) {
        try {
            service.creazaInchiriere(inchiriere);
            return ResponseEntity.ok("Închiriere creată cu succes!");
        } catch (Exception e) {
            // erori logice
            return ResponseEntity.badRequest().body("Eroare: " + e.getMessage());
        }
    }

    // finalizare inchiriere activa - manager sau angajat
    // necesita id-ul angajatului care proceseaza retur-ul - se face update la tabela Inchirieri, id-ul anagajatului din null devine id-ul angajatului care a finalizat rezervarea
    @PutMapping("/{id}/finalizeaza")
    public ResponseEntity<?> finalizeaza(@PathVariable int id, @RequestHeader("X-User-ID") int angajatId) {
        try {
            service.finalizeaza(id, angajatId); // genereaza automat si plata
            return ResponseEntity.ok("Închiriere finalizată și plată înregistrată!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // istoricul inchirierilor pentru un client
    @GetMapping("/client/{id}")
    public List<InchiriereDTO> getIstoricByClient(@PathVariable int id) {
        return service.getIstoricClient(id);
    }
}