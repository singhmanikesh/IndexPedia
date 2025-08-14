package com.wikisearch;

import com.wikisearch.model.Document;
import com.wikisearch.utils.JsonReader;
import com.wikisearch.utils.TextProcessor;

import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        String folderPath = "E:/WikeSearch/json_files";

        try {
            List<Document> docs = JsonReader.readAllJson(folderPath);

            // Clean text for each document
            docs.forEach(doc -> {
                String cleaned = TextProcessor.CleanText(doc.getText());
                doc.setText(cleaned);
            });

            // Debug: print first document
            if (!docs.isEmpty()) {
                System.out.println("First document: " + docs.get(600).getTitle());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
