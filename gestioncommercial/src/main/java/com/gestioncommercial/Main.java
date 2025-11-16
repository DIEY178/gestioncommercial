package com.gestioncommercial;

import com.gestioncommercial.entity.RoleEnum;
import com.gestioncommercial.entity.User;
import com.gestioncommercial.repository.impl.*;
import com.gestioncommercial.service.impl.*;
import com.gestioncommercial.util.DatabaseConnection;
import com.gestioncommercial.views.BoutiquierView;
import com.gestioncommercial.views.LoginView;
import com.gestioncommercial.views.ResponsableStockView;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        try {
            DatabaseConnection.getConnection();
            
            UserRepositoryImpl userRepository = new UserRepositoryImpl();
            CategorieRepositoryImpl categorieRepository = new CategorieRepositoryImpl();
            ProduitRepositoryImpl produitRepository = new ProduitRepositoryImpl();
            CommandeRepositoryImpl commandeRepository = new CommandeRepositoryImpl();
            
            AuthServiceImpl authService = new AuthServiceImpl(userRepository);
            CategorieServiceImpl categorieService = new CategorieServiceImpl(categorieRepository);
            ProduitServiceImpl produitService = new ProduitServiceImpl(produitRepository);
            CommandeServiceImpl commandeService = new CommandeServiceImpl(commandeRepository, produitRepository);
            
            LoginView loginView = new LoginView(authService, scanner);
            
            boolean continuer = true;
            
            while (continuer) {
            
                User user = loginView.afficherConnexion();
                
                if (user != null) {
                
                    if (user.getRole() == RoleEnum.RESPONSABLE_STOCK) {
                        ResponsableStockView responsableView = new ResponsableStockView(
                            categorieService, produitService, scanner, user
                        );
                        responsableView.afficherMenu();
                    } else if (user.getRole() == RoleEnum.BOUTIQUIER) {
                        BoutiquierView boutiquierView = new BoutiquierView(
                            commandeService, produitService, scanner, user
                        );
                        boutiquierView.afficherMenu();
                    }
                    
                    System.out.print("\nVoulez-vous vous reconnecter ? (o/n) : ");
                    String reponse = scanner.nextLine().trim().toLowerCase();
                    
                    if (!reponse.equals("o")) {
                        continuer = false;
                    }
                } else {
                    System.out.print("Voulez-vous réessayer ? (o/n) : ");
                    String reponse = scanner.nextLine().trim().toLowerCase();
                    
                    if (!reponse.equals("o")) {
                        continuer = false;
                    }
                }
            }
            
            System.out.println("\n╔════════════════════════════════════════╗");
            System.out.println("║  Merci d'avoir utilisé notre système  ║");
            System.out.println("║         À bientôt !                    ║");
            System.out.println("╚════════════════════════════════════════╝\n");
            
        } catch (SQLException e) {
            System.err.println(" ERREUR FATALE : Impossible de se connecter à la base de données");
            System.err.println("  Vérifiez que :");
            System.err.println("  1. WAMP/MySQL est démarré");
            System.err.println("  2. La base 'gestion_commercial' existe");
            System.err.println("  3. Les identifiants de connexion sont corrects");
            System.err.println("\n  Détails de l'erreur : " + e.getMessage());
        } finally {
            scanner.close();
            DatabaseConnection.closeConnection();
        }
    }
}