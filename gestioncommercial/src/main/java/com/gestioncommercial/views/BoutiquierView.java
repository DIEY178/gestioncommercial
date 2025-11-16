package com.gestioncommercial.views;

import com.gestioncommercial.entity.Commande;
import com.gestioncommercial.entity.LigneCommande;
import com.gestioncommercial.entity.Produit;
import com.gestioncommercial.entity.User;
import com.gestioncommercial.service.CommandeService;
import com.gestioncommercial.service.ProduitService;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class BoutiquierView {
    
    private final CommandeService commandeService;
    private final ProduitService produitService;
    private final Scanner scanner;
    private final User user;

    public BoutiquierView(CommandeService commandeService, ProduitService produitService, 
                         Scanner scanner, User user) {
        this.commandeService = commandeService;
        this.produitService = produitService;
        this.scanner = scanner;
        this.user = user;
    }

    
    public void afficherMenu() {
        boolean continuer = true;
        
        while (continuer) {
            afficherMenuPrincipal();
            
            System.out.print("Votre choix : ");
            String choix = scanner.nextLine().trim();
            
            switch (choix) {
                case "1":
                    enregistrerCommande();
                    break;
                case "2":
                    listerCommandes();
                    break;
                case "3":
                    voirDetailsCommande();
                    break;
                case "4":
                    continuer = false;
                    System.out.println("\n✓ Déconnexion réussie. À bientôt !");
                    break;
                default:
                    System.out.println("\n✗ Choix invalide. Veuillez réessayer.\n");
            }
        }
    }

    private void afficherMenuPrincipal() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║        MENU BOUTIQUIER                 ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.println("║  1. Enregistrer une commande           ║");
        System.out.println("║  2. Lister les commandes               ║");
        System.out.println("║  3. Voir détails d'une commande        ║");
        System.out.println("║  4. Quitter                            ║");
        System.out.println("╚════════════════════════════════════════╝");
    }

    private void enregistrerCommande() {
        System.out.println("\n=== ENREGISTRER UNE COMMANDE ===");
        
        System.out.print("Nom du client : ");
        String clientNom = scanner.nextLine().trim();
        
        System.out.print("Téléphone du client : ");
        String clientTelephone = scanner.nextLine().trim();
        
        System.out.println("\n--- Produits disponibles ---");
        List<Produit> produits = produitService.listerProduits();
        
        if (produits.isEmpty()) {
            System.out.println("✗ Aucun produit disponible pour créer une commande.");
            return;
        }
        
        afficherTableauProduits(produits);
        
        Map<Integer, Integer> produitsQuantites = new HashMap<>();
        boolean ajouterProduits = true;
        
        while (ajouterProduits) {
            System.out.print("\nID du produit (0 pour terminer) : ");
            int produitId = 0;
            try {
                produitId = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("✗ ID invalide");
                continue;
            }
            
            if (produitId == 0) {
                ajouterProduits = false;
                continue;
            }
            
            System.out.print("Quantité : ");
            int quantite = 0;
            try {
                quantite = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(" Quantité invalide");
                continue;
            }
            
            produitsQuantites.put(produitId, quantite);
            System.out.println(" Produit ajouté à la commande");
        }
        
        if (produitsQuantites.isEmpty()) {
            System.out.println(" Aucun produit sélectionné. Commande annulée.");
            return;
        }
        
        Commande commande = commandeService.enregistrerCommande(clientNom, clientTelephone, 
                                                                user.getId(), produitsQuantites);
        
        if (commande != null) {
            System.out.println("\n┌────────────────────────────────────────┐");
            System.out.println("│   COMMANDE CRÉÉE AVEC SUCCÈS           │");
            System.out.println("├────────────────────────────────────────┤");
            System.out.println("│  N° Commande : " + commande.getNumeroCommande() + "  │");
            System.out.println("│  Client      : " + String.format("%-20s", clientNom) + "│");
            System.out.println("│  Montant     : " + String.format("%10.0f FCFA", commande.getMontantTotal()) + "     │");
            System.out.println("└────────────────────────────────────────┘");
        }
    }

    private void listerCommandes() {
        System.out.println("\n=== LISTE DES COMMANDES ===");
        
        List<Commande> commandes = commandeService.listerCommandes();
        
        if (commandes.isEmpty()) {
            System.out.println("Aucune commande disponible.");
            return;
        }
        
        System.out.println("\n┌────┬───────────────────────┬──────────────────┬─────────────┬──────────┐");
        System.out.println("│ ID │ N° Commande           │ Client           │ Date        │ Montant  │");
        System.out.println("├────┼───────────────────────┼──────────────────┼─────────────┼──────────┤");
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (Commande cmd : commandes) {
            System.out.printf("│ %-2d │ %-21s │ %-16s │ %-11s │ %8.0f │%n", 
                cmd.getId(), 
                tronquer(cmd.getNumeroCommande(), 21),
                tronquer(cmd.getClientNom(), 16),
                cmd.getDateCommande().format(formatter),
                cmd.getMontantTotal()
            );
        }
        
        System.out.println("└────┴───────────────────────┴──────────────────┴─────────────┴──────────┘");
    }

    private void voirDetailsCommande() {
        System.out.println("\n=== DÉTAILS D'UNE COMMANDE ===");
        
        System.out.print("ID de la commande : ");
        int commandeId = 0;
        try {
            commandeId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("✗ ID invalide");
            return;
        }
        
        Commande commande = commandeService.afficherDetailsCommande(commandeId);
        
        if (commande == null) {
            return;
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║        DÉTAILS DE LA COMMANDE          ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.println("║  N° Commande : " + String.format("%-23s", commande.getNumeroCommande()) + "║");
        System.out.println("║  Date        : " + String.format("%-23s", commande.getDateCommande().format(formatter)) + "║");
        System.out.println("║  Client      : " + String.format("%-23s", commande.getClientNom()) + "║");
        System.out.println("║  Téléphone   : " + String.format("%-23s", commande.getClientTelephone()) + "║");
        System.out.println("║  Statut      : " + String.format("%-23s", commande.getStatut()) + "║");
        System.out.println("╚════════════════════════════════════════╝");
        
        if (commande.getLignesCommande() != null && !commande.getLignesCommande().isEmpty()) {
            System.out.println("\n--- Produits commandés ---");
            System.out.println("┌────────────────────┬──────────┬──────────────┬──────────────┐");
            System.out.println("│ Produit            │ Quantité │ Prix Unit.   │ Sous-total   │");
            System.out.println("├────────────────────┼──────────┼──────────────┼──────────────┤");
            
            for (LigneCommande ligne : commande.getLignesCommande()) {
                System.out.printf("│ %-18s │ %8d │ %10.0f F │ %10.0f F │%n", 
                    tronquer(ligne.getProduitNom(), 18),
                    ligne.getQuantite(),
                    ligne.getPrixUnitaire(),
                    ligne.getSousTotal()
                );
            }
            
            System.out.println("├────────────────────┴──────────┴──────────────┼──────────────┤");
            System.out.printf("│ MONTANT TOTAL                                │ %10.0f F │%n", 
                commande.getMontantTotal());
            System.out.println("└──────────────────────────────────────────────┴──────────────┘");
        }
    }

    private void afficherTableauProduits(List<Produit> produits) {
        System.out.println("\n┌────┬────────────────┬──────────────┬───────┬───────────┐");
        System.out.println("│ ID │ Nom            │ Catégorie    │ Prix  │ Stock     │");
        System.out.println("├────┼────────────────┼──────────────┼───────┼───────────┤");
        
        for (Produit p : produits) {
            System.out.printf("│ %-2d │ %-14s │ %-12s │ %5.0f │ %9d │%n", 
                p.getId(), 
                tronquer(p.getNom(), 14), 
                tronquer(p.getCategorieNom(), 12),
                p.getPrix(),
                p.getQuantiteStock()
            );
        }
        
        System.out.println("└────┴────────────────┴──────────────┴───────┴───────────┘");
    }

    private String tronquer(String texte, int longueur) {
        if (texte == null) return "";
        return texte.length() > longueur ? texte.substring(0, longueur) : texte;
    }
}
