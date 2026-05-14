package com.pao.laboratory10.exercise1;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LinkedList<Tranzactie> coada = new LinkedList<>();

        while (scanner.hasNext()) {
            String comanda = scanner.next();

            if (comanda.equals("ENQUEUE")) {
                coada.addLast(citesteTranzactie(scanner));
            } else if (comanda.equals("PUSH")) {
                coada.addFirst(citesteTranzactie(scanner));
            } else if (comanda.equals("DEQUEUE")) {
                eliminaPrimul(coada, "Procesat");
            } else if (comanda.equals("POP")) {
                eliminaPrimul(coada, "Extras");
            } else if (comanda.equals("REMOVE_DEBIT")) {
                int eliminate = eliminaDebit(coada);
                System.out.println("Eliminat " + eliminate + " tranzactii DEBIT.");
            } else if (comanda.equals("REMOVE_BELOW")) {
                double prag = scanner.nextDouble();
                int eliminate = eliminaSubPrag(coada, prag);
                System.out.printf(Locale.US, "Eliminat %d tranzactii sub %.2f RON.%n", eliminate, prag);
            } else if (comanda.equals("PRINT")) {
                for (Tranzactie tranzactie : coada) {
                    System.out.println(tranzactie);
                }
            } else if (comanda.equals("SIZE")) {
                System.out.println("Dimensiune coada: " + coada.size());
            }
        }
    }

    private static Tranzactie citesteTranzactie(Scanner scanner) {
        int id = scanner.nextInt();
        double suma = scanner.nextDouble();
        String data = scanner.next();
        TipTranzactie tip = TipTranzactie.valueOf(scanner.next());
        return new Tranzactie(id, suma, data, tip);
    }

    private static void eliminaPrimul(LinkedList<Tranzactie> coada, String mesaj) {
        if (coada.isEmpty()) {
            System.out.println("Coada goala.");
        } else {
            System.out.println(mesaj + ": " + coada.removeFirst());
        }
    }

    private static int eliminaDebit(LinkedList<Tranzactie> coada) {
        int eliminate = 0;
        Iterator<Tranzactie> iterator = coada.iterator();
        while (iterator.hasNext()) {
            Tranzactie tranzactie = iterator.next();
            if (tranzactie.getTip() == TipTranzactie.DEBIT) {
                iterator.remove();
                eliminate++;
            }
        }
        return eliminate;
    }

    private static int eliminaSubPrag(LinkedList<Tranzactie> coada, double prag) {
        int eliminate = 0;
        Iterator<Tranzactie> iterator = coada.iterator();
        while (iterator.hasNext()) {
            Tranzactie tranzactie = iterator.next();
            if (tranzactie.getSuma() < prag) {
                iterator.remove();
                eliminate++;
            }
        }
        return eliminate;
    }
}
