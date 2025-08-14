package com.wikisearch.utils;

public class TextProcessor {

    public static String CleanText(String text) {

        // Remove HTML tags
        String noHtml = text.replaceAll("<[^>]*>", " ");

        // Lowercase
        String lower = noHtml.toLowerCase();

        // Remove punctuation
        String cleaned = lower.replaceAll("[^a-z0-9\\s]", " ");

        // Collapse multiple spaces
        return cleaned.replaceAll("\\s+", " ").trim();

    }
}
