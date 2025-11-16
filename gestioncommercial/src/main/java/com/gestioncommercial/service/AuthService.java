package com.gestioncommercial.service;

import com.gestioncommercial.entity.User;
import java.util.Optional;

/**
 * Interface définissant les services d'authentification
 * Principe SOLID : Single Responsibility - gère uniquement l'authentification
 * Principe SOLID : Dependency Inversion - dépend d'abstractions
 */
public interface AuthService {
    
    /**
     * Authentifie un utilisateur
     * @param login Le login de l'utilisateur
     * @param password Le mot de passe
     * @return Optional contenant l'utilisateur si authentification réussie, vide sinon
     */
    Optional<User> login(String login, String password);
    
    /**
     * Valide les informations de connexion
     * @param login Le login
     * @param password Le mot de passe
     * @return true si les informations sont valides, false sinon
     */
    boolean validateCredentials(String login, String password);
}
