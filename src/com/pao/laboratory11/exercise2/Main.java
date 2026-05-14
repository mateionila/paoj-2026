package com.pao.laboratory11.exercise2;

import com.pao.laboratory11.exercise1.Transaction;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        try {
            run();
        } catch (IOException e) {
            return;
        }
    }

    private static void run() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String first = nextNonEmpty(br);
        if (first == null) {
            return;
        }

        int n = Integer.parseInt(first);
        List<Tx> txs = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String[] p = nextNonEmpty(br).split("\\s+");
            txs.add(new Tx(
                    Integer.parseInt(p[0]),
                    Double.parseDouble(p[1]),
                    p[2],
                    p[3],
                    p[4],
                    p[5]));
        }

        int q = Integer.parseInt(nextNonEmpty(br));
        for (int i = 0; i < q; i++) {
            String[] p = nextNonEmpty(br).split("\\s+");

            switch (p[0]) {
                case "REPORT_MONTH":
                    reportMonth(txs, p[1]);
                    break;
                case "REPORT_ACCOUNT":
                    reportAccount(txs, p[1]);
                    break;
                case "TOP_CHANNELS":
                    topChannels(txs, Integer.parseInt(p[1]));
                    break;
                default:
                    break;
            }
        }
    }

    private static void reportMonth(List<Tx> txs, String month) {
        double total = txs.stream()
                .filter(tx -> tx.getDate().startsWith(month))
                .mapToDouble(Tx::getAmount)
                .sum();
        long count = txs.stream()
                .filter(tx -> tx.getDate().startsWith(month))
                .count();
        System.out.printf(Locale.US, "MONTH %s total=%.2f count=%d%n", month, total, count);
    }

    private static void reportAccount(List<Tx> txs, String account) {
        double total = txs.stream()
                .filter(tx -> tx.getAccount().equals(account))
                .mapToDouble(Tx::getAmount)
                .sum();
        long count = txs.stream()
                .filter(tx -> tx.getAccount().equals(account))
                .count();
        System.out.printf(Locale.US, "ACCOUNT %s total=%.2f count=%d%n", account, total, count);
    }

    private static void topChannels(List<Tx> txs, int k) {
        Map<String, Long> counts = txs.stream()
                .collect(Collectors.groupingBy(Tx::getChannel, Collectors.counting()));

        if (counts.isEmpty()) {
            System.out.println("NONE");
            return;
        }

        counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(k)
                .forEach(entry -> System.out.println(entry.getKey() + " " + entry.getValue()));
    }

    private static String nextNonEmpty(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            if (!line.trim().isEmpty()) {
                return line.trim();
            }
        }
        return null;
    }

    private static class Tx extends Transaction {
        private final String account;

        private Tx(int id, double amount, String date, String country, String channel, String account) {
            super(id, amount, date, country, channel);
            this.account = account;
        }

        public String getAccount() {
            return account;
        }
    }
}
