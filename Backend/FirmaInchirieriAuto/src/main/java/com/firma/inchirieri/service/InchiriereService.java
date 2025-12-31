/** Service pentru entitatea Inchiriere.
 * @author Toea Mariana
 * @version 30 Decembrie 2025
 */
package com.firma.inchirieri.service;

import com.firma.inchirieri.model.Inchiriere;
import com.firma.inchirieri.model.InchiriereDTO;
import com.firma.inchirieri.model.Masina;
import com.firma.inchirieri.repository.InchiriereRepository;
import com.firma.inchirieri.repository.MasinaRepository;
import com.firma.inchirieri.repository.PlataRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class InchiriereService {

    @Autowired
    private InchiriereRepository repo;

    @Autowired
    private MasinaRepository masinaRepo;

    @Autowired
    private PlataRepository plataRepo;

    public List<InchiriereDTO> getInchirieri(String status) {
        if (status != null && status.trim().isEmpty()) {
            status = null;
        }
        return repo.findInchirieriDetaliate(status);
    }

    /*
    public void creazaInchiriere(Inchiriere i) {
        // validare Date
        if (i.getDataInceput().isAfter(i.getDataFinal())) {
            throw new IllegalArgumentException("Data de final nu poate fi înainte de început!");
        }

        // verificare disponibilitate (subcerere)
        int esteDisponibila = repo.verificaDisponibilitate(i.getMasinaID(), i.getDataInceput(), i.getDataFinal());
        if (esteDisponibila == 0) {
            throw new IllegalArgumentException("Mașina este deja ACTIVĂ la alt client în această perioadă!");
        }

        Masina m = masinaRepo.findById(i.getMasinaID()).orElseThrow(() -> new RuntimeException("Mașina nu există!"));

        long ore = ChronoUnit.HOURS.between(i.getDataInceput(), i.getDataFinal());
        double zile = Math.ceil(ore / 24.0);
        if (zile < 1) zile = 1;

        BigDecimal pretTotal = m.getPretZi().multiply(BigDecimal.valueOf(zile));
        i.setPretTotal(pretTotal);

        i.setStatus("Activ");

        repo.save(i);
    } */
    public void creazaInchiriere(Inchiriere i) {
        // A. VALIDARI DATE
        if (i.getClientID() == null) {
            throw new IllegalArgumentException("Clientul nu este specificat!");
        }
        if (i.getMasinaID() == null) {
            throw new IllegalArgumentException("Mașina nu este specificată!");
        }
        if (i.getDataInceput() == null || i.getDataFinal() == null) {
            throw new IllegalArgumentException("Perioada de închiriere trebuie selectată!");
        }
        if (i.getDataInceput().isAfter(i.getDataFinal())) {
            throw new IllegalArgumentException("Data de final nu poate fi înaintea datei de început!");
        }
        // Nu permitem rezervari in trecut (cu o marja de eroare de 5 minute)
        if (i.getDataInceput().isBefore(LocalDateTime.now().minusMinutes(5))) {
            throw new IllegalArgumentException("Nu puteți face o rezervare în trecut!");
        }

        // B. VERIFICARE DISPONIBILITATE
        // Returneaza 1 daca e libera, 0 daca e ocupata
        int esteDisponibila = repo.verificaDisponibilitate(i.getMasinaID(), i.getDataInceput(), i.getDataFinal());

        if (esteDisponibila == 0) {
            throw new IllegalArgumentException("Ne pare rău, mașina selectată este deja REZERVATĂ în acea perioadă!");
        }

        // C. CALCUL PRET TOTAL
        Masina m = masinaRepo.findById(i.getMasinaID())
                .orElseThrow(() -> new RuntimeException("Mașina selectată nu există în sistem!"));

        // Calculez numarul de ore, impart la 24 si rotunjesc in sus
        // Ex: 25 ore = 2 zile de plata.
        long ore = ChronoUnit.HOURS.between(i.getDataInceput(), i.getDataFinal());
        if (ore < 1) ore = 1; // Minim o ora

        double zileCalculate = Math.ceil(ore / 24.0);
        BigDecimal zileBd = BigDecimal.valueOf(zileCalculate);

        BigDecimal pretTotal = m.getPretZi().multiply(zileBd);

        i.setPretTotal(pretTotal);
        i.setStatus("Activ");
        repo.save(i);
    }

    @Transactional
    public void finalizeaza(int inchiriereId, int angajatId) {
        Inchiriere i = repo.findById(inchiriereId).orElseThrow(() -> new RuntimeException("Nu exista!"));

        if ("Finalizat".equals(i.getStatus())) {
            throw new RuntimeException("Este deja finalizată!");
        }

        repo.finalizeazaSiAsigneazaAngajat(inchiriereId, angajatId);
        plataRepo.insertPlata(inchiriereId, i.getPretTotal());
    }

    public List<InchiriereDTO> getIstoricClient(int clientId) {
        return repo.findIstoricClient(clientId);
    }
}