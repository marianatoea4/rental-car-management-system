/** Service pentru entitatea Client.
 * @author Toea Mariana
 * @version 29 Decembrie 2025
 */
package com.firma.inchirieri.service;

import com.firma.inchirieri.model.Client;
import com.firma.inchirieri.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class ClientService {
    @Autowired private ClientRepository repo;

    public List<Client> getClienti(String search, String sort) {
        if (search != null && !search.isEmpty()) {
            return repo.searchByName(search);
        }

        if ("nume_desc".equals(sort)) {
            return repo.findAllSortedByNameDesc();
        }

        return repo.findAllSortedByNameAsc();
    }

    /*
    public void adaugaClient(Client c) {
        // 1. validari nume
        if (c.getNume() == null || c.getNume().equals("")) {
            throw new IllegalArgumentException("Numele este obligatoriu!");
        }
        if (!Pattern.matches("^[a-zA-Z\\s]+$", c.getNume())) {
            throw new IllegalArgumentException("Numele poate conține doar litere!");
        }
        if (c.getPrenume() == null || c.getPrenume().equals("")) {
            throw new IllegalArgumentException("Prenumele este obligatoriu!");
        }
        if (!Pattern.matches("^[a-zA-Z\\s]+$", c.getPrenume())) {
            throw new IllegalArgumentException("Prenumele poate conține doar litere!");
        }

        // 2. validare CNP (doar cifre, lungime 13)
        if (c.getCnp() ==  null || c.getCnp().equals("")) {
            throw new IllegalArgumentException("CNP-ul este obligatoriu!");
        }
        if (!Pattern.matches("^[0-9]{13}$", c.getCnp())) {
            throw new IllegalArgumentException("CNP-ul trebuie să aibă exact 13 cifre!");
        }
        // 3. validare varsta
        if (Period.between(c.getDataNasterii(), LocalDate.now()).getYears() < 18) {
            throw new IllegalArgumentException("Clientul trebuie să fie major!");
        }
        if (c.getDataNasterii() == null) {
            throw new IllegalArgumentException("Data nașterii este obligatorie!");
        }
        // 4. validare telefon
        if (c.getNumarTelefon().length() < 10) {
            throw new IllegalArgumentException("Număr de telefon invalid!");
        }

        if (c.getNumarTelefon() == null) {
            throw new IllegalArgumentException("Numărul de telefon este obligatoriu!");
        }

        // 5. validare email
        // 8. validare email
        if (c.getEmail() == null || c.getEmail().equals("")) {
            throw new IllegalArgumentException("Email-ul este obligatoriu!");
        }

        if (!c.getEmail().contains("@")) {
            throw new IllegalArgumentException("Adresa de email trebuie să conțină caracterul @!");
        }
        if (!c.getEmail().endsWith(".com")) {
            throw new IllegalArgumentException("Adresa de email trebuie să se termine cu .com!");
        }

        if (c.getEmail().equals("@.com")) {
            throw new IllegalArgumentException("Adresa de email nu poate fi de forma @.com!");
        }
        if (!c.getEmail().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.ro$")) {
            throw new IllegalArgumentException("Adresa de email trebuie să fie de forma string@string.com!");
        }
        if (!c.getEmail().matches("^[A-Za-z].*")) {
            throw new IllegalArgumentException("Adresa de email trebuie să înceapa cu o litera!");
        }

        repo.insertNative(c.getNume(), c.getPrenume(), c.getCnp(), c.getDataNasterii(),
                c.getEmail(), c.getNumarTelefon(), c.getStrada(), c.getNumar(),
                c.getOras(), c.getJudet(), c.getSector(), c.getTara());
    } */

    public void adaugaClient(Client c) {
        // 1. Validam datele
        valideazaDateClient(c);

        // 2. Inseram in baza de date folosind SQL nativ
        repo.insertNative(
                c.getNume(),
                c.getPrenume(),
                c.getCnp(),
                c.getDataNasterii(),
                c.getEmail(),
                c.getNumarTelefon(),
                c.getStrada(),
                c.getNumar(),
                c.getOras(),
                c.getJudet(),
                c.getSector(),
                c.getTara()
        );
    }

    public void valideazaDateClient(Client c) {
        // 1. Validare nume si prenume
        if (c.getNume() == null || c.getNume().trim().length() < 2) {
            throw new IllegalArgumentException("Numele trebuie sa aiba minim 2 caractere!");
        }
        if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", c.getNume())) {
            throw new IllegalArgumentException("Numele poate conține doar litere, spații sau cratimă!");
        }

        if (c.getPrenume() == null || c.getPrenume().trim().length() < 2) {
            throw new IllegalArgumentException("Prenumele trebuie sa aiba minim 2 caractere!");
        }
        if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", c.getPrenume())) {
            throw new IllegalArgumentException("Prenumele poate conține doar litere, spații sau cratimă!");
        }

        // 2. validare CNP (doar cifre, lungime 13)
        /*
        if (c.getCnp() ==  null || c.getCnp().equals("")) {
            throw new IllegalArgumentException("CNP-ul este obligatoriu!");
        }
        if (!Pattern.matches("^[0-9]{13}$", c.getCnp())) {
            throw new IllegalArgumentException("CNP-ul trebuie să aibă exact 13 cifre!");
        } */

        if (c.getCnp() == null || !Pattern.matches("^[0-9]{13}$", c.getCnp())) {
            throw new IllegalArgumentException("CNP-ul este obligatoriu și trebuie să aibă exact 13 cifre!");
        }

        char primaCifraChar = c.getCnp().charAt(0);
        int primaCifra = Character.getNumericValue(primaCifraChar);



        int anCNP2Cifre = Integer.parseInt(c.getCnp().substring(1, 3));
        int lunaCNP = Integer.parseInt(c.getCnp().substring(3, 5));
        int ziCNP = Integer.parseInt(c.getCnp().substring(5, 7));


        int secol = (primaCifra == 1 || primaCifra == 2) ? 1900 : 2000;
        int anCNPComplet = secol + anCNP2Cifre;


        if (anCNPComplet != c.getDataNasterii().getYear() ||
                lunaCNP != c.getDataNasterii().getMonthValue() ||
                ziCNP != c.getDataNasterii().getDayOfMonth()) {

            throw new IllegalArgumentException(
                    String.format("Data nașterii selectată (%s) nu corespunde cu data din CNP (An:%d, Luna:%d, Zi:%d)!",
                            c.getDataNasterii(), anCNPComplet, lunaCNP, ziCNP)
            );
        }



        String cheieControl = "279146358279";
        int suma = 0;
        for (int i = 0; i < 12; i++) {
            int cifraCNP = Character.getNumericValue(c.getCnp().charAt(i));
            int cifraCheie = Character.getNumericValue(cheieControl.charAt(i));
            suma += cifraCNP * cifraCheie;
        }

        int rest = suma % 11;
        int cifraControlCalculata = (rest == 10) ? 1 : rest;
        int cifraControlReala = Character.getNumericValue(c.getCnp().charAt(12));

        if (cifraControlCalculata != cifraControlReala) {
            throw new IllegalArgumentException("CNP invalid! Cifra de control este greșită.");
        }
        // 3. validare varsta
        if (c.getDataNasterii() == null) {
            throw new IllegalArgumentException("Data nașterii este obligatorie!");
        }

        if (Period.between(c.getDataNasterii(), LocalDate.now()).getYears() < 18) {
            throw new IllegalArgumentException("Clientul trebuie să fie major!");
        }
        // 4. validare telefon
        if (c.getNumarTelefon() == null) {
            throw new IllegalArgumentException("Numărul de telefon este obligatoriu!");
        }
        if (!Pattern.matches("^07[0-9]{8}$", c.getNumarTelefon())) {
            throw new IllegalArgumentException("Numărul de telefon trebuie să înceapă cu '07' și să aibă 10 cifre!");
        }

        // 5. validare email
        if (c.getEmail() == null || c.getEmail().equals("")) {
            throw new IllegalArgumentException("Email-ul este obligatoriu!");
        }

        if (!c.getEmail().contains("@")) {
            throw new IllegalArgumentException("Adresa de email trebuie să conțină caracterul @!");
        }
        if (!c.getEmail().endsWith(".com")) {
            throw new IllegalArgumentException("Adresa de email trebuie să se termine cu .com!");
        }

        if (c.getEmail().equals("@.com")) {
            throw new IllegalArgumentException("Adresa de email nu poate fi de forma @.com!");
        }
        if (!c.getEmail().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.com$")) {
            throw new IllegalArgumentException("Adresa de email trebuie să fie de forma string@string.com!");
        }
        if (!c.getEmail().matches("^[A-Za-z].*")) {
            throw new IllegalArgumentException("Adresa de email trebuie să înceapa cu o litera!");
        }

        // Strada
        if (c.getStrada() != null && !c.getStrada().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-Z0-9ăâîșțĂÂÎȘȚ\\s\\.,-]+$", c.getStrada())) {
                throw new IllegalArgumentException("Numele străzii conține caractere invalide!");
            }
        }

        // Numar
        if (c.getNumar() != null && !c.getNumar().trim().isEmpty()) {
            if (!Pattern.matches("^[0-9][a-zA-Z0-9\\s\\.-]*$", c.getNumar())) {
                throw new IllegalArgumentException("Numărul trebuie să înceapă cu o cifră (ex: 10, 10 Bis)!");
            }
        }

        // Oras
        if (c.getOras() != null && !c.getOras().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", c.getOras())) {
                throw new IllegalArgumentException("Numele orașului nu poate conține cifre sau simboluri!");
            }
        }

        // Judet
        if (c.getJudet() != null && !c.getJudet().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", c.getJudet())) {
                throw new IllegalArgumentException("Numele județului nu poate conține cifre sau simboluri!");
            }
        }

        // Tara
        if (c.getTara() != null && !c.getTara().trim().isEmpty()) {
            if (!Pattern.matches("^[a-zA-ZăâîșțĂÂÎȘȚ\\s-]+$", c.getTara())) {
                throw new IllegalArgumentException("Numele țării conține caractere invalide!");
            }
        }

        // Sector
        if (c.getSector() != null && !c.getSector().trim().isEmpty()) {
            if (!Pattern.matches("^[1-6]$", c.getSector())) {
                throw new IllegalArgumentException("Sectorul trebuie să fie o cifră de la 1 la 6!");
            }
        }
    }

    public void stergeClient(int id) {
        repo.deleteNative(id);
    }

    public Client getClientById(int id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Clientul nu a fost găsit!"));
    }

    public void updateProfil(int id, Client c) {

        valideazaDateClient(c);
        if (c.getNumarTelefon() == null || c.getNumarTelefon().length() < 10) {
            throw new IllegalArgumentException("Număr de telefon invalid.");
        }
        if (!c.getEmail().contains("@")) {
            throw new IllegalArgumentException("Email invalid.");
        }

        repo.updateProfilNative(id, c.getNume(), c.getPrenume(), c.getEmail(), c.getNumarTelefon(),
                c.getStrada(), c.getNumar(), c.getOras(), c.getJudet(), c.getSector(), c.getTara());
    }
}
