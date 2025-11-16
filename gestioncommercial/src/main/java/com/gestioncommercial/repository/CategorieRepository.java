package com.gestioncommercial.repository;

import com.gestioncommercial.entity.Categorie;
import java.util.List;
import java.util.Optional;

public interface CategorieRepository {
    
    Categorie save(Categorie categorie);
    
    List<Categorie> findAll();
    
    Optional<Categorie> findById(int id);
    
    Optional<Categorie> findByNom(String nom);
    
    boolean update(Categorie categorie);
    
    boolean delete(int id);
}