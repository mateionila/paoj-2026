package com.pao.laboratory14.exercise1;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collector;

public class Main {
    private static class Acumulator {
        private final Map<TipBilet, Long> count = new EnumMap<>(TipBilet.class);
        private final Map<TipBilet, Double> incasari = new EnumMap<>(TipBilet.class);
        private long totalBilete;
        private double totalIncasari;

        void add(Bilet bilet) {
            TipBilet tip = bilet.getTip();
            count.put(tip, count.getOrDefault(tip, 0L) + 1);
            incasari.put(tip, incasari.getOrDefault(tip, 0.0) + bilet.getPret());
            totalBilete++;
            totalIncasari += bilet.getPret();
        }

        Acumulator combine(Acumulator other) {
            for (TipBilet tip : TipBilet.values()) {
                count.put(tip, count.getOrDefault(tip, 0L) + other.count.getOrDefault(tip, 0L));
                incasari.put(tip, incasari.getOrDefault(tip, 0.0) + other.incasari.getOrDefault(tip, 0.0));
            }
            totalBilete += other.totalBilete;
            totalIncasari += other.totalIncasari;
            return this;
        }

        RaportVanzari finish() {
            TipBilet popular = null;
            long best = -1;
            for (TipBilet tip : TipBilet.values()) {
                long value = count.getOrDefault(tip, 0L);
                if (value > best) {
                    best = value;
                    popular = tip;
                }
            }
            double medie = totalBilete == 0 ? 0 : totalIncasari / totalBilete;
            return new RaportVanzari(count, incasari, totalIncasari, medie, popular);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Bilet> bilete = new ArrayList<>();

        int n = Integer.parseInt(scanner.nextLine().trim());
        for (int i = 0; i < n; i++) {
            String[] parts = scanner.nextLine().trim().split("\\s+");
            bilete.add(new Bilet(
                    Integer.parseInt(parts[0]),
                    parts[1],
                    TipBilet.valueOf(parts[2]),
                    Double.parseDouble(parts[3])
            ));
        }

        String command = scanner.nextLine().trim();
        RaportVanzari raport = bilete.stream().collect(raportCollector());
        printSimple(raport);

        if ("RAPORT_COMPLET".equals(command)) {
            System.out.println("---");
            System.out.printf(Locale.US, "Total: %.2f RON%n", raport.getTotalGlobal());
            System.out.printf(Locale.US, "Medie: %.2f RON%n", raport.getMedieGlobala());
            System.out.println("Cel mai popular: " + raport.getTipCelMaiPopular());
        }
    }

    private static Collector<Bilet, Acumulator, RaportVanzari> raportCollector() {
        return Collector.of(Acumulator::new, Acumulator::add, Acumulator::combine, Acumulator::finish);
    }

    private static void printSimple(RaportVanzari raport) {
        for (TipBilet tip : TipBilet.values()) {
            Long count = raport.getNumarPerTip().get(tip);
            if (count != null && count > 0) {
                double incasari = raport.getIncasariPerTip().getOrDefault(tip, 0.0);
                System.out.printf(Locale.US, "%s: count=%d incasari=%.2f RON%n", tip, count, incasari);
            }
        }
    }
}
