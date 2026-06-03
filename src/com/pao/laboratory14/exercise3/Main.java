package com.pao.laboratory14.exercise3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Bonus — Alocare Automata de Sali pentru Evenimente
 * <p>
 * Problema clasica de interviu: date N evenimente cu intervale [start, end],
 * gaseste numarul minim de sali necesare si atribuie fiecare eveniment la o sala.
 * <p>
 * Doua variante demonstrate:
 * Varianta 1 — greedy simplu O(N^2): prima sala disponibila
 * Varianta 2 — PriorityQueue O(N log N): min-heap de ore de final
 */
public class Main {

    private static class Eveniment {
        private final String nume;
        private final int startMin;
        private final int endMin;

        Eveniment(String nume, int startMin, int endMin) {
            this.nume = nume;
            this.startMin = startMin;
            this.endMin = endMin;
        }

        String nume() {
            return nume;
        }

        int startMin() {
            return startMin;
        }

        int endMin() {
            return endMin;
        }
    }

    /**
     * Converteste "HH:MM" in minute intregi de la miezul noptii.
     */
    private static int toMin(String hhmm) {
        String[] p = hhmm.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    /**
     * Converteste minute intregi inapoi in "HH:MM".
     */
    private static String toHHMM(int min) {
        return String.format("%02d:%02d", min / 60, min % 60);
    }

    private static class Sala {
        private final int id;
        private final int endMin;

        Sala(int id, int endMin) {
            this.id = id;
            this.endMin = endMin;
        }

        int id() {
            return id;
        }

        int endMin() {
            return endMin;
        }
    }

    public static void main(String[] args) {
        List<Eveniment> evenimente = new ArrayList<>(List.of(
                new Eveniment("Concert", toMin("09:00"), toMin("11:00")),
                new Eveniment("Teatru", toMin("09:30"), toMin("10:30")),
                new Eveniment("Standup", toMin("10:00"), toMin("12:00")),
                new Eveniment("Balet", toMin("11:00"), toMin("12:30")),
                new Eveniment("Opera", toMin("11:15"), toMin("13:00")),
                new Eveniment("Gala", toMin("13:00"), toMin("15:00")),
                new Eveniment("Festival", toMin("14:00"), toMin("16:00")),
                new Eveniment("Afterparty", toMin("15:30"), toMin("17:00"))
        ));
        evenimente.sort(Comparator.comparingInt(Eveniment::startMin));

        System.out.println("=== Greedy simplu O(N^2) ===");
        int camereGreedy = greedy(evenimente);

        System.out.println();
        System.out.println("=== PriorityQueue O(N log N) ===");
        int camerePq = priorityQueue(evenimente);
        System.out.println("Numar minim sali: " + camerePq);

        if (camereGreedy == camerePq) {
            System.out.println("Ambele variante dau acelasi rezultat.");
        }
    }

    private static int greedy(List<Eveniment> evenimente) {
        List<Integer> rooms = new ArrayList<>();
        for (Eveniment e : evenimente) {
            int roomIndex = -1;
            for (int i = 0; i < rooms.size(); i++) {
                if (rooms.get(i) <= e.startMin()) {
                    roomIndex = i;
                    break;
                }
            }
            if (roomIndex == -1) {
                rooms.add(e.endMin());
                roomIndex = rooms.size() - 1;
            } else {
                rooms.set(roomIndex, e.endMin());
            }

            System.out.printf("%-14s (%s - %s) -> Sala #%d%n",
                    e.nume(), toHHMM(e.startMin()), toHHMM(e.endMin()), roomIndex + 1);
        }
        System.out.println("Numar minim sali: " + rooms.size());
        return rooms.size();
    }

    private static int priorityQueue(List<Eveniment> evenimente) {
        PriorityQueue<Sala> pq = new PriorityQueue<>(Comparator.comparingInt(Sala::endMin));
        int nextRoom = 1;
        int maxRooms = 0;

        for (Eveniment e : evenimente) {
            if (!pq.isEmpty() && pq.peek().endMin() <= e.startMin()) {
                Sala free = pq.poll();
                pq.offer(new Sala(free.id(), e.endMin()));
                System.out.printf("%-14s (%s - %s) -> Sala #%d%n",
                        e.nume(), toHHMM(e.startMin()), toHHMM(e.endMin()), free.id());
            } else {
                int id = nextRoom++;
                pq.offer(new Sala(id, e.endMin()));
                System.out.printf("%-14s (%s - %s) -> Sala #%d%n",
                        e.nume(), toHHMM(e.startMin()), toHHMM(e.endMin()), id);
            }
            maxRooms = Math.max(maxRooms, pq.size());
        }
        return maxRooms;
    }
}
