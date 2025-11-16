package com.gestioncommercial.service.impl;

import com.gestioncommercial.entity.Commande;
import com.gestioncommercial.entity.LigneCommande;
import com.gestioncommercial.entity.Produit;
import com.gestioncommercial.repository.CommandeRepository;
import com.gestioncommercial.repository.ProduitRepository;
import com.gestioncommercial.service.CommandeService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implémentation du service de gestion des commandes
 * Coordonne les repositories et applique la logique métier complexe
 */
public class CommandeServiceImpl implements CommandeService {
    
    private final CommandeRepository commandeRepository;
    private final ProduitRepository produitRepository;

    /**
     * Constructeur avec injection de dépendance
     * @param commandeRepository Le repository des commandes
     * @param produitRepository Le repository des produits
     */
    public CommandeServiceImpl(CommandeRepository commandeRepository, ProduitRepository produitRepository) {
        this.commandeRepository = commandeRepository;
        this.produitRepository = produitRepository;
    }

    @Override
    public Commande enregistrerCommande(String clientNom, String clientTelephone, int userId, 
                                        Map<Integer, Integer> produitsQuantites) {
        // Validation des données
        if (!validerDonneesCommande(clientNom, produitsQuantites)) {
            return null;
        }
        
        // Vérifier la disponibilité des produits
        if (!verifierDisponibiliteStock(produitsQuantites)) {
            System.out.println("✗ Stock insuffisant pour certains produits");
            return null;
        }
        
        // Calculer le montant total
        double montantTotal = 0;
        for (Map.Entry<Integer, Integer> entry : produitsQuantites.entrySet()) {
            Optional<Produit> produit = produitRepository.findById(entry.getKey());
            if (produit.isPresent()) {
                montantTotal += produit.get().getPrix() * entry.getValue();
            }
        }
        
        // Créer la commande
        String numeroCommande = genererNumeroCommande();
        Commande commande = new Commande(
            numeroCommande,
            LocalDateTime.now(),
            clientNom.trim(),
            clientTelephone != null ? clientTelephone.trim() : "",
            montantTotal,
            "EN_COURS",
            userId
        );
        
        // Sauvegarder la commande
        Commande savedCommande = commandeRepository.save(commande);
        
        if (savedCommande == null) {
            System.out.println("✗ Erreur lors de la création de la commande");
            return null;
        }
        
        // Ajouter les lignes de commande
        for (Map.Entry<Integer, Integer> entry : produitsQuantites.entrySet()) {
            Optional<Produit> produit = produitRepository.findById(entry.getKey());
            
            if (produit.isPresent()) {
                Produit p = produit.get();
                int quantite = entry.getValue();
                double sousTotal = p.getPrix() * quantite;
                
                LigneCommande ligne = new LigneCommande(
                    savedCommande.getId(),
                    p.getId(),
                    quantite,
                    p.getPrix(),
                    sousTotal
                );
                
                commandeRepository.saveLigneCommande(ligne);
                
                // Mettre à jour le stock
                int nouvelleQuantite = p.getQuantiteStock() - quantite;
                produitRepository.updateStock(p.getId(), nouvelleQuantite);
            }
        }
        
        System.out.println("✓ Commande enregistrée avec succès : " + numeroCommande);
        System.out.println("  Montant total : " + montantTotal + " FCFA");
        
        return savedCommande;
    }

    @Override
    public List<Commande> listerCommandes() {
        List<Commande> commandes = commandeRepository.findAll();
        
        if (commandes.isEmpty()) {
            System.out.println("ℹ Aucune commande trouvée");
        }
        
        return commandes;
    }

    @Override
    public Commande afficherDetailsCommande(int commandeId) {
        Optional<Commande> commande = commandeRepository.findById(commandeId);
        
        if (!commande.isPresent()) {
            System.out.println("✗ Commande introuvable avec l'ID : " + commandeId);
            return null;
        }
        
        return commande.get();
    }

    @Override
    public String genererNumeroCommande() {
        // Format : CMD-YYYYMMDD-HHMMSS
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
        return "CMD-" + LocalDateTime.now().format(formatter);
    }

    @Override
    public boolean validerDonneesCommande(String clientNom, Map<Integer, Integer> produitsQuantites) {
        // Validation du nom du client
        if (clientNom == null || clientNom.trim().isEmpty()) {
            System.out.println("✗ Erreur : Le nom du client est obligatoire");
            return false;
        }
        
        // Validation des produits
        if (produitsQuantites == null || produitsQuantites.isEmpty()) {
            System.out.println("✗ Erreur : La commande doit contenir au moins un produit");
            return false;
        }
        
        // Validation des quantités
        for (Map.Entry<Integer, Integer> entry : produitsQuantites.entrySet()) {
            if (entry.getValue() <= 0) {
                System.out.println("✗ Erreur : Les quantités doivent être supérieures à 0");
                return false;
            }
        }
        
        return true;
    }

    @Override
    public boolean verifierDisponibiliteStock(Map<Integer, Integer> produitsQuantites) {
        for (Map.Entry<Integer, Integer> entry : produitsQuantites.entrySet()) {
            Optional<Produit> produit = produitRepository.findById(entry.getKey());
            
            if (!produit.isPresent()) {
                System.out.println("✗ Produit introuvable avec l'ID : " + entry.getKey());
                return false;
            }
            
            if (produit.get().getQuantiteStock() < entry.getValue()) {
                System.out.println("✗ Stock insuffisant pour le produit : " + produit.get().getNom());
                System.out.println("  Stock disponible : " + produit.get().getQuantiteStock());
                System.out.println("  Quantité demandée : " + entry.getValue());
                return false;
            }
        }
        
        return true;
    }
}
