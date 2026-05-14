package com.pao.laboratory07.exercise3;

import com.pao.laboratory07.exercise1.OrderState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = Integer.parseInt(scanner.nextLine().trim());
        List<Comanda> comenzi = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            String[] tokens = scanner.nextLine().split(" ");
            if (tokens[0].equals("STANDARD")) {
                comenzi.add(new ComandaStandard(tokens[1], Double.parseDouble(tokens[2]), tokens[3]));
            } else if (tokens[0].equals("DISCOUNTED")) {
                comenzi.add(new ComandaRedusa(tokens[1], Double.parseDouble(tokens[2]),
                        Integer.parseInt(tokens[3]), tokens[4]));
            } else if (tokens[0].equals("GIFT")) {
                comenzi.add(new ComandaGratuita(tokens[1], tokens[2]));
            }
        }

        for (Comanda comanda : comenzi) {
            System.out.println(comanda.descriere());
        }

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("QUIT")) {
                return;
            } else if (line.equals("STATS")) {
                printStats(comenzi);
            } else if (line.startsWith("FILTER")) {
                double threshold = Double.parseDouble(line.split(" ")[1]);
                printFilter(comenzi, threshold);
            } else if (line.equals("SORT")) {
                printSort(comenzi);
            } else if (line.equals("SPECIAL")) {
                printSpecial(comenzi);
            }
        }
    }

    private static void printStats(List<Comanda> comenzi) {
        System.out.println();
        System.out.println("--- STATS ---");
        Map<String, Double> averages = comenzi.stream()
                .collect(Collectors.groupingBy(Comanda::tip, Collectors.averagingDouble(Comanda::pretFinal)));
        for (String tip : List.of("STANDARD", "DISCOUNTED", "GIFT")) {
            if (averages.containsKey(tip)) {
                System.out.printf("%s: medie = %.2f lei%n", tip, averages.get(tip));
            }
        }
    }

    private static void printFilter(List<Comanda> comenzi, double threshold) {
        System.out.println();
        System.out.printf("--- FILTER (>= %.2f) ---%n", threshold);
        comenzi.stream()
                .filter(c -> c.pretFinal() >= threshold)
                .forEach(c -> System.out.println(c.descriereScurta()));
    }

    private static void printSort(List<Comanda> comenzi) {
        System.out.println();
        System.out.println("--- SORT (by client, then by pret) ---");
        comenzi.stream()
                .sorted(Comparator.comparing(Comanda::getClient).thenComparingDouble(Comanda::pretFinal))
                .forEach(c -> System.out.println(c.descriereScurta()));
    }

    private static void printSpecial(List<Comanda> comenzi) {
        System.out.println();
        System.out.println("--- SPECIAL (discount > 15%) ---");
        comenzi.stream()
                .filter(c -> c instanceof ComandaRedusa && ((ComandaRedusa) c).getDiscountProcent() > 15)
                .forEach(c -> System.out.println(c.descriereScurta()));
    }

    private abstract static class Comanda {
        protected String nume;
        protected String client;
        protected OrderState stare = OrderState.PLACED;

        public Comanda(String nume, String client) {
            this.nume = nume;
            this.client = client;
        }

        public String getClient() {
            return client;
        }

        public abstract double pretFinal();
        public abstract String tip();
        public abstract String descriere();
        public abstract String descriereScurta();
    }

    private static final class ComandaStandard extends Comanda {
        private double pret;

        public ComandaStandard(String nume, double pret, String client) {
            super(nume, client);
            this.pret = pret;
        }

        @Override
        public double pretFinal() {
            return pret;
        }

        @Override
        public String tip() {
            return "STANDARD";
        }

        @Override
        public String descriere() {
            return String.format("STANDARD: %s, pret: %.2f lei [%s] - client: %s",
                    nume, pretFinal(), stare, client);
        }

        @Override
        public String descriereScurta() {
            return String.format("STANDARD: %s, pret: %.2f lei - client: %s", nume, pretFinal(), client);
        }
    }

    private static final class ComandaRedusa extends Comanda {
        private double pret;
        private int discountProcent;

        public ComandaRedusa(String nume, double pret, int discountProcent, String client) {
            super(nume, client);
            this.pret = pret;
            this.discountProcent = discountProcent;
        }

        public int getDiscountProcent() {
            return discountProcent;
        }

        @Override
        public double pretFinal() {
            return pret * (1 - discountProcent / 100.0);
        }

        @Override
        public String tip() {
            return "DISCOUNTED";
        }

        @Override
        public String descriere() {
            return String.format("DISCOUNTED: %s, pret: %.2f lei (-%d%%) [%s] - client: %s",
                    nume, pretFinal(), discountProcent, stare, client);
        }

        @Override
        public String descriereScurta() {
            return String.format("DISCOUNTED: %s, pret: %.2f lei (-%d%%) - client: %s",
                    nume, pretFinal(), discountProcent, client);
        }
    }

    private static final class ComandaGratuita extends Comanda {
        public ComandaGratuita(String nume, String client) {
            super(nume, client);
        }

        @Override
        public double pretFinal() {
            return 0;
        }

        @Override
        public String tip() {
            return "GIFT";
        }

        @Override
        public String descriere() {
            return String.format("GIFT: %s, gratuit [%s] - client: %s", nume, stare, client);
        }

        @Override
        public String descriereScurta() {
            return String.format("GIFT: %s, gratuit - client: %s", nume, client);
        }
    }
}
