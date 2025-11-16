package com.gestioncommercial.repository.impl;

import com.gestioncommercial.entity.Produit;
import com.gestioncommercial.repository.ProduitRepository;
import com.gestioncommercial.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitRepositoryImpl implements ProduitRepository {

    @Override
    public Produit save(Produit produit) {
        String query = "INSERT INTO produit (nom, description, prix, quantite_stock, categorie_id) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, produit.getNom());
            stmt.setString(2, produit.getDescription());
            stmt.setDouble(3, produit.getPrix());
            stmt.setInt(4, produit.getQuantiteStock());
            stmt.setInt(5, produit.getCategorieId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        produit.setId(generatedKeys.getInt(1));
                        return produit;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du produit : " + e.getMessage());
        }
        
        return null;
    }

    @Override
    public List<Produit> findAll() {
        List<Produit> produits = new ArrayList<>();
        String query = "SELECT p.*, c.nom as categorie_nom FROM produit p " +
                      "LEFT JOIN categorie c ON p.categorie_id = c.id " +
                      "ORDER BY p.nom";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                produits.add(mapResultSetToProduit(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des produits : " + e.getMessage());
        }
        
        return produits;
    }

    @Override
    public Optional<Produit> findById(int id) {
        String query = "SELECT p.*, c.nom as categorie_nom FROM produit p " +
                      "LEFT JOIN categorie c ON p.categorie_id = c.id " +
                      "WHERE p.id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToProduit(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche du produit : " + e.getMessage());
        }
        
        return Optional.empty();
    }

    @Override
    public List<Produit> findByCategorie(int categorieId) {
        List<Produit> produits = new ArrayList<>();
        String query = "SELECT p.*, c.nom as categorie_nom FROM produit p " +
                      "LEFT JOIN categorie c ON p.categorie_id = c.id " +
                      "WHERE p.categorie_id = ? " +
                      "ORDER BY p.nom";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, categorieId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    produits.add(mapResultSetToProduit(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche des produits par catégorie : " + e.getMessage());
        }
        
        return produits;
    }

    @Override
    public boolean update(Produit produit) {
        String query = "UPDATE produit SET nom = ?, description = ?, prix = ?, quantite_stock = ?, categorie_id = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, produit.getNom());
            stmt.setString(2, produit.getDescription());
            stmt.setDouble(3, produit.getPrix());
            stmt.setInt(4, produit.getQuantiteStock());
            stmt.setInt(5, produit.getCategorieId());
            stmt.setInt(6, produit.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour du produit : " + e.getMessage());
        }
        
        return false;
    }

    @Override
    public boolean delete(int id) {
        String query = "DELETE FROM produit WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression du produit : " + e.getMessage());
        }
        
        return false;
    }

    @Override
    public boolean updateStock(int id, int quantite) {
        String query = "UPDATE produit SET quantite_stock = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, quantite);
            stmt.setInt(2, id);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour du stock : " + e.getMessage());
        }
        
        return false;
    }

    /**
     * Méthode utilitaire pour convertir un ResultSet en Produit
     */
    private Produit mapResultSetToProduit(ResultSet rs) throws SQLException {
        Produit produit = new Produit();
        produit.setId(rs.getInt("id"));
        produit.setNom(rs.getString("nom"));
        produit.setDescription(rs.getString("description"));
        produit.setPrix(rs.getDouble("prix"));
        produit.setQuantiteStock(rs.getInt("quantite_stock"));
        produit.setCategorieId(rs.getInt("categorie_id"));
        produit.setCategorieNom(rs.getString("categorie_nom"));
        return produit;
    }
}
