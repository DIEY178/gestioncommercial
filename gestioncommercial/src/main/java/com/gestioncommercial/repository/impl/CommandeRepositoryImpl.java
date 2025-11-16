package com.gestioncommercial.repository.impl;

import com.gestioncommercial.entity.Commande;
import com.gestioncommercial.entity.LigneCommande;
import com.gestioncommercial.repository.CommandeRepository;
import com.gestioncommercial.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CommandeRepositoryImpl implements CommandeRepository {

    @Override
    public Commande save(Commande commande) {
        String query = "INSERT INTO commande (numero_commande, date_commande, client_nom, client_telephone, montant_total, statut, user_id) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, commande.getNumeroCommande());
            stmt.setTimestamp(2, Timestamp.valueOf(commande.getDateCommande()));
            stmt.setString(3, commande.getClientNom());
            stmt.setString(4, commande.getClientTelephone());
            stmt.setDouble(5, commande.getMontantTotal());
            stmt.setString(6, commande.getStatut());
            stmt.setInt(7, commande.getUserId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        commande.setId(generatedKeys.getInt(1));
                        return commande;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout de la commande : " + e.getMessage());
        }
        
        return null;
    }

    @Override
    public LigneCommande saveLigneCommande(LigneCommande ligneCommande) {
        String query = "INSERT INTO ligne_commande (commande_id, produit_id, quantite, prix_unitaire, sous_total) " +
                      "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, ligneCommande.getCommandeId());
            stmt.setInt(2, ligneCommande.getProduitId());
            stmt.setInt(3, ligneCommande.getQuantite());
            stmt.setDouble(4, ligneCommande.getPrixUnitaire());
            stmt.setDouble(5, ligneCommande.getSousTotal());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        ligneCommande.setId(generatedKeys.getInt(1));
                        return ligneCommande;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout de la ligne de commande : " + e.getMessage());
        }
        
        return null;
    }

    @Override
    public List<Commande> findAll() {
        List<Commande> commandes = new ArrayList<>();
        String query = "SELECT * FROM commande ORDER BY date_commande DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                commandes.add(mapResultSetToCommande(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des commandes : " + e.getMessage());
        }
        
        return commandes;
    }

    @Override
    public Optional<Commande> findById(int id) {
        String query = "SELECT * FROM commande WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Commande commande = mapResultSetToCommande(rs);
                    // Charger les lignes de commande
                    commande.setLignesCommande(findLignesCommandeByCommandeId(id));
                    return Optional.of(commande);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche de la commande : " + e.getMessage());
        }
        
        return Optional.empty();
    }

    @Override
    public Optional<Commande> findByNumero(String numeroCommande) {
        String query = "SELECT * FROM commande WHERE numero_commande = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, numeroCommande);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Commande commande = mapResultSetToCommande(rs);
                    // Charger les lignes de commande
                    commande.setLignesCommande(findLignesCommandeByCommandeId(commande.getId()));
                    return Optional.of(commande);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche de la commande : " + e.getMessage());
        }
        
        return Optional.empty();
    }

    @Override
    public List<LigneCommande> findLignesCommandeByCommandeId(int commandeId) {
        List<LigneCommande> lignes = new ArrayList<>();
        String query = "SELECT lc.*, p.nom as produit_nom FROM ligne_commande lc " +
                      "LEFT JOIN produit p ON lc.produit_id = p.id " +
                      "WHERE lc.commande_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, commandeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lignes.add(mapResultSetToLigneCommande(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des lignes de commande : " + e.getMessage());
        }
        
        return lignes;
    }

    @Override
    public boolean update(Commande commande) {
        String query = "UPDATE commande SET numero_commande = ?, date_commande = ?, client_nom = ?, " +
                      "client_telephone = ?, montant_total = ?, statut = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, commande.getNumeroCommande());
            stmt.setTimestamp(2, Timestamp.valueOf(commande.getDateCommande()));
            stmt.setString(3, commande.getClientNom());
            stmt.setString(4, commande.getClientTelephone());
            stmt.setDouble(5, commande.getMontantTotal());
            stmt.setString(6, commande.getStatut());
            stmt.setInt(7, commande.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour de la commande : " + e.getMessage());
        }
        
        return false;
    }

    @Override
    public boolean delete(int id) {
        String query = "DELETE FROM commande WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression de la commande : " + e.getMessage());
        }
        
        return false;
    }

    /**
     * Méthode utilitaire pour convertir un ResultSet en Commande
     */
    private Commande mapResultSetToCommande(ResultSet rs) throws SQLException {
        Commande commande = new Commande();
        commande.setId(rs.getInt("id"));
        commande.setNumeroCommande(rs.getString("numero_commande"));
        commande.setDateCommande(rs.getTimestamp("date_commande").toLocalDateTime());
        commande.setClientNom(rs.getString("client_nom"));
        commande.setClientTelephone(rs.getString("client_telephone"));
        commande.setMontantTotal(rs.getDouble("montant_total"));
        commande.setStatut(rs.getString("statut"));
        commande.setUserId(rs.getInt("user_id"));
        return commande;
    }

    /**
     * Méthode utilitaire pour convertir un ResultSet en LigneCommande
     */
    private LigneCommande mapResultSetToLigneCommande(ResultSet rs) throws SQLException {
        LigneCommande ligne = new LigneCommande();
        ligne.setId(rs.getInt("id"));
        ligne.setCommandeId(rs.getInt("commande_id"));
        ligne.setProduitId(rs.getInt("produit_id"));
        ligne.setQuantite(rs.getInt("quantite"));
        ligne.setPrixUnitaire(rs.getDouble("prix_unitaire"));
        ligne.setSousTotal(rs.getDouble("sous_total"));
        ligne.setProduitNom(rs.getString("produit_nom"));
        return ligne;
    }
}