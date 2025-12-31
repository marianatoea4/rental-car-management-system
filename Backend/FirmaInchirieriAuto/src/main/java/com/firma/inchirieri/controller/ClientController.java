/** Clasa pentru gestionarea operatiunilor CRUD asupra clientilor.
 * Include validari specifice.
 *
 * @author Toea Mariana
 * @version 20 Decembrie 2025
 */

package com.firma.inchirieri.controller;

import com.firma.inchirieri.model.Client;
import com.firma.inchirieri.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController // Indica faptul ca aceasta clasa raspunde cu date JSON
@RequestMapping("/api/clienti") // Ruta de baza
@CrossOrigin(origins = "http://localhost:5173")
public class ClientController {

    @Autowired
    private ClientService clientService;

    // GET: Returneaza lista cu toti clientii cu optiuni de sortare
    @GetMapping
    public List<Client> getAll(@RequestParam(required = false) String search, @RequestParam(required = false) String sort) {
        return clientService.getClienti(search, sort);
    }

    // POST: adaugare client nou
    @PostMapping
    public ResponseEntity<?> add(@RequestBody Client client) {
        try {
            clientService.adaugaClient(client);
            return ResponseEntity.ok("Client adăugat cu succes!");
        } catch (DataIntegrityViolationException e) {
            // constrangerile SQL - cnp si email unique
            return ResponseEntity.badRequest().body("Eroare: CNP-ul sau email-ul există deja!");
        } catch (IllegalArgumentException e) {
            // validarile din service
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Eroare internă: " + e.getMessage());
        }
    }

    // DELETE: stergere client
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable int id) {
        try {
            clientService.stergeClient(id);
            return ResponseEntity.ok("Client șters!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Nu se poate șterge clientul (posibil are închirieri active).");
        }
    }

    // GET: datele unui singur client (pentru pagina de profil)
    @GetMapping("/{id}")
    public ResponseEntity<?> getClient(@PathVariable int id) {
        try {
            return ResponseEntity.ok(clientService.getClientById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // PUT: actualizare profil
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProfil(@PathVariable int id, @RequestBody Client client) {
        try {
            clientService.updateProfil(id, client);
            return ResponseEntity.ok("Profil actualizat cu succes!");
        } catch (DataIntegrityViolationException e) {
            // constrangere unique - email, cnp-ul nu poate fi schimbat
            return ResponseEntity.badRequest().body("Acest email este deja folosit de altcineva!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}