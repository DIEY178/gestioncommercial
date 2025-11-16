package com.gestioncommercial.repository;

import com.gestioncommercial.entity.Produit;
import java.util.List;
import java.util.Optional;

public interface ProduitRepository {
    
    Produit save(Produit produit);
    
    List<Produit> findAll();
    
    Optional<Produit> findById(int id);
    
    List<Produit> findByCategorie(int categorieId);
    
    boolean update(Produit produit);
    
    boolean delete(int id);
    
    boolean updateStock(int id, int quantite);
}
