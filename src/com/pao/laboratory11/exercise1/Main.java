package com.pao.laboratory11.exercise1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public class Main {
    private static final Set<String> HIGH_RISK_COUNTRIES =
            new HashSet<>(Arrays.asList("RU", "NG", "IR", "KP", "SY"));
    private static final int FLAG_THRESHOLD = 60;

    private static final Map<String, Integer> CHANNEL_SCORE = new HashMap<>();

    static {
        CHANNEL_SCORE.put("WEB", 15);
        CHANNEL_SCORE.put("APP", 10);
        CHANNEL_SCORE.put("CRYPTO", 30);
        CHANNEL_SCORE.put("POS", 5);
        CHANNEL_SCORE.put("ATM", 0);
    }

    private static final Predicate<Transaction> amountOverThreshold = t -> t.getAmount() >= 1000;
    private static final Predicate<Transaction> countryInRisk = t -> HIGH_RISK_COUNTRIES.contains(t.getCountry());
    private static final Predicate<Transaction> channelSuspicious =
            t -> t.getChannel().equals("WEB") || t.getChannel().equals("APP") || t.getChannel().equals("CRYPTO");
    private static final Predicate<Transaction> interestingRule =
            amountOverThreshold.or(countryInRisk).or(channelSuspicious);

    private static final Comparator<Transaction> BY_RISK_DESC_THEN_ID_ASC =
            Comparator.comparingInt(Main::riskScore).reversed().thenComparingInt(Transaction::getId);

    public static void main(String[] args) {
        try {
            run();
        } catch (IOException e) {
            System.out.println("ERR IO");
        }
    }

    private static void run() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String first = readNonEmptyLine(br);
        if (first == null) {
            return;
        }

        int n = Integer.parseInt(first);
        Map<Integer, Transaction> byId = new HashMap<>();
        List<Transaction> all = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            String[] tok = readNonEmptyLine(br).split("\\s+");
            Transaction tx = new Transaction(
                    Integer.parseInt(tok[0]),
                    Double.parseDouble(tok[1]),
                    tok[2],
                    tok[3].toUpperCase(),
                    tok[4].toUpperCase());

            byId.put(tx.getId(), tx);
            all.add(tx);
        }

        int q = Integer.parseInt(readNonEmptyLine(br));
        for (int i = 0; i < q; i++) {
            String[] cmd = readNonEmptyLine(br).split("\\s+");
            String op = cmd[0].toUpperCase();

            switch (op) {
                case "CHECK":
                    check(byId, Integer.parseInt(cmd[1]));
                    break;
                case "LIST_FLAGGED":
                    listFlagged(all);
                    break;
                case "TOP_RISK":
                    topRisk(all, Integer.parseInt(cmd[1]));
                    break;
                default:
                    System.out.println("ERR UNKNOWN_COMMAND");
                    break;
            }
        }
    }

    private static void check(Map<Integer, Transaction> byId, int id) {
        Transaction tx = byId.get(id);
        if (tx == null) {
            System.out.println("CHECK " + id + " => NOT_FOUND");
            return;
        }

        int score = riskScore(tx);
        System.out.println("CHECK " + id + " => " + verdict(score) + " score=" + score);
    }

    private static void listFlagged(List<Transaction> all) {
        List<Transaction> flagged = new ArrayList<>();
        for (Transaction tx : all) {
            interestingRule.test(tx);
            if (isFlagged(tx)) {
                flagged.add(tx);
            }
        }

        flagged.sort(BY_RISK_DESC_THEN_ID_ASC);
        if (flagged.isEmpty()) {
            System.out.println("NONE");
            return;
        }

        for (Transaction tx : flagged) {
            System.out.println(formatRiskLine(tx));
        }
    }

    private static void topRisk(List<Transaction> all, int k) {
        List<Transaction> ranked = new ArrayList<>(all);
        ranked.sort(BY_RISK_DESC_THEN_ID_ASC);
        int limit = Math.max(0, Math.min(k, ranked.size()));
        for (int i = 0; i < limit; i++) {
            System.out.println(formatRiskLine(ranked.get(i)));
        }
    }

    private static String readNonEmptyLine(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            if (!line.trim().isEmpty()) {
                return line.trim();
            }
        }
        return null;
    }

    private static int riskScore(Transaction tx) {
        int score = 0;

        if (tx.getAmount() >= 5000) {
            score += 70;
        } else if (tx.getAmount() >= 1000) {
            score += 40;
        } else if (tx.getAmount() >= 500) {
            score += 20;
        }

        if (tx.getAmount() <= 100) {
            score += 5;
        }

        if (countryInRisk.test(tx)) {
            score += 25;
        }

        score += CHANNEL_SCORE.getOrDefault(tx.getChannel(), 0);
        return score;
    }

    private static boolean isFlagged(Transaction tx) {
        return riskScore(tx) >= FLAG_THRESHOLD;
    }

    private static String verdict(int score) {
        return score >= FLAG_THRESHOLD ? "FLAG" : "ALLOW";
    }

    private static String formatRiskLine(Transaction tx) {
        int score = riskScore(tx);
        return "[" + tx.getId() + "] " + verdict(score) + " score=" + score;
    }
}
