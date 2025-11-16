package com.gestioncommercial.service.impl;

import com.gestioncommercial.entity.User;
import com.gestioncommercial.repository.UserRepository;
import com.gestioncommercial.service.AuthService;

import java.util.Optional;

/**
 * Implémentation du service d'authentification
 * Principe SOLID : Single Responsibility - gère uniquement l'authentification
 * Principe SOLID : Dependency Inversion - dépend de l'interface UserRepository
 */
public class AuthServiceImpl implements AuthService {
    
    private final UserRepository userRepository;

    /**
     * Constructeur avec injection de dépendance
     * @param userRepository Le repository des utilisateurs
     */
    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> login(String login, String password) {
        // Validation des entrées
        if (!validateCredentials(login, password)) {
            System.out.println("✗ Identifiants invalides : champs vides");
            return Optional.empty();
        }
        
        // Tentative d'authentification
        Optional<User> user = userRepository.authenticate(login, password);
        
        if (user.isPresent()) {
            System.out.println("✓ Authentification réussie pour : " + user.get().getName());
        } else {
            System.out.println("✗ Échec de l'authentification : login ou mot de passe incorrect");
        }
        
        return user;
    }

    @Override
    public boolean validateCredentials(String login, String password) {
        // Vérification que les champs ne sont pas vides
        if (login == null || login.trim().isEmpty()) {
            return false;
        }
        
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        
        return true;
    }
}
