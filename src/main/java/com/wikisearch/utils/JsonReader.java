package com.wikisearch.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikisearch.model.Document;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class JsonReader {

    public static List<Document> readAllJson(String folderPath) throws IOException {

        List<Document> documents = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        Files.walk(Paths.get(folderPath))
                .filter(path -> path.toString().endsWith(".json"))
                .forEach(path -> {
                    try {
                        JsonNode root = mapper.readTree(path.toFile());

                        // If the JSON file contains an array of documents
                        if (root.isArray()) {
                            for (JsonNode node : root) {
                                int id = node.path("id").asInt(-1);
                                String title = node.path("title").asText("Untitled");
                                String content = node.path("text").asText("");
                                documents.add(new Document(id, title, content));
                            }
                        }
                    } catch (IOException e) {
                        System.err.println("Error reading file: " + path + " -> " + e.getMessage());
                    }
                });

        return documents;
    }
}
