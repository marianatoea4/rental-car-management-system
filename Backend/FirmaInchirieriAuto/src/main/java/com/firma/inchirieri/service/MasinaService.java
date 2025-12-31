/** Service pentru entitatea Masina.
 * @author Toea Mariana
 * @version 30 Decembrie 2025
 */
package com.firma.inchirieri.service;

import com.firma.inchirieri.model.CategorieMasina;
import com.firma.inchirieri.model.Masina;
import com.firma.inchirieri.model.MasinaDTO;
import com.firma.inchirieri.repository.MasinaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class MasinaService {

    @Autowired
    private MasinaRepository masinaRepository;

    @Autowired
    private com.firma.inchirieri.repository.CategorieRepository categorieRepository;

    public List<MasinaDTO> getToateMasinile(String sortare, boolean doarDisponibile) {
        if (doarDisponibile) {
            return masinaRepository.findMasiniDisponibile();
        }
        if ("pret_crescator".equals(sortare)) {
            return masinaRepository.findAllMasiniSortedByPriceAsc();
        }
        else if ("pret_descrescator".equals(sortare)) {
            return masinaRepository.findAllMasiniSortedByPriceDesc();
        }
        return masinaRepository.findAllMasiniCuCategorii();
    }

    public void adaugaMasina(Masina masinaNoua, String rolUtilizator) {
        verificDrepturi(rolUtilizator);
        valideazaDateMasina(masinaNoua);
        masinaRepository.insertMasinaNative(
                masinaNoua.getCategorieID(),
                masinaNoua.getMarca(),
                masinaNoua.getModel(),
                masinaNoua.getAnFabricatie(),
                masinaNoua.getNumarInmatriculare(),
                masinaNoua.getPretZi()
        );
    }

    public void modificaMasina(int id, Masina masinaModificata, String rolUtilizator) {
        verificDrepturi(rolUtilizator);
        valideazaDateMasina(masinaModificata);
        masinaRepository.updateMasinaNative(
                id,
                masinaModificata.getCategorieID(),
                masinaModificata.getMarca(),
                masinaModificata.getModel(),
                masinaModificata.getAnFabricatie(),
                masinaModificata.getNumarInmatriculare(),
                masinaModificata.getPretZi()
        );
    }

    public void stergeMasina(int id, String rolUtilizator) {
        verificDrepturi(rolUtilizator);
        masinaRepository.deleteMasinaNative(id);
    }

    private void verificDrepturi(String rol) {
        if (!"MANAGER".equals(rol) && !"AGENT".equals(rol)) {
            throw new RuntimeException("ACCES INTERZIS: Nu aveți dreptul să modificați parcul auto!");
        }
    }

    private void valideazaDateMasina(Masina m) {
        // validare marca
        if (m.getMarca() == null || m.getMarca().equals("")) {
            throw new IllegalArgumentException("Marca este obligatorie!");
        }
        if (m.getMarca().trim().length() < 2)
            throw new IllegalArgumentException("Marca trebuie să aibă minim 2 caractere!");
        if (m.getMarca().trim().length() > 50) {
            throw new IllegalArgumentException("Marca trebuie să aibă maxim 50 de caracatere!");
        }
        if (!Pattern.matches("^[a-zA-Z]+$", m.getMarca())) {
            throw new IllegalArgumentException("Marca invalidă! Folosiți doar litere.");
        }

        // validare model
        if (m.getModel() == null || m.getModel().equals("")) {
            throw new IllegalArgumentException("Modelul este obligatoriu!");
        }
        if (m.getModel().trim().length() < 2) {
            throw new IllegalArgumentException("Modelul trebuie să aibă minim 2 caractere!");
        }
        if (m.getModel().trim().length() > 50) {
            throw new IllegalArgumentException("Modelul trebuie să aibă maxim 50 de caracatere!");
        }
        if (!Pattern.matches("^[a-zA-Z0-9]+$", m.getModel())) {
            throw new IllegalArgumentException("Model invalid! Folosiți doar litere și cifre.");
        }

        // validare an fabricatie
        int anCurent = java.time.Year.now().getValue();
        if (m.getAnFabricatie() == null) {
            throw new IllegalArgumentException("Anul fabricației este obligatoriu!");
        }
        if (m.getAnFabricatie() < 2005) {
            throw new IllegalArgumentException("Nu acceptăm mașini mai vechi de 2005!");
        }
        if (m.getAnFabricatie() > anCurent + 1) {
            throw new IllegalArgumentException("Anul fabricației nu poate fi în viitor.");
        }

        // validare pret
        if (m.getPretZi() == null) {
            throw new  IllegalArgumentException("Prețul pe zi este obligatoriu!");
        }
        if (m.getPretZi().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Prețul trebuie să fie strict pozitiv!");
        }
        if (m.getPretZi().compareTo(new BigDecimal("5000")) > 0) {
            throw new IllegalArgumentException("Prețul pare suspect de mare. Verifică încă o dată!");
        }
        if (m.getPretZi().compareTo(new BigDecimal("100")) < 0) {
            throw new IllegalArgumentException("Prețul pare suspect de mic. Verifică încă o dată");
        }

        // validare numar inmatriculare
        String regexInmatriculare = "^[A-Z]{1,2}[0-9]{2,3}[A-Z]{3}$";
        if (m.getNumarInmatriculare() == null || m.getNumarInmatriculare().equals("")) {
            throw new IllegalArgumentException("Număul de înmatriculare este obligatoriu!");
        }
        if (!Pattern.matches(regexInmatriculare, m.getNumarInmatriculare())) {
            throw new IllegalArgumentException("Număr de înmatriculare invalid! Format corect: B123ABC sau CJ12ABC.");
        }

        // validare categorie
        if (m.getCategorieID() == null || m.getCategorieID() <= 0)  {
            throw new IllegalArgumentException("Trebuie să selectați o categorie validă.");
        }
    }

    public List<Masina> getRecomandari(double bugetMax, Integer categorieId) {
        return masinaRepository.findMasiniRecomandate(bugetMax, categorieId);
    }

    public List<CategorieMasina> getToateCategoriile() {
        return categorieRepository.findAll();
    }
}