package com.brasilburger.ui;

import com.brasilburger.dao.MenuDao;
import com.brasilburger.entities.Menu;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class MenuUI {
    private final MenuDao dao = new MenuDao();

    public void menu(Scanner sc) {
        while (true) {
            System.out.println("\n=== GESTION MENUS ===");
            System.out.println("1. Lister menus");
            System.out.println("2. Créer un menu");
            System.out.println("3. Ajouter produit à un menu");
            System.out.println("4. Détail d'un menu + prix");
            System.out.println("5. Désactiver menu (archiver)");
            System.out.println("0. Retour");
            System.out.print("Choix: ");

            String choix = sc.nextLine().trim();
            switch (choix) {
                case "1" -> lister();
                case "2" -> creer(sc);
                case "3" -> addItem(sc);
                case "4" -> detail(sc);
                case "5" -> desactiver(sc);
                case "0" -> { return; }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void lister() {
        List<Menu> menus = dao.findAll(true);
        System.out.println("\n--- MENUS actifs ---");
        if (menus.isEmpty()) System.out.println("(vide)");
        menus.forEach(System.out::println);
    }

    private void creer(Scanner sc) {
        Menu m = new Menu();
        System.out.print("Nom menu: ");
        m.setName(sc.nextLine());

        System.out.print("Image url (optionnel): ");
        String img = sc.nextLine().trim();
        m.setImageUrl(img.isEmpty() ? null : img);

        long id = dao.create(m);
        System.out.println("✅ Menu créé id=" + id);
    }

    private void addItem(Scanner sc) {
        System.out.print("ID menu: ");
        long menuId = Long.parseLong(sc.nextLine());

        System.out.print("ID produit à ajouter: ");
        long productId = Long.parseLong(sc.nextLine());

        System.out.print("Quantité: ");
        int qte = Integer.parseInt(sc.nextLine());

        dao.addItem(menuId, productId, qte);
        System.out.println("✅ Produit ajouté au menu.");
    }

    private void detail(Scanner sc) {
        System.out.print("ID menu: ");
        long menuId = Long.parseLong(sc.nextLine());

        System.out.println("\n--- Items ---");
        List<String> items = dao.listItems(menuId);
        if (items.isEmpty()) System.out.println("(aucun item)");
        items.forEach(System.out::println);

        BigDecimal total = dao.computePrice(menuId);
        System.out.println("💰 Prix du menu = " + total + " FCFA");
    }

    private void desactiver(Scanner sc) {
        System.out.print("ID menu à désactiver: ");
        long id = Long.parseLong(sc.nextLine());
        boolean ok = dao.deactivate(id);
        System.out.println(ok ? "✅ Désactivé." : "❌ ID introuvable.");
    }
}
