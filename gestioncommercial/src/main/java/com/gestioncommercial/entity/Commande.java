package com.gestioncommercial.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Commande {
    private int id;
    private String numeroCommande;
    private LocalDateTime dateCommande;
    private String clientNom;
    private String clientTelephone;
    private double montantTotal;
    private String statut;
    private int userId;
    
    private List<LigneCommande> lignesCommande;

    public Commande(String numeroCommande, LocalDateTime dateCommande, String clientNom, 
                    String clientTelephone, double montantTotal, String statut, int userId) {
        this.numeroCommande = numeroCommande;
        this.dateCommande = dateCommande;
        this.clientNom = clientNom;
        this.clientTelephone = clientTelephone;
        this.montantTotal = montantTotal;
        this.statut = statut;
        this.userId = userId;
        this.lignesCommande = new ArrayList<>();
    }

    public void ajouterLigne(LigneCommande ligne) {
        if (lignesCommande == null) {
            lignesCommande = new ArrayList<>();
        }
        lignesCommande.add(ligne);
    }
}