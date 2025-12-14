package com.brasilburger.ui;

import com.brasilburger.dao.ProductDao;
import com.brasilburger.entities.Product;

import java.util.List;
import java.util.Scanner;

public class ProductUI {
    private final ProductDao dao = new ProductDao();

    public void menu(Scanner sc) {
        while (true) {
            System.out.println("\n=== GESTION PRODUITS ===");
            System.out.println("1. Lister BURGERS");
            System.out.println("2. Ajouter BURGER");
            System.out.println("3. Lister DRINKS");
            System.out.println("4. Ajouter DRINK");
            System.out.println("5. Lister FRIES");
            System.out.println("6. Ajouter FRIES");
            System.out.println("7. Lister COMPLEMENTS");
            System.out.println("8. Ajouter COMPLEMENT");
            System.out.println("9. Désactiver produit (archiver)");
            System.out.println("0. Retour");
            System.out.print("Choix: ");

            String choix = sc.nextLine().trim();
            switch (choix) {
                case "1" -> lister("BURGER");
                case "2" -> ajouterProduit(sc, "BURGER");
                case "3" -> lister("DRINK");
                case "4" -> ajouterProduit(sc, "DRINK");
                case "5" -> lister("FRIES");
                case "6" -> ajouterProduit(sc, "FRIES");
                case "7" -> lister("COMPLEMENT");
                case "8" -> ajouterProduit(sc, "COMPLEMENT");
                case "9" -> desactiver(sc);
                case "0" -> { return; }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void lister(String type) {
        List<Product> list = dao.findByType(type, true);
        System.out.println("\n--- " + type + " actifs ---");
        if (list.isEmpty()) System.out.println("(vide)");
        list.forEach(System.out::println);
    }

    private void ajouterProduit(Scanner sc, String type) {
        Product p = new Product();
        p.setType(type);

        System.out.print("Nom " + type + ": ");
        p.setName(sc.nextLine());

        System.out.print("Prix: ");
        p.setPrice(Double.parseDouble(sc.nextLine()));

        System.out.print("Image url (optionnel): ");
        String img = sc.nextLine().trim();
        p.setImageUrl(img.isEmpty() ? null : img);

        long id = dao.create(p);
        System.out.println("✅ " + type + " ajouté id=" + id);
    }

    private void desactiver(Scanner sc) {
        System.out.print("ID produit à désactiver: ");
        long id = Long.parseLong(sc.nextLine());
        boolean ok = dao.deactivate(id);
        System.out.println(ok ? "✅ Désactivé." : "❌ ID introuvable.");
    }
}
