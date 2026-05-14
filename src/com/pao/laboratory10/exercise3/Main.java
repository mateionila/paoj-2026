package com.pao.laboratory10.exercise3;

import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        List<Tranzactie> tranzactii = Arrays.asList(
                new Tranzactie(1, 1500.00, "2024-01-15", "CONT_A", "CREDIT"),
                new Tranzactie(2, 750.50, "2024-01-22", "CONT_B", "DEBIT"),
                new Tranzactie(3, 200.00, "2024-02-05", "CONT_A", "CREDIT"),
                new Tranzactie(4, 1200.00, "2024-02-18", "CONT_C", "DEBIT"),
                new Tranzactie(5, 500.00, "2024-03-10", "CONT_D", "CREDIT"),
                new Tranzactie(6, 300.00, "2024-03-22", "CONT_A", "DEBIT"),
                new Tranzactie(7, 980.00, "2024-04-02", "CONT_B", "CREDIT"),
                new Tranzactie(8, 120.00, "2024-04-11", "CONT_E", "DEBIT"),
                new Tranzactie(9, 640.00, "2024-05-07", "CONT_C", "CREDIT"),
                new Tranzactie(10, 410.00, "2024-05-20", "CONT_D", "DEBIT")
        );

        System.out.println("1. Tranzactii CREDIT");
        tranzactii.stream()
                .filter(t -> t.tip.equals("CREDIT"))
                .forEach(System.out::println);

        System.out.println("2. Total procesat");
        double total = tranzactii.stream().mapToDouble(t -> t.suma).sum();
        System.out.printf(Locale.US, "Total procesat: %.2f RON%n", total);

        System.out.println("3. Total pe luna");
        Map<String, Double> totalPeLuna = tranzactii.stream()
                .collect(Collectors.groupingBy(t -> t.data.substring(0, 7), TreeMap::new, Collectors.summingDouble(t -> t.suma)));
        totalPeLuna.forEach((luna, suma) -> System.out.printf(Locale.US, "%s: %.2f RON%n", luna, suma));

        System.out.println("4. Top 3 tranzactii");
        tranzactii.stream()
                .sorted(Comparator.comparingDouble((Tranzactie t) -> t.suma).reversed())
                .limit(3)
                .forEach(System.out::println);

        System.out.println("5. Conturi sursa unice");
        List<String> conturi = tranzactii.stream()
                .map(t -> t.contSursa)
                .distinct()
                .collect(Collectors.toList());
        System.out.println("Conturi sursa unice: " + conturi);

        System.out.println("6. Suma medie");
        double medie = tranzactii.stream().mapToDouble(t -> t.suma).average().orElse(0);
        System.out.printf(Locale.US, "Suma medie: %.2f RON%n", medie);

        System.out.println("7. Extrase lunare");
        Map<String, List<Tranzactie>> peLuna = tranzactii.stream()
                .collect(Collectors.groupingBy(t -> t.data.substring(0, 7), TreeMap::new, Collectors.toList()));
        peLuna.forEach((luna, lista) -> {
            double suma = lista.stream().mapToDouble(t -> t.suma).sum();
            System.out.printf(Locale.US, "EXTRAS DE CONT - %s: %d tranzactii, total: %.2f RON%n",
                    luna, lista.size(), suma);
        });
    }

    static class Tranzactie {
        private int id;
        private double suma;
        private String data;
        private String contSursa;
        private String tip;

        Tranzactie(int id, double suma, String data, String contSursa, String tip) {
            this.id = id;
            this.suma = suma;
            this.data = data;
            this.contSursa = contSursa;
            this.tip = tip;
        }

        @Override
        public String toString() {
            return String.format(Locale.US, "[%d] %s %s: %.2f RON | %s", id, data, tip, suma, contSursa);
        }
    }
}
