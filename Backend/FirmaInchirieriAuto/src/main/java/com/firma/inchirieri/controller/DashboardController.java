/** Clasa pentru gestionarea datelor afisate in Dashboard (statistici).
 * Furnizeaza date agregate pentru Manager (Venituri, Topuri), Agent (Alerte) si Client (Istoric).
 *
 * @author Toea Mariana
 * @version 20 Decembrie 2025
 */
package com.firma.inchirieri.controller;

import com.firma.inchirieri.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController // Raspunde cu JSON
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
public class DashboardController {

    @Autowired private DashboardService dashboardService;

    @GetMapping("/manager")
    public ResponseEntity<?> getManagerStats(@RequestHeader("X-User-Role") String rol) {
        try {
            return ResponseEntity.ok(dashboardService.getManagerStats(rol));
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        }
    }

    @GetMapping("/agent")
    public ResponseEntity<?> getAgentStats(@RequestHeader("X-User-Role") String rol) {
        try {
            return ResponseEntity.ok(dashboardService.getAgentStats(rol));
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        }
        //return ResponseEntity.ok(dashboardService.getAgentStats(rol));
    }

    // GET: /api/dashboard/client/{id}
    // statistici pentru fiecare client in parte, in functie de id
    @GetMapping("/client/{id}")
    public ResponseEntity<?> getClientStats(@PathVariable int id) {
        return ResponseEntity.ok(dashboardService.getClientStats(id));
    }

    @GetMapping("/manager/neutilizate")
    public ResponseEntity<?> getMasiniNeutilizate(
            @RequestParam int luni,
            @RequestHeader("Rol") String rol) { // Sau cum iei tu rolul (din token sau header)
        return ResponseEntity.ok(dashboardService.getMasiniNeutilizate(luni, rol));
    }
}