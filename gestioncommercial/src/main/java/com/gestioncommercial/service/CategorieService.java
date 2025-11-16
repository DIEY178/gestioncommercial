package com.gestioncommercial.service;

import com.gestioncommercial.entity.Categorie;
import java.util.List;

/**
 * Interface définissant les services métier pour les catégories
 * Principe SOLID : Interface Segregation - interface spécifique aux besoins
 */
public interface CategorieService {
    
    /**
     * Ajoute une nouvelle catégorie
     * @param nom Le nom de la catégorie
     * @param description La description
     * @return La catégorie créée ou null en cas d'erreur
     */
    Categorie ajouterCategorie(String nom, String description);
    
    /**
     * Récupère toutes les catégories
     * @return Liste des catégories
     */
    List<Categorie> listerCategories();
    
    /**
     * Trouve une catégorie par son ID
     * @param id L'identifiant
     * @return La catégorie ou null si introuvable
     */
    Categorie trouverCategorieParId(int id);
    
    /**
     * Vérifie si une catégorie existe déjà
     * @param nom Le nom de la catégorie
     * @return true si elle existe, false sinon
     */
    boolean categorieExiste(String nom);
}
