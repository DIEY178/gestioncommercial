package com.gestioncommercial.repository;

import com.gestioncommercial.entity.Commande;
import com.gestioncommercial.entity.LigneCommande;
import java.util.List;
import java.util.Optional;

public interface CommandeRepository {
    
    Commande save(Commande commande);
    
    LigneCommande saveLigneCommande(LigneCommande ligneCommande);
    
    List<Commande> findAll();
    
    Optional<Commande> findById(int id);
    
    Optional<Commande> findByNumero(String numeroCommande);
    
    List<LigneCommande> findLignesCommandeByCommandeId(int commandeId);
    
    boolean update(Commande commande);
    
    boolean delete(int id);
}