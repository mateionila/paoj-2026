package com.pao.laboratory09.exercise1;

import java.io.*;
import java.util.*;

public class Main {
    private static final String OUTPUT_FILE = "output/lab09_ex1.ser";

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        List<Tranzactie> tranzactii = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            int id = scanner.nextInt();
            double suma = scanner.nextDouble();
            String data = scanner.next();
            String contSursa = scanner.next();
            String contDestinatie = scanner.next();
            TipTranzactie tip = TipTranzactie.valueOf(scanner.next());

            Tranzactie tranzactie = new Tranzactie(id, suma, data, contSursa, contDestinatie, tip);
            tranzactie.setNote("procesat");
            tranzactii.add(tranzactie);
        }

        File file = new File(OUTPUT_FILE);
        file.getParentFile().mkdirs();
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(tranzactii);
        }

        List<Tranzactie> citite;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            citite = (List<Tranzactie>) in.readObject();
        }

        while (scanner.hasNext()) {
            String comanda = scanner.next();
            if (comanda.equals("LIST")) {
                afiseazaLista(citite);
            } else if (comanda.equals("FILTER")) {
                String prefix = scanner.next();
                filtreaza(citite, prefix);
            } else if (comanda.equals("NOTE")) {
                int id = scanner.nextInt();
                afiseazaNota(citite, id);
            }
        }
    }

    private static void afiseazaLista(List<Tranzactie> tranzactii) {
        for (Tranzactie tranzactie : tranzactii) {
            System.out.println(tranzactie);
        }
    }

    private static void filtreaza(List<Tranzactie> tranzactii, String prefix) {
        boolean gasit = false;
        for (Tranzactie tranzactie : tranzactii) {
            if (tranzactie.getData().startsWith(prefix)) {
                System.out.println(tranzactie);
                gasit = true;
            }
        }
        if (!gasit) {
            System.out.println("Niciun rezultat.");
        }
    }

    private static void afiseazaNota(List<Tranzactie> tranzactii, int id) {
        for (Tranzactie tranzactie : tranzactii) {
            if (tranzactie.getId() == id) {
                System.out.println("NOTE[" + id + "]: " + tranzactie.getNote());
                return;
            }
        }
        System.out.println("NOTE[" + id + "]: not found");
    }
}
