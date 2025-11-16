package com.gestioncommercial.service.impl;

import com.gestioncommercial.entity.Produit;
import com.gestioncommercial.repository.ProduitRepository;
import com.gestioncommercial.service.ProduitService;

import java.util.List;
import java.util.Optional;

/**
 * Implémentation du service de gestion des produits
 */
public class ProduitServiceImpl implements ProduitService {
    
    private final ProduitRepository produitRepository;

    /**
     * Constructeur avec injection de dépendance
     * @param produitRepository Le repository des produits
     */
    public ProduitServiceImpl(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @Override
    public Produit ajouterProduit(String nom, String description, double prix, int quantiteStock, int categorieId) {
        // Validation des données
        if (!validerDonneesProduit(nom, prix, quantiteStock)) {
            return null;
        }
        
        // Créer et sauvegarder le produit
        Produit produit = new Produit(nom.trim(), description != null ? description.trim() : "", 
                                      prix, quantiteStock, categorieId);
        Produit savedProduit = produitRepository.save(produit);
        
        if (savedProduit != null) {
            System.out.println("✓ Produit ajouté avec succès : " + savedProduit.getNom());
        } else {
            System.out.println("✗ Erreur lors de l'ajout du produit");
        }
        
        return savedProduit;
    }

    @Override
    public List<Produit> listerProduits() {
        List<Produit> produits = produitRepository.findAll();
        
        if (produits.isEmpty()) {
            System.out.println("ℹ Aucun produit trouvé");
        }
        
        return produits;
    }

    @Override
    public List<Produit> filtrerProduitsParCategorie(int categorieId) {
        List<Produit> produits = produitRepository.findByCategorie(categorieId);
        
        if (produits.isEmpty()) {
            System.out.println("ℹ Aucun produit trouvé pour cette catégorie");
        }
        
        return produits;
    }

    @Override
    public Produit trouverProduitParId(int id) {
        Optional<Produit> produit = produitRepository.findById(id);
        
        if (!produit.isPresent()) {
            System.out.println("✗ Produit introuvable avec l'ID : " + id);
        }
        
        return produit.orElse(null);
    }

    @Override
    public boolean validerDonneesProduit(String nom, double prix, int quantiteStock) {
        // Validation du nom
        if (nom == null || nom.trim().isEmpty()) {
            System.out.println("✗ Erreur : Le nom du produit est obligatoire");
            return false;
        }
        
        // Validation du prix
        if (prix <= 0) {
            System.out.println("✗ Erreur : Le prix doit être supérieur à 0");
            return false;
        }
        
        // Validation de la quantité
        if (quantiteStock < 0) {
            System.out.println("✗ Erreur : La quantité en stock ne peut pas être négative");
            return false;
        }
        
        return true;
    }

    @Override
    public boolean mettreAJourStock(int id, int quantite) {
        if (quantite < 0) {
            System.out.println("✗ Erreur : La quantité ne peut pas être négative");
            return false;
        }
        
        boolean success = produitRepository.updateStock(id, quantite);
        
        if (success) {
            System.out.println("✓ Stock mis à jour avec succès");
        } else {
            System.out.println("✗ Erreur lors de la mise à jour du stock");
        }
        
        return success;
    }
}
