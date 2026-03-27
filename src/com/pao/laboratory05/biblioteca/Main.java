package com.pao.laboratory05.biblioteca;

/**
 * Exercise 2 — Bibliotecă
 *
 * Cerințele complete se află în:
 *   src/com/pao/laboratory05/Readme.md  →  secțiunea "Exercise 2 — Bibliotecă"
 *
 * Creează fișierele de la zero în acest pachet, apoi rulează Main.java
 * pentru a verifica output-ul așteptat din Readme.
 */
public class Main {
    public static void main(String[] args) {
        BibliotecaService biblioteca = BibliotecaService.getInstance();
        biblioteca.addCarte(new Carte("Ion", "Liviu Rebreanu", 1920, 4.5));
        biblioteca.addCarte(new Carte("Moromeții", "Marin Preda", 1955, 4.8));
        biblioteca.addCarte(new Carte("Enigma Otiliei", "George Călinescu", 1938, 4.3));
        biblioteca.addCarte(new Carte("Baltagul", "Mihail Sadoveanu", 1930, 4.6));

        System.out.println();
        System.out.println("Dupa rating");
        biblioteca.listSortedByRating();

        System.out.println();
        System.out.println("Dupa an");
        biblioteca.listSortedBy(new CarteAnComparator());

        System.out.println();
        System.out.println("Dupa autor");
        biblioteca.listSortedBy(new CarteAutorComparator());
    }
}
