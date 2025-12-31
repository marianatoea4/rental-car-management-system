/** Service pentru Dashboard (statistici si rapoarte)
 * @author Toea Mariana
 * @version 30 Decembrie 2025
 */
package com.firma.inchirieri.service;

import com.firma.inchirieri.model.MasinaDTO;
import com.firma.inchirieri.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired private InchiriereRepository inchiriereRepo;
    @Autowired private ClientRepository clientRepo;
    @Autowired private MasinaRepository masinaRepo;

    public Map<String, Object> getManagerStats(String userRole) {
        // Validare de securitate in Backend
        if (!"MANAGER".equals(userRole)) {
            throw new RuntimeException("Acces interzis: Nu aveți drepturi de Manager!");
        }

        Map<String, Object> stats = new HashMap<>();

        // 1. carduri simple
        stats.put("totalClienti", clientRepo.count());
        stats.put("totalMasini", masinaRepo.count());
        stats.put("inchirieriActive", inchiriereRepo.countInchirieriActive());
        stats.put("venitTotal", inchiriereRepo.calculateVenitTotal());

        // 2. grafice / liste (pentru topuri)
        stats.put("topMasini", inchiriereRepo.findTopMasiniInchiriate());
        stats.put("venitCategorii", inchiriereRepo.findVenitPeCategorii());

        return stats;
    }

    public Map<String, Object> getAgentStats(String userRole) {
        if (!"AGENT".equals(userRole) && !"MANAGER".equals(userRole)) { // Si managerul poate vedea
            throw new RuntimeException("Acces Interzis!");
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("alerteAsigurari", masinaRepo.findMasiniCuAsigurareExpirata());
        stats.put("totalMasini", masinaRepo.count());
        return stats;
    }

    public Map<String, Object> getClientStats(int clientId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("istoricTotal", inchiriereRepo.countTotalByClient(clientId));
        stats.put("activeAcum", inchiriereRepo.countActiveByClient(clientId));
        stats.put("masiniDisponibile", masinaRepo.countMasiniDisponibileTotal());
        return stats;
    }

    public List<MasinaDTO> getMasiniNeutilizate(int luni, String userRole) {
        if (!"MANAGER".equals(userRole)) {
            throw new RuntimeException("Doar Managerul poate accesa acest raport!");
        }
        return masinaRepo.findMasiniNeutilizate(luni);
    }
}