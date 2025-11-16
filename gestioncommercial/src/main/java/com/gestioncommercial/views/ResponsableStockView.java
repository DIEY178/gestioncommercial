package com.gestioncommercial.views;

package com.gestioncommercial.views;

import com.gestioncommercial.entity.Categorie;
import com.gestioncommercial.entity.Produit;
import com.gestioncommercial.entity.User;
import com.gestioncommercial.service.CategorieService;
import com.gestioncommercial.service.ProduitService;

import java.util.List;
import java.util.Scanner;

public class ResponsableStockView {
    
    private final CategorieService categorieService;
    private final ProduitService produitService;
    private final Scanner scanner;
    private final User user;

    public ResponsableStockView(CategorieService categorieService, ProduitService produitService, 
                                Scanner scanner, User user) {
        this.categorieService = categorieService;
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
                    ajouterCategorie();
                    break;
                case "2":
                    listerCategories();
                    break;
                case "3":
                    ajouterProduit();
                    break;
                case "4":
                    listerProduits();
                    break;
                case "5":
                    filtrerProduitsParCategorie();
                    break;
                case "6":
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
        System.out.println("║      MENU RESPONSABLE STOCK            ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.println("║  1. Ajouter une catégorie              ║");
        System.out.println("║  2. Lister les catégories              ║");
        System.out.println("║  3. Ajouter un produit                 ║");
        System.out.println("║  4. Lister les produits                ║");
        System.out.println("║  5. Filtrer produits par catégorie     ║");
        System.out.println("║  6. Quitter                            ║");
        System.out.println("╚════════════════════════════════════════╝");
    }

    private void ajouterCategorie() {
        System.out.println("\n=== AJOUTER UNE CATÉGORIE ===");
        
        System.out.print("Nom de la catégorie : ");
        String nom = scanner.nextLine().trim();
        
        System.out.print("Description : ");
        String description = scanner.nextLine().trim();
        
        Categorie categorie = categorieService.ajouterCategorie(nom, description);
        
        if (categorie != null) {
            System.out.println("\n✓ Catégorie créée avec l'ID : " + categorie.getId());
        }
    }

    private void listerCategories() {
        System.out.println("\n=== LISTE DES CATÉGORIES ===");
        
        List<Categorie> categories = categorieService.listerCategories();
        
        if (categories.isEmpty()) {
            System.out.println("Aucune catégorie disponible.");
            return;
        }
        
        System.out.println("\n┌────┬──────────────────────┬─────────────────────────────┐");
        System.out.println("│ ID │ Nom                  │ Description                 │");
        System.out.println("├────┼──────────────────────┼─────────────────────────────┤");
        
        for (Categorie cat : categories) {
            System.out.printf("│ %-2d │ %-20s │ %-27s │%n", 
                cat.getId(), 
                tronquer(cat.getNom(), 20), 
                tronquer(cat.getDescription(), 27)
            );
        }
        
        System.out.println("└────┴──────────────────────┴─────────────────────────────┘");
    }

    private void ajouterProduit() {
        System.out.println("\n=== AJOUTER UN PRODUIT ===");
        
        listerCategories();
        
        System.out.print("\nNom du produit : ");
        String nom = scanner.nextLine().trim();
        
        System.out.print("Description : ");
        String description = scanner.nextLine().trim();
        
        System.out.print("Prix : ");
        double prix = 0;
        try {
            prix = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("✗ Prix invalide");
            return;
        }
        
        System.out.print("Quantité en stock : ");
        int quantite = 0;
        try {
            quantite = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("✗ Quantité invalide");
            return;
        }
        
        System.out.print("ID de la catégorie : ");
        int categorieId = 0;
        try {
            categorieId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("✗ ID de catégorie invalide");
            return;
        }
        
        Produit produit = produitService.ajouterProduit(nom, description, prix, quantite, categorieId);
        
        if (produit != null) {
            System.out.println("\n✓ Produit créé avec l'ID : " + produit.getId());
        }
    }

    private void listerProduits() {
        System.out.println("\n=== LISTE DES PRODUITS ===");
        
        List<Produit> produits = produitService.listerProduits();
        
        if (produits.isEmpty()) {
            System.out.println("Aucun produit disponible.");
            return;
        }
        
        afficherTableauProduits(produits);
    }

    private void filtrerProduitsParCategorie() {
        System.out.println("\n=== FILTRER PRODUITS PAR CATÉGORIE ===");
        
        listerCategories();
        
        System.out.print("\nID de la catégorie : ");
        int categorieId = 0;
        try {
            categorieId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("✗ ID invalide");
            return;
        }
        
        List<Produit> produits = produitService.filtrerProduitsParCategorie(categorieId);
        
        if (produits.isEmpty()) {
            System.out.println("Aucun produit trouvé pour cette catégorie.");
            return;
        }
        
        afficherTableauProduits(produits);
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
