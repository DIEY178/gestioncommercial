package com.gestioncommercial.service;

import com.gestioncommercial.entity.Commande;
import java.util.List;
import java.util.Map;

public interface CommandeService {
    
    /**
     * Enregistre une nouvelle commande
     * @param clientNom Le nom du client
     * @param clientTelephone Le téléphone du client
     * @param userId L'identifiant de l'utilisateur créant la commande
     * @param produitsQuantites Map associant les IDs de produits aux quantités
     * @return La commande créée ou null en cas d'erreur
     */
    Commande enregistrerCommande(String clientNom, String clientTelephone, int userId, 
                                  Map<Integer, Integer> produitsQuantites);
    
    /**
     * Liste toutes les commandes
     * @return Liste des commandes
     */
    List<Commande> listerCommandes();
    
    /**
     * Affiche les détails d'une commande
     * @param commandeId L'identifiant de la commande
     * @return La commande avec ses détails ou null si introuvable
     */
    Commande afficherDetailsCommande(int commandeId);
    
    /**
     * Génère un numéro de commande unique
     * @return Le numéro de commande
     */
    String genererNumeroCommande();
    
    /**
     * Valide les données d'une commande
     * @param clientNom Le nom du client
     * @param produitsQuantites La map produits-quantités
     * @return true si valide, false sinon
     */
    boolean validerDonneesCommande(String clientNom, Map<Integer, Integer> produitsQuantites);
    
    /**
     * Vérifie la disponibilité des produits en stock
     * @param produitsQuantites Map produits-quantités
     * @return true si tous les produits sont disponibles, false sinon
     */
    boolean verifierDisponibiliteStock(Map<Integer, Integer> produitsQuantites);
}