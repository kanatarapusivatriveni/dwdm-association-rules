package com.ecommerce.association.algorithms;

import java.util.*;
public class Apriori {

    private List<Set<String>> transactions;
    private int minSupport;

    public Apriori(List<Set<String>> transactions, int minSupport) {
        this.transactions = transactions;
        this.minSupport = minSupport;
    }

    public Map<Set<String>, Integer> run() {
        Map<Set<String>, Integer> allFrequentItemsets = new HashMap<>();

        // Step 1: generate 1-itemsets
        Map<Set<String>, Integer> candidate = generateInitialCandidates();
        Map<Set<String>, Integer> frequent = filterBySupport(candidate);

        while (!frequent.isEmpty()) {
            allFrequentItemsets.putAll(frequent);

            // Step 2: generate next candidates from frequent itemsets
            candidate = generateNextCandidates(frequent.keySet());
            // Step 3: filter by support
            frequent = filterBySupport(candidate);
        }

        return allFrequentItemsets;
    }

    private Map<Set<String>, Integer> generateInitialCandidates() {
        Map<Set<String>, Integer> candidateCounts = new HashMap<>();
        for (Set<String> transaction : transactions) {
            for (String item : transaction) {
                Set<String> itemset = new HashSet<>();
                itemset.add(item);
                candidateCounts.put(itemset, candidateCounts.getOrDefault(itemset, 0) + 1);
            }
        }
        return candidateCounts;
    }

    private Map<Set<String>, Integer> generateNextCandidates(Set<Set<String>> frequentItemsets) {
        Map<Set<String>, Integer> candidates = new HashMap<>();

        List<Set<String>> frequentList = new ArrayList<>(frequentItemsets);

        for (int i = 0; i < frequentList.size(); i++) {
            for (int j = i + 1; j < frequentList.size(); j++) {
                Set<String> set1 = frequentList.get(i);
                Set<String> set2 = frequentList.get(j);

                Set<String> union = new HashSet<>(set1);
                union.addAll(set2);

                if (union.size() == set1.size() + 1) {
                    candidates.put(union, 0);
                }
            }
        }

        // count support
        for (Set<String> transaction : transactions) {
            for (Set<String> candidate : candidates.keySet()) {
                if (transaction.containsAll(candidate)) {
                    candidates.put(candidate, candidates.get(candidate) + 1);
                }
            }
        }

        return candidates;
    }

    private Map<Set<String>, Integer> filterBySupport(Map<Set<String>, Integer> candidates) {
        Map<Set<String>, Integer> frequent = new HashMap<>();
        for (Map.Entry<Set<String>, Integer> entry : candidates.entrySet()) {
            if (entry.getValue() >= minSupport) {
                frequent.put(entry.getKey(), entry.getValue());
            }
        }
        return frequent;
    }
}
