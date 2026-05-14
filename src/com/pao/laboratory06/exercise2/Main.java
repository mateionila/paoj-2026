package com.pao.laboratory06.exercise2;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = Integer.parseInt(in.nextLine().trim());
        List<Colaborator> colaboratori = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            Scanner lineScanner = new Scanner(in.nextLine());
            String tip = lineScanner.next();
            Colaborator c;
            if (tip.equals("CIM")) {
                c = new CIMColaborator();
            } else if (tip.equals("PFA")) {
                c = new PFAColaborator();
            } else if (tip.equals("SRL")) {
                c = new SRLColaborator();
            } else {
                throw new IllegalArgumentException("Tip necunoscut: " + tip);
            }
            c.citeste(lineScanner);
            colaboratori.add(c);
        }

        for (Colaborator colaborator : colaboratori) {
            colaborator.afiseaza();
        }

        Colaborator max = null;
        for (Colaborator colaborator : colaboratori) {
            if (max == null || colaborator.calculeazaVenitNetAnual() > max.calculeazaVenitNetAnual()) {
                max = colaborator;
            }
        }
        System.out.print("\nColaborator cu venit net maxim: ");
        if (max != null) {
            max.afiseaza();
        }

        System.out.println("\nColaboratori persoane juridice:");
        for (Colaborator colaborator : colaboratori) {
            if (colaborator instanceof PersoanaJuridica) {
                colaborator.afiseaza();
            }
        }

        Map<TipColaborator, Double> suma = new EnumMap<>(TipColaborator.class);
        Map<TipColaborator, Integer> numar = new EnumMap<>(TipColaborator.class);
        for (Colaborator colaborator : colaboratori) {
            TipColaborator tip = colaborator.getTip();
            suma.put(tip, suma.getOrDefault(tip, 0.0) + colaborator.calculeazaVenitNetAnual());
            numar.put(tip, numar.getOrDefault(tip, 0) + 1);
        }

        System.out.println("\nSume și număr colaboratori pe tip:");
        TipColaborator[] tipuri = TipColaborator.values();
        for (int i = 0; i < tipuri.length; i++) {
            TipColaborator tip = tipuri[i];
            String line;
            if (suma.containsKey(tip)) {
                line = String.format("%s: suma = %.2f lei, număr = %d", tip, suma.get(tip), numar.get(tip));
            } else {
                line = tip + ": suma = nu lei, număr = null";
            }
            if (i == tipuri.length - 1) {
                System.out.print(line);
            } else {
                System.out.println(line);
            }
        }
    }
}
