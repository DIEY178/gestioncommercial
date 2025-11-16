package com.gestioncommercial.service;

import com.gestioncommercial.entity.Produit;
import java.util.List;

/**
 * Interface définissant les services métier pour les produits
 */
public interface ProduitService {
    
    /**
     * Ajoute un nouveau produit
     * @param nom Le nom du produit
     * @param description La description
     * @param prix Le prix
     * @param quantiteStock La quantité en stock
     * @param categorieId L'ID de la catégorie
     * @return Le produit créé ou null en cas d'erreur
     */
    Produit ajouterProduit(String nom, String description, double prix, int quantiteStock, int categorieId);
    
    /**
     * Récupère tous les produits
     * @return Liste des produits
     */
    List<Produit> listerProduits();
    
    /**
     * Filtre les produits par catégorie
     * @param categorieId L'identifiant de la catégorie
     * @return Liste des produits de la catégorie
     */
    List<Produit> filtrerProduitsParCategorie(int categorieId);
    
    /**
     * Trouve un produit par son ID
     * @param id L'identifiant
     * @return Le produit ou null si introuvable
     */
    Produit trouverProduitParId(int id);
    
    /**
     * Valide les données d'un produit
     * @param nom Le nom
     * @param prix Le prix
     * @param quantiteStock La quantité
     * @return true si valide, false sinon
     */
    boolean validerDonneesProduit(String nom, double prix, int quantiteStock);
    
    /**
     * Met à jour le stock d'un produit
     * @param id L'identifiant du produit
     * @param quantite La nouvelle quantité
     * @return true si succès, false sinon
     */
    boolean mettreAJourStock(int id, int quantite);
}
