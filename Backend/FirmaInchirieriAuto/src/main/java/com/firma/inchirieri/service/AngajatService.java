/** Service pentru entitatea Angajat.
 * Contine logica de business si validari.
 * Deoarece frontend-ul nu valideaza datele, aceasta clasa asigura integritatea datelor.
 *
 * @author Toea Mariana
 * @version 20 Decembrie 2025
 */

package com.firma.inchirieri.service;

import com.firma.inchirieri.model.Angajat;
import com.firma.inchirieri.repository.AngajatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class AngajatService {

    @Autowired
    private AngajatRepository repo;

    // returneaza lista de angajati filtrata si sortata
    public List<Angajat> getAngajati(String search, String sort) {
        if (search != null && !search.isEmpty()) {
            return repo.searchByName(search);
        }
        if ("nume_desc".equals(sort)) {
            return repo.findAllSortedByNameDesc();
        }
        return repo.findAllSortedByNameAsc();
    }

    // adauga angajat nou in baza de date
    public void adaugaAngajat(Angajat a) {
        valideazaDateAngajat(a); // validari inainte de a introduce noua intrare

        repo.insertNative(
                a.getSuperiorID(),
                a.getNume(),
                a.getPrenume(),
                a.getFunctie(),
                a.getDataAngajarii(),
                a.getCnp(),
                a.getSex(),
                a.getDataNasterii(),
                a.getEmail(),
                a.getNumarTelefon(),
                a.getStrada(),
                a.getNumar(),
                a.getOras(),
                a.getJudet(),
                a.getSector(),
                a.getTara(),
                a.getSalariu()
        );
    }


    public void stergeAngajat(int id) {
        repo.deleteNative(id);
    }

    private void valideazaDateAngajat(Angajat a) {
        /*
        // 1. validare nume si prenume (doar litere si spatii, fara cifre)
        if (a.getNume() == null || a.getNume().equals("")) {
            throw new IllegalArgumentException("Numele este obligatoriu!");
        }
        if (!Pattern.matches("^[a-zA-Z\\s]+$", a.getNume())) {
            throw new IllegalArgumentException("Numele poate conține doar litere!");
        }
        if (a.getPrenume() == null || a.getPrenume().equals("")) {
            throw new IllegalArgumentException("Prenumele este obligatoriu!");
        }
        if (!Pattern.matches("^[a-zA-Z\\s]+$", a.getPrenume())) {
            throw new IllegalArgumentException("Prenumele poate conține doar litere!");
        }

        // 2. validare CNP (13 cifre exact)
        if (a.getCnp() == null || a.getCnp().equals("")) {
            throw new IllegalArgumentException("CNP-ul este obligatoriu!");
        }
        if (!Pattern.matches("^[0-9]{13}$", a.getCnp())) {
            throw new IllegalArgumentException("CNP-ul trebuie să aibă exact 13 cifre și doar cifre!");
        }

        // 3. validare varsta (minim 18 ani)
        if (a.getDataNasterii() == null) {
            throw new IllegalArgumentException("Data nașterii este obligatorie!");
        }
        if (Period.between(a.getDataNasterii(), LocalDate.now()).getYears() < 18) {
            throw new IllegalArgumentException("Angajatul trebuie să fie major (minim 18 ani)!");
        }

        // 4. validare salariu (pozitiv)
        if (a.getSalariu() == null) {
            throw new IllegalArgumentException("Salariul este obligatoriu!");
        }
        if (a.getSalariu().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Salariul trebuie să fie o valoare pozitivă!");
        }

        // 5. validare telefon
        if (a.getNumarTelefon() == null || a.getNumarTelefon().equals("")) {
            throw new IllegalArgumentException("Numărul de telefon este obligatoriu!");
        }
        if (a.getNumarTelefon() == null || !Pattern.matches("^[0-9]{10}$", a.getNumarTelefon())) {
            throw new IllegalArgumentException("Numărul de telefon trebuie să aibă 10 cifre și doar cifre!");
        }

        // 6. validare data angajarii (nu poate fi in viitor si nici inainte de nastere + 18 ani)
        if (a.getDataAngajarii().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data angajării nu poate fi în viitor!");
        }
        if (a.getDataAngajarii().isBefore(a.getDataNasterii().plusYears(18))) {
            throw new IllegalArgumentException("Data angajării este invalidă raportat la vârsta angajatului!");
        }

        if (a.getDataNasterii() == null) {
            throw new IllegalArgumentException("Data nașterii este obligatorie!");
        }

        if (a.getDataAngajarii() == null) {
            throw new IllegalArgumentException("Data angajării este obligatorie!");
        }
        // 7. validare sex
        if (a.getSex() == null || (!a.getSex().equals("M") && !a.getSex().equals("F"))) {
            throw new IllegalArgumentException("Sexul trebuie să fie 'M' sau 'F'.");
        }

        // 8. validare email
        if (a.getEmail() == null || a.getEmail().equals("")) {
            throw new IllegalArgumentException("Email-ul este obligatoriu!");
        }

        if (!a.getEmail().contains("@")) {
            throw new IllegalArgumentException("Adresa de email trebuie să conțină caracterul @!");
        }
        if (!a.getEmail().endsWith("@firma.ro")) {
            throw new IllegalArgumentException("Adresa de email trebuie să se termine cu @firma.ro!");
        }

        if (a.getEmail().equals("@.ro")) {
            throw new IllegalArgumentException("Adresa de email nu poate fi de forma @.ro!");
        }
        if (!a.getEmail().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.ro$")) {
            throw new IllegalArgumentException("Adresa de email trebuie să fie de forma string@string.ro!");
        }
        if (!a.getEmail().matches("^[A-Za-z].*")) {
            throw new IllegalArgumentException("Adresa de email trebuie să înceapa cu o litera!");
        } */
        // 1. Validare nume si prenume
        if (a.getNume() == null || a.getNume().trim().length() < 2) {
            throw new IllegalArgumentException("Numele trebuie să aibă minim 2 caractere!");
        }
        if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", a.getNume())) {
            throw new IllegalArgumentException("Numele poate conține doar litere, spații sau cratimă!");
        }

        if (a.getPrenume() == null || a.getPrenume().trim().length() < 2) {
            throw new IllegalArgumentException("Prenumele trebuie sa aiba minim 2 caractere!");
        }
        if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", a.getPrenume())) {
            throw new IllegalArgumentException("Prenumele poate conține doar litere, spații sau cratimă!");
        }

        // 2. Validare sex
        if (a.getSex() == null || (!a.getSex().equals("M") && !a.getSex().equals("F"))) {
            throw new IllegalArgumentException("Sexul trebuie selectat ('M' sau 'F')!");
        }

        // 3. Validare data nasterii si varsta
        if (a.getDataNasterii() == null) {
            throw new IllegalArgumentException("Data nașterii este obligatorie!");
        }
        if (a.getDataNasterii().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data nașterii nu poate fi în viitor!");
        }
        int varsta = Period.between(a.getDataNasterii(), LocalDate.now()).getYears();
        if (varsta < 18) {
            throw new IllegalArgumentException("Angajatul trebuie să fie major (minim 18 ani)!");
        }
        if (varsta > 65) {
            throw new IllegalArgumentException("Vârsta depășește limita de pensionare (65 ani)!");
        }

        // 4. Validare CNP (format + consistenta cu sex si data nasterii)
        if (a.getCnp() == null || !Pattern.matches("^[0-9]{13}$", a.getCnp())) {
            throw new IllegalArgumentException("CNP-ul trebuie să aibă exact 13 cifre!");
        }
        char primaCifra = a.getCnp().charAt(0);
        if (a.getSex().equals("M") && (primaCifra != '1' && primaCifra != '5')) {
            throw new IllegalArgumentException("Pentru sexul Masculin, CNP-ul trebuie să înceapă cu 1 sau 5!");
        }
        if (a.getSex().equals("F") && (primaCifra != '2' && primaCifra != '6')) {
            throw new IllegalArgumentException("Pentru sexul Feminin, CNP-ul trebuie să înceapă cu 2 sau 6!");
        }

        // 5. Validare data angajarii
        if (a.getDataAngajarii() == null) {
            throw new IllegalArgumentException("Data angajării este obligatorie!");
        }
        if (a.getDataAngajarii().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Nu puteți angaja oameni cu o dată din viitor!");
        }
        if (a.getDataAngajarii().isBefore(a.getDataNasterii().plusYears(18))) {
            throw new IllegalArgumentException("Data angajării este invalidă! Persoana nu avea 18 ani la acea dată.");
        }
        // Nu se fac angajari in weekend
        DayOfWeek zi = a.getDataAngajarii().getDayOfWeek();
        if (zi == DayOfWeek.SATURDAY || zi == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Data angajării nu poate fi într-o zi de weekend!");
        }

        // 6. Validare salariu
        if (a.getSalariu() == null) {
            throw new IllegalArgumentException("Salariul este obligatoriu!");
        }
        // Salariul minim brut pe economie
        if (a.getSalariu().compareTo(new BigDecimal("3700")) < 0) {
            throw new IllegalArgumentException("Salariul nu poate fi mai mic decât salariul minim pe economie (3700 RON)!");
        }

        // 7. Validare telefon
        if (!Pattern.matches("^07[0-9]{8}$", a.getNumarTelefon())) {
            throw new IllegalArgumentException("Numărul de telefon trebuie să înceapă cu '07' și să aibă 10 cifre!");
        }

        if (a.getNumarTelefon() == null) {
            throw new IllegalArgumentException("Numărul de telefon este obligatoriu!");
        }


        // 8. Validare email (format strict de firma)
        if (a.getEmail() == null || a.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email-ul este obligatoriu!");
        }
        // Verific structura "text@text.ro"
        if (!Pattern.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.ro$", a.getEmail())) {
            throw new IllegalArgumentException("Format email invalid! (ex: nume@firma.ro)");
        }
        // Impun domeniul firmei
        if (!a.getEmail().endsWith("@firma.ro")) {
            throw new IllegalArgumentException("Email-ul angajatului trebuie să fie pe domeniul '@firma.ro'!");
        }
        // Verific sa nu inceapa cu caractere ciudate
        if (!Character.isLetter(a.getEmail().charAt(0))) {
            throw new IllegalArgumentException("Email-ul trebuie să înceapă cu o literă!");
        }

        if (!Pattern.matches("^[a-zA-Z0-9ăâîșțĂÂÎȘȚ\\s\\.,-]+$", a.getStrada())) {
            throw new IllegalArgumentException("Numele străzii conține caractere invalide!");
        }

        if (!Pattern.matches("^[a-zA-Z0-9\\s-]+$", a.getNumar())) {
            throw new IllegalArgumentException("Numărul străzii conține caractere invalide!");
        }

        if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", a.getOras())) {
            throw new IllegalArgumentException("Numele orașului nu poate conține cifre sau simboluri!");
        }


        if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", a.getJudet())) {
            throw new IllegalArgumentException("Numele județului nu poate conține cifre sau simboluri!");
        }

        if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", a.getTara())) {
            throw new IllegalArgumentException("Numele țării conține caractere invalide!");
        }

        if (a.getSector() != null && !a.getSector().isEmpty()) {
            if (!Pattern.matches("^[1-6]$", a.getSector())) {
                throw new IllegalArgumentException("Sectorul trebuie să fie o cifră de la 1 la 6 (sau gol pentru provincie)!");
            }
        }
    }
}