package com.pao.laboratory10.exercise2;

import com.pao.laboratory10.exercise1.Tranzactie;
import com.pao.laboratory10.exercise1.TipTranzactie;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        List<Tranzactie> tranzactii = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            int id = scanner.nextInt();
            double suma = scanner.nextDouble();
            String data = scanner.next();
            TipTranzactie tip = TipTranzactie.valueOf(scanner.next());
            tranzactii.add(new Tranzactie(id, suma, data, tip));
        }

        while (scanner.hasNext()) {
            String comanda = scanner.next();
            if (comanda.equals("UNIQUE_IDS")) {
                afiseazaIduriUnice(tranzactii);
            } else if (comanda.equals("MONTHLY_REPORT")) {
                raportLunar(tranzactii);
            } else if (comanda.equals("TOP")) {
                int limit = scanner.nextInt();
                top(tranzactii, limit);
            } else if (comanda.equals("SORT_ASC")) {
                Collections.sort(tranzactii, Comparator.comparingDouble(Tranzactie::getSuma));
                afiseaza(tranzactii);
            } else if (comanda.equals("SORT_DESC")) {
                Collections.sort(tranzactii, Comparator.comparingDouble(Tranzactie::getSuma).reversed());
                afiseaza(tranzactii);
            } else if (comanda.equals("REVERSE")) {
                Collections.reverse(tranzactii);
                afiseaza(tranzactii);
            } else if (comanda.equals("MIN_MAX")) {
                minMax(tranzactii);
            } else if (comanda.equals("CME_DEMO")) {
                cmeDemo(tranzactii);
            }
        }
    }

    private static void afiseazaIduriUnice(List<Tranzactie> tranzactii) {
        Set<Integer> ids = new LinkedHashSet<>();
        for (Tranzactie tranzactie : tranzactii) {
            ids.add(tranzactie.getId());
        }
        System.out.println("IDs unice (" + ids.size() + "): " + ids);
    }

    private static void raportLunar(List<Tranzactie> tranzactii) {
        Map<String, double[]> raport = new TreeMap<>();
        for (Tranzactie tranzactie : tranzactii) {
            String luna = tranzactie.getData().substring(0, 7);
            double[] sume = raport.computeIfAbsent(luna, k -> new double[2]);
            if (tranzactie.getTip() == TipTranzactie.CREDIT) {
                sume[0] += tranzactie.getSuma();
            } else {
                sume[1] += tranzactie.getSuma();
            }
        }

        for (Map.Entry<String, double[]> entry : raport.entrySet()) {
            double[] sume = entry.getValue();
            System.out.printf(Locale.US, "%s: CREDIT %.2f RON, DEBIT %.2f RON%n", entry.getKey(), sume[0], sume[1]);
        }
    }

    private static void top(List<Tranzactie> tranzactii, int limit) {
        List<Tranzactie> copie = new ArrayList<>(tranzactii);
        Collections.sort(copie, Comparator.comparingDouble(Tranzactie::getSuma).reversed());
        System.out.println("Top " + limit + ":");
        for (int i = 0; i < limit && i < copie.size(); i++) {
            System.out.println(copie.get(i));
        }
    }

    private static void minMax(List<Tranzactie> tranzactii) {
        Comparator<Tranzactie> comparator = Comparator.comparingDouble(Tranzactie::getSuma);
        System.out.println("MIN: " + Collections.min(tranzactii, comparator));
        System.out.println("MAX: " + Collections.max(tranzactii, comparator));
    }

    private static void cmeDemo(List<Tranzactie> tranzactii) {
        try {
            for (Tranzactie tranzactie : tranzactii) {
                tranzactii.remove(tranzactie);
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("ConcurrentModificationException prins: modificare in iteratie detectata.");
        }
    }

    private static void afiseaza(List<Tranzactie> tranzactii) {
        for (Tranzactie tranzactie : tranzactii) {
            System.out.println(tranzactie);
        }
    }
}
