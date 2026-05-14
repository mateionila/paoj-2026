package com.pao.laboratory11.exercise3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collector;

public class Main {
    public static void main(String[] args) {
        List<Transaction> txs = List.of(
                new Transaction(1, 1200.00, "RO", "WEB"),
                new Transaction(2, 90.00, "RU", "ATM"),
                new Transaction(3, 6000.00, "NG", "APP"),
                new Transaction(4, 500.00, "RO", "POS"),
                new Transaction(5, 2100.00, "DE", "WEB"),
                new Transaction(6, 300.00, "RO", "ATM")
        );

        Snapshot snapshot = txs.stream().collect(toSnapshot(3));

        System.out.printf(Locale.US, "Total: %.2f RON%n", snapshot.getTotalAmount());
        System.out.println("Tari: " + snapshot.getCountByCountry());
        System.out.println("Canale: " + snapshot.getCountByChannel());
        snapshot.getTopTransactions().forEach(System.out::println);
    }

    private static Collector<Transaction, Agg, Snapshot> toSnapshot(int topN) {
        return Collector.of(
                Agg::new,
                Agg::add,
                Agg::combine,
                agg -> agg.toSnapshot(topN)
        );
    }

    private static class Agg {
        private Map<String, Long> countByCountry = new HashMap<>();
        private Map<String, Long> countByChannel = new HashMap<>();
        private List<Transaction> transactions = new ArrayList<>();
        private double totalAmount;

        private void add(Transaction tx) {
            totalAmount += tx.amount;
            transactions.add(tx);
            countByCountry.put(tx.country, countByCountry.getOrDefault(tx.country, 0L) + 1);
            countByChannel.put(tx.channel, countByChannel.getOrDefault(tx.channel, 0L) + 1);
        }

        private Agg combine(Agg other) {
            totalAmount += other.totalAmount;
            transactions.addAll(other.transactions);
            other.countByCountry.forEach((key, value) ->
                    countByCountry.put(key, countByCountry.getOrDefault(key, 0L) + value));
            other.countByChannel.forEach((key, value) ->
                    countByChannel.put(key, countByChannel.getOrDefault(key, 0L) + value));
            return this;
        }

        private Snapshot toSnapshot(int topN) {
            List<Transaction> top = new ArrayList<>(transactions);
            top.sort(Comparator.comparingDouble((Transaction tx) -> tx.amount).reversed()
                    .thenComparingInt(tx -> tx.id));
            if (top.size() > topN) {
                top = new ArrayList<>(top.subList(0, topN));
            }
            return new Snapshot(countByCountry, countByChannel, totalAmount, top);
        }
    }

    private static final class Snapshot {
        private final Map<String, Long> countByCountry;
        private final Map<String, Long> countByChannel;
        private final double totalAmount;
        private final List<Transaction> topTransactions;

        private Snapshot(Map<String, Long> countByCountry, Map<String, Long> countByChannel,
                         double totalAmount, List<Transaction> topTransactions) {
            this.countByCountry = Collections.unmodifiableMap(new HashMap<>(countByCountry));
            this.countByChannel = Collections.unmodifiableMap(new HashMap<>(countByChannel));
            this.totalAmount = totalAmount;
            this.topTransactions = Collections.unmodifiableList(new ArrayList<>(topTransactions));
        }

        public Map<String, Long> getCountByCountry() {
            return countByCountry;
        }

        public Map<String, Long> getCountByChannel() {
            return countByChannel;
        }

        public double getTotalAmount() {
            return totalAmount;
        }

        public List<Transaction> getTopTransactions() {
            return topTransactions;
        }
    }

    private static final class Transaction {
        private final int id;
        private final double amount;
        private final String country;
        private final String channel;

        private Transaction(int id, double amount, String country, String channel) {
            this.id = id;
            this.amount = amount;
            this.country = country;
            this.channel = channel;
        }

        @Override
        public String toString() {
            return String.format(Locale.US, "[%d] %.2f RON %s %s", id, amount, country, channel);
        }
    }
}
