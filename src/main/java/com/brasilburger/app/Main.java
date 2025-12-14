package com.brasilburger.app;

import com.brasilburger.ui.ProductUI;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            ProductUI productUI = new ProductUI();

            while (true) {
                System.out.println("\n==== BRASIL BURGER (JAVA CONSOLE) ====");
                System.out.println("1. Gestion Produits (Burgers)");
                System.out.println("0. Quitter");
                System.out.print("Choix: ");

                String choix = sc.nextLine().trim();
                switch (choix) {
                    case "1" -> productUI.menu(sc);
                    case "0" -> { System.out.println("Bye."); return; }
                    default -> System.out.println("Choix invalide.");
                }
            }
        }
    }
}
