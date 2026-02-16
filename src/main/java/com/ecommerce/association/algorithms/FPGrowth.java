package com.ecommerce.association.algorithms;

import java.util.*;

public class FPGrowth {

    private List<Set<String>> transactions;
    private int minSupport;

    public FPGrowth(List<Set<String>> transactions, int minSupport) {
        this.transactions = transactions;
        this.minSupport = minSupport;
    }

    // Node of FP-Tree
    static class FPNode {
        String item;
        int count;
        FPNode parent;
        Map<String, FPNode> children = new HashMap<>();

        FPNode(String item, FPNode parent) {
            this.item = item;
            this.count = 1;
            this.parent = parent;
        }
    }

    public Map<List<String>, Integer> run() {
        // Step 1: count item frequencies
        Map<String, Integer> itemFrequency = new HashMap<>();
        for (Set<String> transaction : transactions) {
            for (String item : transaction) {
                itemFrequency.put(item, itemFrequency.getOrDefault(item, 0) + 1);
            }
        }

        // remove items below minSupport
        itemFrequency.entrySet().removeIf(e -> e.getValue() < minSupport);

        // sort items by frequency (descending order)
        List<String> frequentItems = new ArrayList<>(itemFrequency.keySet());
        frequentItems.sort((a, b) -> itemFrequency.get(b) - itemFrequency.get(a));

        // Step 2: Build FP-tree
        FPNode root = new FPNode(null, null);
        for (Set<String> transaction : transactions) {
            List<String> ordered = new ArrayList<>();
            for (String item : frequentItems) {
                if (transaction.contains(item)) {
                    ordered.add(item);
                }
            }
            insertTransaction(root, ordered);
        }

        // Print FP-tree
        System.out.println("=== FP-Tree ===");
        printTree(root, "", true);


        // Step 3: Mine the FP-tree
        Map<List<String>, Integer> patterns = new HashMap<>();
        mineTree(root, new ArrayList<>(), patterns);

        return patterns;
    }

    // Insert a transaction into the FP-tree
    private void insertTransaction(FPNode root, List<String> items) {
        FPNode current = root;
        for (String item : items) {
            FPNode child = current.children.get(item);
            if (child == null) {
                child = new FPNode(item, current);
                current.children.put(item, child);
            } else {
                child.count++;
            }
            current = child;
        }
    }

    // Print the FP-tree in hierarchical form
    private void printTree(FPNode node, String prefix, boolean isLast) {
    int count = node.count;
    if (node.item != null) {
        System.out.println(prefix + (isLast ? "└── " : "├── ") + node.item + " (" + count + ")");
    }
    List<FPNode> children = new ArrayList<>(node.children.values());
    for (int i = 0; i < children.size(); i++) {
        printTree(children.get(i), prefix + (isLast ? "    " : "│   "), i == children.size() - 1);
    }
}


    // Mine FP-tree (simple DFS-based pattern collection)
    private void mineTree(FPNode node, List<String> prefix, Map<List<String>, Integer> patterns) {
        for (FPNode child : node.children.values()) {
            List<String> newPrefix = new ArrayList<>(prefix);
            newPrefix.add(child.item);
            patterns.put(newPrefix, child.count);

            mineTree(child, newPrefix, patterns);
        }
    }

    // === Example driver ===
    public static void main(String[] args) {
        List<Set<String>> transactions = new ArrayList<>();
        transactions.add(new HashSet<>(Arrays.asList("Milk", "Bread", "Eggs")));
        transactions.add(new HashSet<>(Arrays.asList("Bread", "Butter")));
        transactions.add(new HashSet<>(Arrays.asList("Milk", "Bread", "Butter", "Eggs")));
        transactions.add(new HashSet<>(Arrays.asList("Bread", "Eggs")));
        transactions.add(new HashSet<>(Arrays.asList("Milk", "Bread", "Butter")));

        FPGrowth fpg = new FPGrowth(transactions, 2);
        Map<List<String>, Integer> patterns = fpg.run();

        System.out.println("\n=== Mined Patterns ===");
        for (Map.Entry<List<String>, Integer> entry : patterns.entrySet()) {
            System.out.println(entry.getKey() + " => support: " + entry.getValue());
        }
    }
}
