package com.wikisearch.index;

import com.wikisearch.model.Document;

import java.util.*;

public class InvertedIndex {

    // token -> (docId -> list of positions)
    private final Map<String, Map<Integer, List<Integer>>> index = new HashMap<>();

    // Map to store document titles for quick access
    private final Map<Integer, String> docTitles = new HashMap<>();

    // Stopwords set
    private static final Set<String> STOPWORDS = Set.of(
            // Articles & Determiners
            "a", "an", "the", "this", "that", "these", "those", "some", "any", "all", "every",

            // Conjunctions
            "and", "or", "but", "so", "for", "nor", "yet", "if", "because", "while", "as", "until", "than",

            // Prepositions
            "of", "to", "in", "on", "at", "by", "with", "from", "about", "above", "across", "after",
            "against", "around", "before", "behind", "below", "beneath", "beside", "between",
            "beyond", "down", "during", "into", "near", "off", "out", "over", "through", "under", "up", "upon",

            // Pronouns
            "i", "you", "he", "she", "it", "we", "they", "me", "him", "her", "us", "them", "my", "your",
            "his", "its", "our", "their", "myself", "yourself", "himself", "herself", "itself",
            "ourselves", "yourselves", "themselves", "what", "which", "who", "whom", "whose",

            // Auxiliary Verbs (Helping Verbs)
            "be", "is", "am", "are", "was", "were", "been", "being", "have", "has", "had", "having",
            "do", "does", "did", "doing", "will", "would", "shall", "should", "can", "could", "may",
            "might", "must",

            // Common Adverbs & Others
            "not", "no", "very", "too", "just", "only", "also", "again", "then", "there", "here",
            "when", "where", "why", "how", "such", "own", "other"
    );

    /**
     * Build positional index.
     */
    public void buildIndex(List<Document> documents) {
        for (Document doc : documents) {
            docTitles.put(doc.getId(), doc.getTitle()); // store title for quick lookup

            String[] tokens = doc.getText().toLowerCase().split("\\s+");

            for (int position = 0; position < tokens.length; position++) {
                String token = tokens[position];
                if (token.isBlank() || STOPWORDS.contains(token)) continue;

                index
                        .computeIfAbsent(token, k -> new HashMap<>())
                        .computeIfAbsent(doc.getId(), k -> new ArrayList<>())
                        .add(position);
            }
        }
    }

    /**
     * Search documents containing all query terms (basic AND search).
     */
    public Set<Integer> search(String query) {
        String[] tokens = query.toLowerCase().split("\\W+");
        List<String> terms = new ArrayList<>();
        for (String token : tokens) {
            if (!token.isBlank() && !STOPWORDS.contains(token)) {
                terms.add(token);
            }
        }

        if (terms.isEmpty()) return Collections.emptySet();

        // Step 1: Candidate documents containing the first term
        Map<Integer, List<Integer>> firstTermPostings = index.get(terms.get(0));
        if (firstTermPostings == null) return Collections.emptySet();
        Set<Integer> candidateDocs = new HashSet<>(firstTermPostings.keySet());

        // Step 2: Check each candidate for phrase match
        Set<Integer> phraseDocs = new HashSet<>();
        for (Integer docId : candidateDocs) {
            List<Integer> positions = firstTermPostings.get(docId);
            for (int pos : positions) {
                boolean match = true;
                for (int i = 1; i < terms.size(); i++) {
                    List<Integer> nextPositions = index.get(terms.get(i)).getOrDefault(docId, Collections.emptyList());
                    if (!nextPositions.contains(pos + i)) {
                        match = false;
                        break;
                    }
                }
                if (match) {
                    phraseDocs.add(docId);
                    break; // one match is enough
                }
            }
        }
        return phraseDocs;
    }


    /**
     * Get the title of a document by ID.
     */
    public String getTitle(int docId) {
        return docTitles.get(docId);
    }

    /**
     * Get positions of a term in a document.
     */
    public List<Integer> getPositions(String term, int docId) {
        Map<Integer, List<Integer>> postings = index.get(term.toLowerCase());
        if (postings != null) {
            return postings.getOrDefault(docId, Collections.emptyList());
        }
        return Collections.emptyList();
    }
}
