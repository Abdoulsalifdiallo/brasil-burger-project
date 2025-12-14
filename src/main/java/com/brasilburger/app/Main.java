package com.brasilburger.app;

import com.brasilburger.ui.MenuUI;
import com.brasilburger.ui.OrderUI;
import com.brasilburger.ui.ProductUI;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {

            ProductUI productUI = new ProductUI();
            MenuUI menuUI = new MenuUI();
            OrderUI orderUI = new OrderUI();

            while (true) {
                System.out.println("\n==== BRASIL BURGER ====");
                System.out.println("1. Gestion Produits");
                System.out.println("2. Gestion Menus");
                System.out.println("3. Gestion Commandes");
                System.out.println("0. Quitter");
                System.out.print("Choix: ");

                String choix = sc.nextLine().trim();
                switch (choix) {
                    case "1" -> productUI.menu(sc);
                    case "2" -> menuUI.menu(sc);
                    case "3" -> orderUI.menu(sc);
                    case "0" -> {
                        System.out.println("Bye.");
                        return;
                    }
                    default -> System.out.println("Choix invalide.");
                }
            }
        }
    }
}
