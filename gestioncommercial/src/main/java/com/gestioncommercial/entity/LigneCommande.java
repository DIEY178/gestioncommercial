package com.gestioncommercial.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LigneCommande {
    private int id;
    private int commandeId;
    private int produitId;
    private int quantite;
    private double prixUnitaire;
    private double sousTotal;
    
    private String produitNom;

    public LigneCommande(int commandeId, int produitId, int quantite, double prixUnitaire, double sousTotal) {
        this.commandeId = commandeId;
        this.produitId = produitId;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.sousTotal = sousTotal;
    }
}
