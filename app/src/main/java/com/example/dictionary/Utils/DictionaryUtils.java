package com.example.dictionary.Utils;

import com.example.dictionary.Models.ApiResponse;
import com.example.dictionary.Models.Definitions;
import com.example.dictionary.Models.Meanings;
import com.example.dictionary.Models.Phonetics;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Pure Java formatting, sanitization, and model-aggregation helpers.
 */
public final class DictionaryUtils {

    private DictionaryUtils() {
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Trims whitespace and normalizes a search query to lowercase.
     */
    public static String sanitizeQuery(String query) {
        if (query == null) {
            return "";
        }
        return query.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    /**
     * Normalizes phonetic audio URLs returned by dictionaryapi.dev.
     * Handles full https/http URLs, protocol-relative URLs (//...), and empty strings.
     */
    public static String normalizeAudioUrl(String rawAudioUrl) {
        if (!isNotBlank(rawAudioUrl)) {
            return "";
        }
        String trimmed = rawAudioUrl.trim();
        if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            return trimmed;
        }
        if (trimmed.startsWith("//")) {
            return "https:" + trimmed;
        }
        return "https://" + trimmed;
    }

    /**
     * Filters out phonetics entries that carry neither transcription text nor an audio URL.
     */
    public static List<Phonetics> filterDisplayablePhonetics(ApiResponse response) {
        List<Phonetics> result = new ArrayList<>();
        if (response == null) {
            return result;
        }
        for (Phonetics item : response.getPhonetics()) {
            if (item == null) {
                continue;
            }
            if (isNotBlank(item.getText()) || isNotBlank(item.getAudio())) {
                result.add(item);
            }
        }
        if (result.isEmpty() && isNotBlank(response.getPhonetic())) {
            Phonetics fallback = new Phonetics();
            fallback.setText(response.getPhonetic().trim());
            result.add(fallback);
        }
        return result;
    }

    /**
     * Deduplicates a list of terms while preserving order and removing blank entries.
     */
    public static List<String> deduplicateTerms(List<String> terms) {
        Set<String> unique = new LinkedHashSet<>();
        if (terms != null) {
            for (String term : terms) {
                if (isNotBlank(term)) {
                    unique.add(term.trim());
                }
            }
        }
        return new ArrayList<>(unique);
    }

    /**
     * Merges multiple term lists into a single deduplicated, order-preserving list.
     */
    @SafeVarargs
    public static List<String> mergeUniqueTerms(List<String>... lists) {
        Set<String> unique = new LinkedHashSet<>();
        if (lists != null) {
            for (List<String> list : lists) {
                if (list == null) {
                    continue;
                }
                for (String term : list) {
                    if (isNotBlank(term)) {
                        unique.add(term.trim());
                    }
                }
            }
        }
        return new ArrayList<>(unique);
    }

    /**
     * Joins a list of terms with ", " after deduplication.
     */
    public static String formatTerms(List<String> terms) {
        List<String> unique = deduplicateTerms(terms);
        if (unique.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < unique.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(unique.get(i));
        }
        return sb.toString();
    }

    /**
     * Returns a formatted share/copy summary for an ApiResponse.
     */
    public static String formatShareSummary(ApiResponse response) {
        if (response == null || !isNotBlank(response.getWord())) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(response.getWord().trim());
        String phoneticText = pickBestPhoneticText(response);
        if (isNotBlank(phoneticText)) {
            sb.append(" ").append(phoneticText);
        }
        sb.append("\n");

        List<Meanings> meanings = response.getMeanings();
        for (Meanings meaning : meanings) {
            if (meaning == null) {
                continue;
            }
            if (isNotBlank(meaning.getPartOfSpeech())) {
                sb.append("\n[").append(meaning.getPartOfSpeech().trim()).append("]\n");
            }
            List<Definitions> definitions = meaning.getDefinitions();
            int limit = Math.min(definitions.size(), 3);
            for (int i = 0; i < limit; i++) {
                Definitions def = definitions.get(i);
                if (def != null && isNotBlank(def.getDefinition())) {
                    sb.append(i + 1).append(". ").append(def.getDefinition().trim()).append("\n");
                    if (isNotBlank(def.getExample())) {
                        sb.append("   Example: \"").append(def.getExample().trim()).append("\"\n");
                    }
                }
            }
            String syns = formatTerms(meaning.getSynonyms());
            if (isNotBlank(syns)) {
                sb.append("   Synonyms: ").append(syns).append("\n");
            }
        }
        return sb.toString().trim();
    }

    /**
     * Merges multiple ApiResponse entries for a word (e.g., homographs) into a single combined response.
     */
    public static ApiResponse mergeResponses(List<ApiResponse> responses) {
        if (responses == null || responses.isEmpty()) {
            return null;
        }
        ApiResponse first = responses.get(0);
        if (responses.size() == 1) {
            return first;
        }
        ApiResponse merged = new ApiResponse();
        merged.setWord(first != null ? first.getWord() : "");
        merged.setPhonetic(first != null ? first.getPhonetic() : "");

        List<Phonetics> allPhonetics = new ArrayList<>();
        List<Meanings> allMeanings = new ArrayList<>();
        List<String> allSources = new ArrayList<>();
        Set<String> seenPhoneticKeys = new LinkedHashSet<>();

        for (ApiResponse entry : responses) {
            if (entry == null) {
                continue;
            }
            if (!isNotBlank(merged.getWord()) && isNotBlank(entry.getWord())) {
                merged.setWord(entry.getWord());
            }
            if (!isNotBlank(merged.getPhonetic()) && isNotBlank(entry.getPhonetic())) {
                merged.setPhonetic(entry.getPhonetic());
            }
            for (Phonetics p : entry.getPhonetics()) {
                if (p == null) {
                    continue;
                }
                String key = p.getText().trim() + "|" + p.getAudio().trim();
                if (seenPhoneticKeys.add(key)) {
                    allPhonetics.add(p);
                }
            }
            allMeanings.addAll(entry.getMeanings());
            allSources.addAll(entry.getSourceUrls());
        }
        merged.setPhonetics(allPhonetics);
        merged.setMeanings(allMeanings);
        merged.setSourceUrls(deduplicateTerms(allSources));
        return merged;
    }

    /**
     * Picks the first non-blank phonetic transcription text for display or sharing.
     */
    public static String pickBestPhoneticText(ApiResponse response) {
        if (response == null) {
            return "";
        }
        if (isNotBlank(response.getPhonetic())) {
            return response.getPhonetic().trim();
        }
        for (Phonetics item : response.getPhonetics()) {
            if (item != null && isNotBlank(item.getText())) {
                return item.getText().trim();
            }
        }
        return "";
    }
}
