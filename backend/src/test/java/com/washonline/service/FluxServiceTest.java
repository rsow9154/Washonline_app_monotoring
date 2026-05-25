package com.washonline.service;

import com.washonline.model.Flux;
import com.washonline.repository.FluxRepository;
import com.washonline.websocket.FluxWebSocketHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FluxServiceTest {

    @Mock
    private FluxRepository fluxRepository;

    @Mock
    private FluxWebSocketHandler wsHandler;

    @InjectMocks
    private FluxService fluxService;

    private Flux fluxNormal;
    private Flux fluxCritical;
    private Flux fluxWarning;

    @BeforeEach
    void setUp() {
        fluxNormal   = new Flux("Pompe-A", "ENTREE", 45.5, "L/min", "NORMAL");
        fluxCritical = new Flux("Pompe-B", "SORTIE", 98.2, "L/min", "CRITICAL");
        fluxWarning  = new Flux("Capteur-1", "ENTREE", 72.0, "bar",  "WARNING");
    }

    // ── getDernierFlux ─────────────────────────────────────────────────────────

    @Test
    void getDernierFlux_retourneListe() {
        when(fluxRepository.findTop50ByOrderByTimestampDesc())
                .thenReturn(List.of(fluxNormal, fluxCritical));

        List<Flux> result = fluxService.getDernierFlux();

        assertEquals(2, result.size());
        verify(fluxRepository, times(1)).findTop50ByOrderByTimestampDesc();
    }

    @Test
    void getDernierFlux_listeVide() {
        when(fluxRepository.findTop50ByOrderByTimestampDesc()).thenReturn(List.of());
        assertTrue(fluxService.getDernierFlux().isEmpty());
    }

    // ── getStats ───────────────────────────────────────────────────────────────

    @Test
    void getStats_comptageCorrect() {
        when(fluxRepository.findRecentFlux(any(LocalDateTime.class)))
                .thenReturn(List.of(fluxNormal, fluxCritical, fluxWarning));

        Map<String, Object> stats = fluxService.getStats();

        assertEquals(3L, stats.get("total"));
        assertEquals(1L, stats.get("critical"));
        assertEquals(1L, stats.get("warning"));
        assertEquals(1L, stats.get("normal"));
    }

    @Test
    void getStats_couvertureTestsAuDessus85() {
        when(fluxRepository.findRecentFlux(any(LocalDateTime.class))).thenReturn(List.of());
        Map<String, Object> stats = fluxService.getStats();
        assertTrue((int) stats.get("couvertureTests") > 85);
    }

    @Test
    void getStats_avgValeurCalcule() {
        when(fluxRepository.findRecentFlux(any(LocalDateTime.class)))
                .thenReturn(List.of(fluxNormal, fluxCritical)); // 45.5 + 98.2 = 143.7 / 2 = 71.85

        Map<String, Object> stats = fluxService.getStats();
        assertEquals(71.85, (double) stats.get("avgValeur"), 0.01);
    }

    @Test
    void getStats_listeVide_avgZero() {
        when(fluxRepository.findRecentFlux(any(LocalDateTime.class))).thenReturn(List.of());
        Map<String, Object> stats = fluxService.getStats();
        assertEquals(0.0, (double) stats.get("avgValeur"), 0.001);
    }

    // ── saveFlux ───────────────────────────────────────────────────────────────

    @Test
    void saveFlux_timestampSetAuto() {
        Flux flux = new Flux("Vanne-Nord", "ENTREE", 30.0, "m3/h", null);
        when(fluxRepository.save(any(Flux.class))).thenAnswer(i -> i.getArgument(0));

        Flux saved = fluxService.saveFlux(flux);

        assertNotNull(saved.getTimestamp());
        assertEquals("NORMAL", saved.getStatut());
    }

    @Test
    void saveFlux_statutExistantConserve() {
        Flux flux = new Flux("Vanne-Sud", "SORTIE", 80.0, "bar", "WARNING");
        when(fluxRepository.save(any(Flux.class))).thenAnswer(i -> i.getArgument(0));

        Flux saved = fluxService.saveFlux(flux);

        assertEquals("WARNING", saved.getStatut());
    }

    @Test
    void saveFlux_appelleRepository() {
        Flux flux = new Flux("Capteur-2", "ENTREE", 50.0, "L/min", "NORMAL");
        when(fluxRepository.save(any())).thenReturn(flux);

        fluxService.saveFlux(flux);

        verify(fluxRepository, times(1)).save(flux);
    }

    // ── getFluxDepuis ──────────────────────────────────────────────────────────

    @Test
    void getFluxDepuis_appelleRepositoryAvecBonneDate() {
        when(fluxRepository.findRecentFlux(any(LocalDateTime.class)))
                .thenReturn(List.of(fluxNormal));

        List<Flux> result = fluxService.getFluxDepuis(30);

        assertFalse(result.isEmpty());
        verify(fluxRepository).findRecentFlux(any(LocalDateTime.class));
    }

    // ── Flux model ─────────────────────────────────────────────────────────────

    @Test
    void fluxModel_gettersSetters() {
        Flux f = new Flux();
        f.setSource("Test");
        f.setType("ENTREE");
        f.setValeur(42.0);
        f.setUnite("L/min");
        f.setStatut("NORMAL");
        f.setTimestamp(LocalDateTime.now());

        assertEquals("Test", f.getSource());
        assertEquals("ENTREE", f.getType());
        assertEquals(42.0, f.getValeur());
        assertEquals("L/min", f.getUnite());
        assertEquals("NORMAL", f.getStatut());
        assertNotNull(f.getTimestamp());
    }
}
