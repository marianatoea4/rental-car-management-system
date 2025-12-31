/** Clasa pentru gestionarea autentificarii si inregistrarii utilizatorilor.
 * Gestioneaza procesul de login si signup, returnand datele necesare frontend-ului (inclusiv nume/prenume).
 *
 * @author Toea Mariana
 * @version 18 Noiembrie 2025
 */

package com.firma.inchirieri.controller;

import com.firma.inchirieri.model.SignupRequest;
import com.firma.inchirieri.model.User;
import com.firma.inchirieri.repository.AuthRepository;
import com.firma.inchirieri.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/login")
@CrossOrigin(origins = "http://localhost:5173")  // permite cereri din frontendul React
public class AuthController {

    @Autowired
    private AuthRepository authRepository;

    @Autowired
    private AuthService authService;

    // Endpoint pentru autentificare (login)
    // POST: /api/login
    // Verific emailul si parola, apoi caut detaliile utilizatorului (Nume, Prenume) in tabelele asociate
    @PostMapping
    public ResponseEntity<?> login(@RequestBody User user) {
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Email-ul este obligatoriu!");
        }

        if (user.getParola() == null || user.getParola().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Parola este obligatorie!");
        }

        // Verific daca userul exista in tabela Utilizatori
        User foundUser = authRepository.findByEmailAndPassword(user.getEmail(), user.getParola());

        // Daca nu este gasit, afisez un mesaj de eroare
        if (foundUser == null) {
            return ResponseEntity.status(401).body("Email sau parolă incorectă!");
        }

        // Daca login-ul este corect, aflu numele si prenumele real pe care il afisez in Dashboard pentru afisare mesaj de bun-venit
        // Deoarece tabela Utilizatori are doar email, parola etc. si nu numele si prenumele si alte date relevante aferente, in functie de rol caut in tabelul Angajati sau Clienti
        String nume = "";
        String prenume = "";

        // Cazul 1: este client
        if (foundUser.getClientID() != null) {
            Map<String, Object> data = authRepository.findClientNameById(foundUser.getClientID());
            if (data != null) {
                nume = (String) data.get("Nume");
                prenume = (String) data.get("Prenume");
            }
        }

        // Cazul 2: este angajat / manager
        if (foundUser.getAngajatID() != null) {
            Map<String, Object> data = authRepository.findAngajatNameById(foundUser.getAngajatID());
            if (data != null) {
                nume = (String) data.get("Nume");
                prenume = (String) data.get("Prenume");
            }
        }

        // Construiesc manual raspunsul JSON pentru a trimite datele necesare frontend-ului
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("utilizatorID", foundUser.getUtilizatorID());
        response.put("email", foundUser.getEmail());
        response.put("rol", foundUser.getRol());
        response.put("clientID", foundUser.getClientID());
        response.put("angajatID", foundUser.getAngajatID());
        response.put("nume", nume);
        response.put("prenume", prenume);

        return ResponseEntity.ok(response);
    }

    // Endpoint pentru inregistrare cont nou (Signup)
    // POST: api/login/signup
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        try {
            if (request == null) {
                return ResponseEntity.badRequest().body("Datele lipsesc!");
            }
            // Insert in tabelele Clienti + Utilizatori (doar clientii isi pot face conturi)
            User created = authService.signup(request);

            // Construiesc raspunsul JSON pentru a loga utilizatorul automat dupa inregistrare
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("utilizatorID", created.getUtilizatorID());
            response.put("email", created.getEmail());
            response.put("rol", created.getRol());
            response.put("clientID", created.getClientID());
            response.put("angajatID", created.getAngajatID());
            response.put("nume", request.getNume());
            response.put("prenume", request.getPrenume());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(409).body(e.getMessage());
        } catch (Exception e) {
            // Alte erori neprevazute
            e.printStackTrace();
            return ResponseEntity.status(500).body("Eroare la crearea contului");
        }
    }
}
