
package com.example.spare_parts_service.dto.piece;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class PieceRequest {

    @Schema(example = "ROUL-6204")
    @NotBlank(message = "La référence est obligatoire")
    @Size(max = 100)
    private String reference;

    @Schema(example = "Roulement 6204")
    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 150)
    private String nom;

    @Schema(example = "12.50")
    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", message = "Le prix doit être positif ou nul")
    private BigDecimal prixUnitaire;

    @Schema(example = "100",
            description = "Stock initial, utilisé uniquement à la création (génère un mouvement ENTREE). Ignoré lors d'une modification.")
    @Min(value = 0, message = "La quantité doit être positive ou nulle")
    private int quantiteEnStock;

    @Schema(example = "20")
    @Min(value = 0, message = "Le seuil minimum doit être positif ou nul")
    private int seuilMinimum;

    public PieceRequest() {
    }

    // Getters et Setters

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

    public int getSeuilMinimum() {
        return seuilMinimum;
    }

    public void setSeuilMinimum(int seuilMinimum) {
        this.seuilMinimum = seuilMinimum;
    }
}
