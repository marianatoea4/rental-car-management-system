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
        // 1. Validare nume si prenume
        if (a.getNume() == null || a.getNume().trim().length() < 2) {
            throw new IllegalArgumentException("Numele este obligatoriu și trebuie să aibă minim 2 caractere!");
        }
        if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", a.getNume())) {
            throw new IllegalArgumentException("Numele poate conține doar litere, spații sau cratimă!");
        }

        if (a.getPrenume() == null || a.getPrenume().trim().length() < 2) {
            throw new IllegalArgumentException("Prenumele este obligatoriu și trebuie sa aiba minim 2 caractere!");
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
        /*
        if (a.getCnp() == null || !Pattern.matches("^[0-9]{13}$", a.getCnp())) {
            throw new IllegalArgumentException("CNP-ul este obligatoriu și trebuie să aibă exact 13 cifre!");
        }
        char primaCifra = a.getCnp().charAt(0);
        if (a.getSex().equals("M") && (primaCifra != '1' && primaCifra != '5')) {
            throw new IllegalArgumentException("Pentru sexul Masculin, CNP-ul trebuie să înceapă cu 1 sau 5!");
        }
        if (a.getSex().equals("F") && (primaCifra != '2' && primaCifra != '6')) {
            throw new IllegalArgumentException("Pentru sexul Feminin, CNP-ul trebuie să înceapă cu 2 sau 6!");
        } */

        if (a.getCnp() == null || !Pattern.matches("^[0-9]{13}$", a.getCnp())) {
            throw new IllegalArgumentException("CNP-ul este obligatoriu și trebuie să aibă exact 13 cifre!");
        }

        char primaCifraChar = a.getCnp().charAt(0);
        int primaCifra = Character.getNumericValue(primaCifraChar);

        if (a.getSex().equals("M") && (primaCifra != 1 && primaCifra != 5)) {
            throw new IllegalArgumentException("CNP necorelat cu Sexul! (M trebuie să înceapă cu 1 sau 5)");
        }
        if (a.getSex().equals("F") && (primaCifra != 2 && primaCifra != 6)) {
            throw new IllegalArgumentException("CNP necorelat cu Sexul! (F trebuie să înceapă cu 2 sau 6)");
        }


        int anCNP2Cifre = Integer.parseInt(a.getCnp().substring(1, 3));
        int lunaCNP = Integer.parseInt(a.getCnp().substring(3, 5));
        int ziCNP = Integer.parseInt(a.getCnp().substring(5, 7));


        int secol = (primaCifra == 1 || primaCifra == 2) ? 1900 : 2000;
        int anCNPComplet = secol + anCNP2Cifre;


        if (anCNPComplet != a.getDataNasterii().getYear() ||
                lunaCNP != a.getDataNasterii().getMonthValue() ||
                ziCNP != a.getDataNasterii().getDayOfMonth()) {

            throw new IllegalArgumentException(
                    String.format("Data nașterii selectată (%s) nu corespunde cu data din CNP (An:%d, Luna:%d, Zi:%d)!",
                            a.getDataNasterii(), anCNPComplet, lunaCNP, ziCNP)
            );
        }



        String cheieControl = "279146358279";
        int suma = 0;
        for (int i = 0; i < 12; i++) {
            int cifraCNP = Character.getNumericValue(a.getCnp().charAt(i));
            int cifraCheie = Character.getNumericValue(cheieControl.charAt(i));
            suma += cifraCNP * cifraCheie;
        }

        int rest = suma % 11;
        int cifraControlCalculata = (rest == 10) ? 1 : rest;
        int cifraControlReala = Character.getNumericValue(a.getCnp().charAt(12));

        if (cifraControlCalculata != cifraControlReala) {
            throw new IllegalArgumentException("CNP invalid! Cifra de control este greșită.");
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
        if (a.getNumarTelefon() == null) {
            throw new IllegalArgumentException("Numărul de telefon este obligatoriu!");
        }
        if (!Pattern.matches("^07[0-9]{8}$", a.getNumarTelefon())) {
            throw new IllegalArgumentException("Numărul de telefon trebuie să înceapă cu '07' și să aibă 10 cifre!");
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

        // 1. Strada
        if (a.getStrada() != null && !a.getStrada().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-Z0-9ăâîșțĂÂÎȘȚ\\s\\.,-]+$", a.getStrada())) {
                throw new IllegalArgumentException("Numele străzii conține caractere invalide!");
            }
        }

        // 2. Numar
        if (a.getNumar() != null && !a.getNumar().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-Z0-9\\s-]+$", a.getNumar())) {
                throw new IllegalArgumentException("Numărul străzii conține caractere invalide!");
            }
        }

        // 3. Oras
        if (a.getOras() != null && !a.getOras().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", a.getOras())) {
                throw new IllegalArgumentException("Numele orașului nu poate conține cifre sau simboluri!");
            }
        }

        // 4. Judet
        if (a.getJudet() != null && !a.getJudet().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", a.getJudet())) {
                throw new IllegalArgumentException("Numele județului nu poate conține cifre sau simboluri!");
            }
        }

        // 5. Tara
        if (a.getTara() != null && !a.getTara().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", a.getTara())) {
                throw new IllegalArgumentException("Numele țării conține caractere invalide!");
            }
        }

        // 6. Sector
        if (a.getSector() != null && !a.getSector().isEmpty()) {
            if (!Pattern.matches("^[1-6]$", a.getSector())) {
                throw new IllegalArgumentException("Sectorul trebuie să fie o cifră de la 1 la 6!");
            }
        }
    }
}