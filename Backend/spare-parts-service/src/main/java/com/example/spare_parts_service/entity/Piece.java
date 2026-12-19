
package com.example.spare_parts_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Entity
@Table(name = "piece")
public class Piece {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La référence est obligatoire")
    @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    private String reference;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String nom;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0",
            message = "Le prix ne peut pas être négatif")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    @Min(value = 0, message = "Le stock ne peut pas être négatif")
    @Column(nullable = false)
    private int quantiteEnStock;

    @Min(value = 0, message = "La quantité réservée ne peut pas être négative")
    @Column(nullable = false)
    private int quantiteReservee = 0;

    @Min(value = 0, message = "Le seuil minimum ne peut pas être négatif")
    @Column(nullable = false)
    private int seuilMinimum;

    // Verrou optimiste : protège le stock contre les modifications simultanées
    @Version
    private long version;

    // Constructeur sans paramètres
    public Piece() {
    }

    // Constructeur avec paramètres
    public Piece(String reference, String nom,
                 BigDecimal prixUnitaire,
                 int quantiteEnStock, int seuilMinimum) {

        this.reference = reference;
        this.nom = nom;
        this.prixUnitaire = prixUnitaire;
        this.quantiteEnStock = quantiteEnStock;
        this.quantiteReservee = 0;
        this.seuilMinimum = seuilMinimum;
    }

    // Méthodes métier

    public int getQuantiteDisponible() {
        return quantiteEnStock - quantiteReservee;
    }

    public boolean estEnStockFaible() {
        return getQuantiteDisponible() <= seuilMinimum;
    }

    // Getters et Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public int getQuantiteEnStock() {
        return quantiteEnStock;
    }

    public void setQuantiteEnStock(int quantiteEnStock) {
        this.quantiteEnStock = quantiteEnStock;
    }

    public int getQuantiteReservee() {
        return quantiteReservee;
    }

    public void setQuantiteReservee(int quantiteReservee) {
        this.quantiteReservee = quantiteReservee;
    }

    public int getSeuilMinimum() {
        return seuilMinimum;
    }

    public long getVersion() {
        return version;
    }

    public void setSeuilMinimum(int seuilMinimum) {
        this.seuilMinimum = seuilMinimum;
    }
}
