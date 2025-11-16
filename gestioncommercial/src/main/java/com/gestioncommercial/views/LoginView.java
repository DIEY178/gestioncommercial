package com.gestioncommercial.views;

import com.gestioncommercial.entity.User;
import com.gestioncommercial.service.AuthService;

import java.util.Optional;
import java.util.Scanner;

public class LoginView {
    
    private final AuthService authService;
    private final Scanner scanner;

    public LoginView(AuthService authService, Scanner scanner) {
        this.authService = authService;
        this.scanner = scanner;
    }

    /*
     * @return L'utilisateur connecté ou null si échec
     */
    public User afficherConnexion() {
        afficherBanniere();
        
        System.out.print("Login : ");
        String login = scanner.nextLine().trim();
        
        System.out.print("Mot de passe : ");
        String password = scanner.nextLine().trim();
        
        Optional<User> user = authService.login(login, password);
        
        if (user.isPresent()) {
            System.out.println("\n╔════════════════════════════════════════╗");
            System.out.println("║     BIENVENUE " + centrerTexte(user.get().getName(), 22) + "║");
            System.out.println("║     Rôle : " + centrerTexte(user.get().getRole().getDisplayName(), 27) + "║");
            System.out.println("╚════════════════════════════════════════╝\n");
            return user.get();
        } else {
            System.out.println("\n✗ Échec de connexion. Veuillez réessayer.\n");
            return null;
        }
    }

    private void afficherBanniere() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║                                        ║");
        System.out.println("║     GESTION COMMERCIALE - LOGIN        ║");
        System.out.println("║                                        ║");
        System.out.println("╚════════════════════════════════════════╝\n");
    }

    private String centrerTexte(String texte, int largeur) {
        if (texte.length() >= largeur) {
            return texte.substring(0, largeur);
        }
        int espaces = (largeur - texte.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < espaces; i++) {
            sb.append(" ");
        }
        sb.append(texte);
        while (sb.length() < largeur) {
            sb.append(" ");
        }
        return sb.toString();
    }
}
