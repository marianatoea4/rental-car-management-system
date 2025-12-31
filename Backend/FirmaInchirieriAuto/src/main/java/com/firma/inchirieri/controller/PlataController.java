/** Clasa pentru gestionarea platilor si a istoricului financiar.
 * Ofera acces la lista de plati exclusiv pentru MANAGER.
 *
 * @author Toea Mariana
 * @version 29 Decembrie 2025
 */

package com.firma.inchirieri.controller;

import com.firma.inchirieri.model.PlataDTO;
import com.firma.inchirieri.repository.PlataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/plati")
@CrossOrigin(origins = "http://localhost:5173")
public class PlataController {

    @Autowired private PlataRepository repo;

    @GetMapping
    public List<PlataDTO> getPlati(@RequestHeader("X-User-Role") String rol) {
        if (!"MANAGER".equals(rol)) {
            throw new RuntimeException("Acces Interzis");
        }
        return repo.findAllPlatiDetaliate();
    }
}