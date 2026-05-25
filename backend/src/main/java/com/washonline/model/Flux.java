package com.washonline.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "flux")
public class Flux {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String source;

    @Column(nullable = false)
    private String type; // ENTREE | SORTIE | ALERTE

    @Column(nullable = false)
    private Double valeur;

    @Column(nullable = false)
    private String unite; // L/min, m3/h, bar

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column
    private String statut; // NORMAL | WARNING | CRITICAL

    public Flux() {}

    public Flux(String source, String type, Double valeur, String unite, String statut) {
        this.source = source;
        this.type = type;
        this.valeur = valeur;
        this.unite = unite;
        this.timestamp = LocalDateTime.now();
        this.statut = statut;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Double getValeur() { return valeur; }
    public void setValeur(Double valeur) { this.valeur = valeur; }
    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
