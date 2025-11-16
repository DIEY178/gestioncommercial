package com.gestioncommercial.service.impl;

import com.gestioncommercial.entity.Categorie;
import com.gestioncommercial.repository.CategorieRepository;
import com.gestioncommercial.service.CategorieService;

import java.util.List;
import java.util.Optional;

/**
 * Implémentation du service de gestion des catégories
 * Coordonne les appels au repository et applique la logique métier
 */
public class CategorieServiceImpl implements CategorieService {
    
    private final CategorieRepository categorieRepository;

    /**
     * Constructeur avec injection de dépendance
     * @param categorieRepository Le repository des catégories
     */
    public CategorieServiceImpl(CategorieRepository categorieRepository) {
        this.categorieRepository = categorieRepository;
    }

    @Override
    public Categorie ajouterCategorie(String nom, String description) {
        // Validation des données
        if (nom == null || nom.trim().isEmpty()) {
            System.out.println("✗ Erreur : Le nom de la catégorie est obligatoire");
            return null;
        }
        
        // Vérifier si la catégorie existe déjà
        if (categorieExiste(nom)) {
            System.out.println("✗ Erreur : Une catégorie avec ce nom existe déjà");
            return null;
        }
        
        // Créer et sauvegarder la catégorie
        Categorie categorie = new Categorie(nom.trim(), description != null ? description.trim() : "");
        Categorie savedCategorie = categorieRepository.save(categorie);
        
        if (savedCategorie != null) {
            System.out.println("✓ Catégorie ajoutée avec succès : " + savedCategorie.getNom());
        } else {
            System.out.println("✗ Erreur lors de l'ajout de la catégorie");
        }
        
        return savedCategorie;
    }

    @Override
    public List<Categorie> listerCategories() {
        List<Categorie> categories = categorieRepository.findAll();
        
        if (categories.isEmpty()) {
            System.out.println("ℹ Aucune catégorie trouvée");
        }
        
        return categories;
    }

    @Override
    public Categorie trouverCategorieParId(int id) {
        Optional<Categorie> categorie = categorieRepository.findById(id);
        
        if (!categorie.isPresent()) {
            System.out.println("✗ Catégorie introuvable avec l'ID : " + id);
        }
        
        return categorie.orElse(null);
    }

    @Override
    public boolean categorieExiste(String nom) {
        Optional<Categorie> categorie = categorieRepository.findByNom(nom);
        return categorie.isPresent();
    }
}
