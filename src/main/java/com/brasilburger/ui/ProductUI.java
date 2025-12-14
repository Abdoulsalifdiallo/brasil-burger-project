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
            System.out.println("1. Lister burgers");
            System.out.println("2. Ajouter burger");
            System.out.println("3. Désactiver produit (archiver)");
            System.out.println("0. Retour");
            System.out.print("Choix: ");

            String choix = sc.nextLine().trim();
            switch (choix) {
                case "1" -> lister("BURGER");
                case "2" -> ajouterBurger(sc);
                case "3" -> desactiver(sc);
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

    private void ajouterBurger(Scanner sc) {
        Product p = new Product();
        p.setType("BURGER");

        System.out.print("Nom burger: ");
        p.setName(sc.nextLine());

        System.out.print("Prix: ");
        p.setPrice(Double.parseDouble(sc.nextLine()));

        System.out.print("Image url (optionnel): ");
        String img = sc.nextLine().trim();
        p.setImageUrl(img.isEmpty() ? null : img);

        long id = dao.create(p);
        System.out.println("✅ Burger ajouté id=" + id);
    }

    private void desactiver(Scanner sc) {
        System.out.print("ID produit à désactiver: ");
        long id = Long.parseLong(sc.nextLine());
        boolean ok = dao.deactivate(id);
        System.out.println(ok ? "✅ Désactivé." : "❌ ID introuvable.");
    }
}
