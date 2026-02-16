package com.ecommerce.association.services;

import com.ecommerce.association.algorithms.Apriori;
import com.ecommerce.association.algorithms.FPGrowth;
import com.ecommerce.association.db.MongoDBConnection;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

import java.util.*;

public class RuleMiningService {
    public void runMining() {
        MongoCollection<Document> collection = MongoDBConnection.getDatabase().getCollection("transactions");

        List<Set<String>> transactions = new ArrayList<>();

        for (Document doc : collection.find()) {
            List<String> items = doc.getList("items", String.class);
            transactions.add(new HashSet<>(items));
        }

        System.out.println("=== Apriori Algorithm ===");
        Apriori apriori = new Apriori(transactions, 2);
        Map<Set<String>, Integer> aprioriResults = apriori.run();
        for (Map.Entry<Set<String>, Integer> entry : aprioriResults.entrySet()) {
            System.out.println(entry.getKey() + " => support: " + entry.getValue());
        }

        System.out.println("\n=== FP-Growth Algorithm ===");
        FPGrowth fpg = new FPGrowth(transactions, 2);
        Map<List<String>, Integer> fpResults = fpg.run();
        for (Map.Entry<List<String>, Integer> entry : fpResults.entrySet()) {
            System.out.println(entry.getKey() + " => support: " + entry.getValue());
        }
    }
}
