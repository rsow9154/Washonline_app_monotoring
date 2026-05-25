package com.washonline.controller;

import com.washonline.model.Flux;
import com.washonline.service.FluxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flux")
@CrossOrigin(origins = "*")
public class FluxController {

    @Autowired
    private FluxService fluxService;

    @GetMapping
    public ResponseEntity<List<Flux>> getDernierFlux() {
        return ResponseEntity.ok(fluxService.getDernierFlux());
    }

    @GetMapping("/recent")
    public ResponseEntity<List<Flux>> getRecent(@RequestParam(defaultValue = "60") int minutes) {
        return ResponseEntity.ok(fluxService.getFluxDepuis(minutes));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(fluxService.getStats());
    }

    @PostMapping
    public ResponseEntity<Flux> createFlux(@RequestBody Flux flux) {
        return ResponseEntity.ok(fluxService.saveFlux(flux));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "ok", "service", "WASHONLINE"));
    }
}
