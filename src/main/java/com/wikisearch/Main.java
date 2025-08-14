package com.wikisearch;

import com.wikisearch.index.InvertedIndex;
import com.wikisearch.model.Document;
import com.wikisearch.utils.JsonReader;
import com.wikisearch.utils.TextProcessor;

import java.io.IOException;
import java.util.*;

public class Main {
    public static void main(String[] args) {

        String folderPath = "E:/WikeSearch/json_files";

        try {
            // Step 1: Read all documents
            List<Document> docs = JsonReader.readAllJson(folderPath);

            // Step 2: Clean text
            docs.forEach(doc -> {
                String cleaned = TextProcessor.CleanText(doc.getText());
                doc.setText(cleaned);
            });

            // Step 3: Map for ID → Title
            Map<Integer, String> idToTitle = new HashMap<>();
            docs.forEach(doc -> idToTitle.put(doc.getId(), doc.getTitle()));

            // Step 4: Build inverted index
            InvertedIndex index = new InvertedIndex();
            index.buildIndex(docs);

            // Example search query
            String query = "Japan earthquake";
            Set<Integer> results = index.search(query);

            if (!results.isEmpty()) {
                // Get the first document ID (smallest ID for consistency)
                Integer firstId = results.stream().sorted().findFirst().orElse(null);
                if (firstId != null) {
                    System.out.println("First match for '" + query + "':");
                    System.out.println(firstId + " → " + idToTitle);
                }
            } else {
                System.out.println("No documents found for: " + query);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
