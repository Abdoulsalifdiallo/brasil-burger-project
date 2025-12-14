package com.brasilburger.ui;

import com.brasilburger.dao.OrderDao;
import com.brasilburger.entities.Order;

import java.util.List;
import java.util.Scanner;

public class OrderUI {
    private final OrderDao dao = new OrderDao();

    public void menu(Scanner sc) {
        while (true) {
            System.out.println("\n=== GESTION COMMANDES ===");
            System.out.println("1. Créer commande DRAFT");
            System.out.println("2. Ajouter PRODUIT à commande");
            System.out.println("3. Ajouter MENU à commande");
            System.out.println("4. Détail commande + total");
            System.out.println("0. Retour");
            System.out.print("Choix: ");

            String choix = sc.nextLine().trim();
            switch (choix) {
                case "1" -> creer(sc);
                case "2" -> addProduit(sc);
                case "3" -> addMenu(sc);
                case "4" -> detail(sc);
                case "0" -> { return; }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void creer(Scanner sc) {
        System.out.print("ID client: ");
        long clientId = Long.parseLong(sc.nextLine());

        System.out.print("Type (ON_SITE / PICKUP / DELIVERY): ");
        String type = sc.nextLine().trim().toUpperCase();

        Long zoneId = null;
        Long districtId = null;

        if (type.equals("DELIVERY")) {
            System.out.print("Zone ID: ");
            zoneId = Long.parseLong(sc.nextLine());
            System.out.print("District ID: ");
            districtId = Long.parseLong(sc.nextLine());
        }

        long id = dao.createDraft(clientId, type, zoneId, districtId);
        System.out.println("✅ Commande créée id=" + id);
    }

    private void addProduit(Scanner sc) {
        System.out.print("Order ID: ");
        long orderId = Long.parseLong(sc.nextLine());

        System.out.print("Product ID: ");
        long productId = Long.parseLong(sc.nextLine());

        System.out.print("Quantité: ");
        int qte = Integer.parseInt(sc.nextLine());

        dao.addProductItem(orderId, productId, qte);
        System.out.println("✅ Produit ajouté + total recalculé.");
    }

    private void addMenu(Scanner sc) {
        System.out.print("Order ID: ");
        long orderId = Long.parseLong(sc.nextLine());

        System.out.print("Menu ID: ");
        long menuId = Long.parseLong(sc.nextLine());

        System.out.print("Quantité: ");
        int qte = Integer.parseInt(sc.nextLine());

        dao.addMenuItem(orderId, menuId, qte);
        System.out.println("✅ Menu ajouté + total recalculé.");
    }

    private void detail(Scanner sc) {
        System.out.print("Order ID: ");
        long orderId = Long.parseLong(sc.nextLine());

        Order o = dao.findById(orderId);
        if (o == null) {
            System.out.println("❌ Commande introuvable.");
            return;
        }

        System.out.println("\n--- COMMANDE ---");
        System.out.println(o);

        System.out.println("\n--- ITEMS ---");
        List<String> items = dao.listItems(orderId);
        if (items.isEmpty()) System.out.println("(vide)");
        items.forEach(System.out::println);

        System.out.println("\n💰 TOTAL = " + o.getTotalAmount() + " FCFA");
    }
}

