package com.pao.laboratory09.exercise3;

import java.util.LinkedList;
import java.util.Queue;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        CoadaTranzactii coada = new CoadaTranzactii(5);
        ProcessorThread processor = new ProcessorThread(coada);
        Thread firProcessor = new Thread(processor);

        ATMThread atm1 = new ATMThread(1, coada);
        ATMThread atm2 = new ATMThread(2, coada);
        ATMThread atm3 = new ATMThread(3, coada);

        firProcessor.start();
        atm1.start();
        atm2.start();
        atm3.start();

        atm1.join();
        atm2.join();
        atm3.join();

        processor.opreste();
        coada.trezeste();
        firProcessor.join();

        System.out.println("Toate tranzactiile procesate. Total: " + processor.getTotal());
    }

    static class Tranzactie {
        private int id;
        private double suma;
        private String data;

        Tranzactie(int id, double suma, String data) {
            this.id = id;
            this.suma = suma;
            this.data = data;
        }

        @Override
        public String toString() {
            return String.format("Tranzactie #%d %.2f RON", id, suma);
        }
    }

    static class CoadaTranzactii {
        private Queue<Tranzactie> tranzactii = new LinkedList<>();
        private int capacitate;

        CoadaTranzactii(int capacitate) {
            this.capacitate = capacitate;
        }

        synchronized void adauga(Tranzactie tranzactie, int atmId) throws InterruptedException {
            while (tranzactii.size() == capacitate) {
                System.out.println("[ATM-" + atmId + "] astept loc...");
                wait();
            }
            tranzactii.add(tranzactie);
            notifyAll();
        }

        synchronized Tranzactie extrage(boolean activ) throws InterruptedException {
            while (tranzactii.isEmpty() && activ) {
                wait();
            }
            if (tranzactii.isEmpty()) {
                return null;
            }
            Tranzactie tranzactie = tranzactii.poll();
            notifyAll();
            return tranzactie;
        }

        synchronized void trezeste() {
            notifyAll();
        }
    }

    static class ATMThread extends Thread {
        private static int urmatorulId = 1;

        private int id;
        private CoadaTranzactii coada;

        ATMThread(int id, CoadaTranzactii coada) {
            this.id = id;
            this.coada = coada;
        }

        @Override
        public void run() {
            for (int i = 0; i < 4; i++) {
                try {
                    Tranzactie tranzactie = new Tranzactie(genereazaId(), 100 + id * 10 + i, "2024-05-01");
                    System.out.println("[ATM-" + id + "] trimite: " + tranzactie);
                    coada.adauga(tranzactie, id);
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }

        private static synchronized int genereazaId() {
            return urmatorulId++;
        }
    }

    static class ProcessorThread implements Runnable {
        private volatile boolean activ = true;
        private CoadaTranzactii coada;
        private int total;

        ProcessorThread(CoadaTranzactii coada) {
            this.coada = coada;
        }

        void opreste() {
            activ = false;
        }

        int getTotal() {
            return total;
        }

        @Override
        public void run() {
            while (true) {
                try {
                    Tranzactie tranzactie = coada.extrage(activ);
                    if (tranzactie == null) {
                        return;
                    }
                    Thread.sleep(80);
                    total++;
                    System.out.printf("[Processor] Factura #%d - %.2f RON | %s%n",
                            tranzactie.id, tranzactie.suma, tranzactie.data);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }
}
