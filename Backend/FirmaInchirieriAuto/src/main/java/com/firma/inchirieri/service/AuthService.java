/** Service pentru autentificare si inregistrare
 * @author Toea Mariana
 * @version 28 Noiembrie 2025
 */

package com.firma.inchirieri.service;

import com.firma.inchirieri.model.SignupRequest;
import com.firma.inchirieri.model.User;
import com.firma.inchirieri.repository.AuthRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class AuthService {

    @Autowired
    private AuthRepository repo;

    // 1. LOGIN
    public User login(String email, String parola) {
        if (email == null || email.isEmpty() || parola == null || parola.isEmpty()) {
            throw new IllegalArgumentException("Email-ul și parola sunt obligatorii!");
        }
        User user = repo.findByEmailAndPassword(email, parola);
        if (user == null) {
            throw new IllegalArgumentException("Email sau parolă incorecte!");
        }
        return user;
    }

    public Map<String, Object> getNumeUtilizator(User user) {
        if ("CLIENT".equals(user.getRol())) {
            return repo.findClientNameById(user.getClientID());
        } else if ("AGENT".equals(user.getRol()) || "MANAGER".equals(user.getRol())) {
            return repo.findAngajatNameById(user.getAngajatID());
        }
        return null;
    }

    // 2. SIGNUP
    @Transactional
    public User signup(SignupRequest r) {
        valideazaDateSignup(r);

        if (repo.emailExists(r.getEmail())) {
            throw new IllegalArgumentException("Acest e-mail este deja înregistrat!");
        }

        int userId = repo.insertUser(r.getEmail(), r.getParola(), "CLIENT");
        int clientId = repo.insertClient(r);
        repo.updateUserClientId(userId, clientId);

        User u = new User();
        u.setUtilizatorID(userId);
        u.setEmail(r.getEmail());
        u.setParola(r.getParola());
        u.setRol("CLIENT");
        u.setClientID(clientId);

        return u;
    }

    private void valideazaDateSignup(SignupRequest r) {

        // 1. Validare email
        /*if (r.getEmail() == null || !Pattern.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$", r.getEmail())) {
            throw new IllegalArgumentException("Formatul adresei de email este invalid!");
        } */

        if (repo.emailExists(r.getEmail())) {
            throw new IllegalArgumentException("Există un cont asociat aceste adrese de email!");
        }

        if (r.getEmail() == null || r.getEmail().equals("")) {
            throw new IllegalArgumentException("Email-ul este obligatoriu!");
        }

        if (!r.getEmail().contains("@")) {
            throw new IllegalArgumentException("Adresa de email trebuie să conțină caracterul @!");
        }
        if (!r.getEmail().endsWith(".com")) {
            throw new IllegalArgumentException("Adresa de email trebuie să se termine cu .com!");
        }

        if (r.getEmail().equals("@.com")) {
            throw new IllegalArgumentException("Adresa de email nu poate fi de forma @.com!");
        }
        if (!r.getEmail().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.com$")) {
            throw new IllegalArgumentException("Adresa de email trebuie să fie de forma string@string.com!");
        }
        if (!r.getEmail().matches("^[A-Za-z].*")) {
            throw new IllegalArgumentException("Adresa de email trebuie să înceapa cu o litera!");
        }

        // 2. Validare parola
        if (r.getParola() == null) throw new IllegalArgumentException("Parola este obligatorie!");
        valideazaParolaComplexa(r.getParola());

        // 3. Validare nume si prenume
        if (r.getNume() == null || !Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", r.getNume()) || r.getNume().trim().length() < 2) {
            throw new IllegalArgumentException("Numele este invalid (minim 2 litere, fără cifre sau alte caractere)!");
        }
        if (r.getPrenume() == null || !Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", r.getPrenume()) || r.getPrenume().trim().length() < 2) {
            throw new IllegalArgumentException("Prenumele este invalid (minim 2 litere, fără cifre sau alte caratcere)!");
        }

        // 4. Validare CNP
        if (r.getCnp() == null) throw new IllegalArgumentException("CNP este obligatoriu!");
        if (repo.cnpExists(r.getCnp())) throw new IllegalArgumentException("CNP-ul este deja utilizat!");
        valideazaCNP(r.getCnp());

        // 5. Validare varsta (minim 18 ani)
        if (r.getDataNasterii() == null) {
            throw new IllegalArgumentException("Data nașterii este obligatorie!");
        }

        LocalDate dataNasteriiLocal = r.getDataNasterii().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        if (Period.between(dataNasteriiLocal, LocalDate.now()).getYears() < 18) {
            throw new IllegalArgumentException("Trebuie să aveți minim 18 ani pentru a închiria o mașină!");
        }

        // 6. Validare telefon
        if (r.getNumarTelefon() == null || !Pattern.matches("^07[0-9]{8}$", r.getNumarTelefon())) {
            throw new IllegalArgumentException("Numărul de telefon invalid (trebuie să înceapă cu 07 și să aibă 10 cifre)!");
        }

        // 7. Validare adresa
        // STRADA
        if (r.getStrada() != null && !r.getStrada().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-Z0-9ăâîșțĂÂÎȘȚ\\s\\.,-]+$", r.getStrada())) {
                throw new IllegalArgumentException("Numele străzii conține caractere invalide!");
            }
        }

        // NUMAR
        if (r.getNumar() != null && !r.getNumar().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-Z0-9\\s\\.-]+$", r.getNumar())) {
                throw new IllegalArgumentException("Numărul străzii conține caractere invalide!");
            }
        }

        // ORAS
        if (r.getOras() != null && !r.getOras().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", r.getOras())) {
                throw new IllegalArgumentException("Numele orașului nu poate conține cifre sau simboluri!");
            }
        }

        // JUDET
        if (r.getJudet() != null && !r.getJudet().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", r.getJudet())) {
                throw new IllegalArgumentException("Numele județului nu poate conține cifre sau simboluri!");
            }
        }

        // TARA
        if (r.getTara() != null && !r.getTara().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", r.getTara())) {
                throw new IllegalArgumentException("Numele țării conține caractere invalide!");
            }
        }

        // SECTOR
        if (r.getSector() != null && !r.getSector().trim().isEmpty()) {
            if (!Pattern.matches("^[1-6]$", r.getSector())) {
                throw new IllegalArgumentException("Sectorul trebuie să fie o cifră de la 1 la 6!");
            }
        }
    }


    private void valideazaParolaComplexa(String parola) {
        if (parola == null) throw new IllegalArgumentException("Parola este obligatorie!");

        if (parola.length() < 8) {
            throw new IllegalArgumentException("Parola trebuie să aibă minim 8 caractere!");
        }

        String regexComplex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!._-]).{8,}$";

        if (!Pattern.matches(regexComplex, parola)) {
            throw new IllegalArgumentException("Parola trebuie să conțină cel puțin: o majusculă, o minusculă, o cifră și un caracter special!");
        }
    }

    private void valideazaCNP(String cnp) {
        // 1. Format
        if (cnp == null || !Pattern.matches("^[0-9]{13}$", cnp)) {
            throw new IllegalArgumentException("CNP-ul trebuie să aibă exact 13 cifre!");
        }

        // 2. Algoritmul oficial de validare (cifra de control)
        int[] cheie = {2, 7, 9, 1, 4, 6, 3, 5, 8, 2, 7, 9};

        long suma = 0;
        for (int i = 0; i < 12; i++) {
            int cifraCNP = Character.getNumericValue(cnp.charAt(i));
            suma += (long) cifraCNP * cheie[i];
        }

        long rest = suma % 11;
        long cifraControlCalculata = (rest == 10) ? 1 : rest;

        int cifraControlReala = Character.getNumericValue(cnp.charAt(12));

        if (cifraControlCalculata != cifraControlReala) {
            throw new IllegalArgumentException("CNP-ul este invalid (cifra de control incorectă)!");
        }
    }
}