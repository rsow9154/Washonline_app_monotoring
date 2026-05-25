package com.washonline.repository;

import com.washonline.model.Flux;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FluxRepository extends JpaRepository<Flux, Long> {

    List<Flux> findTop50ByOrderByTimestampDesc();

    List<Flux> findByStatut(String statut);

    List<Flux> findByTimestampAfter(LocalDateTime since);

    @Query("SELECT f FROM Flux f WHERE f.timestamp >= :since ORDER BY f.timestamp DESC")
    List<Flux> findRecentFlux(LocalDateTime since);

    @Query("SELECT COUNT(f) FROM Flux f WHERE f.statut = 'CRITICAL'")
    Long countCritical();

    @Query("SELECT AVG(f.valeur) FROM Flux f WHERE f.source = :source AND f.timestamp >= :since")
    Double avgValeurBySource(String source, LocalDateTime since);
}
