package com.example.dictionary;

import com.example.dictionary.Models.ApiResponse;
import com.example.dictionary.Models.Definitions;
import com.example.dictionary.Models.Meanings;
import com.example.dictionary.Models.Phonetics;
import com.example.dictionary.Utils.DictionaryUtils;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class DictionaryUtilsTest {

    @Test
    public void sanitizeQuery_trimsCollapsesAndLowercases() {
        assertEquals("morning", DictionaryUtils.sanitizeQuery("  Morning  "));
        assertEquals("ice cream", DictionaryUtils.sanitizeQuery("  Ice   Cream "));
        assertEquals("", DictionaryUtils.sanitizeQuery("   "));
        assertEquals("", DictionaryUtils.sanitizeQuery(null));
    }

    @Test
    public void normalizeAudioUrl_handlesAllProtocolsAndBlanks() {
        assertEquals(
                "https://api.dictionaryapi.dev/media/pronunciations/en/morning-uk.mp3",
                DictionaryUtils.normalizeAudioUrl("https://api.dictionaryapi.dev/media/pronunciations/en/morning-uk.mp3")
        );
        assertEquals(
                "https://ssl.gstatic.com/dictionary/static/sounds/20200429/hello--_gb_1.mp3",
                DictionaryUtils.normalizeAudioUrl("//ssl.gstatic.com/dictionary/static/sounds/20200429/hello--_gb_1.mp3")
        );
        assertEquals(
                "http://example.com/audio.mp3",
                DictionaryUtils.normalizeAudioUrl("http://example.com/audio.mp3")
        );
        assertEquals("", DictionaryUtils.normalizeAudioUrl("   "));
        assertEquals("", DictionaryUtils.normalizeAudioUrl(null));
    }

    @Test
    public void deduplicateAndFormatTerms_preservesOrderAndRemovesDuplicates() {
        List<String> input = Arrays.asList("forenoon", " ", "yeender", "forenoon", null, "a.m.");
        assertEquals(Arrays.asList("forenoon", "yeender", "a.m."), DictionaryUtils.deduplicateTerms(input));
        assertEquals("forenoon, yeender, a.m.", DictionaryUtils.formatTerms(input));
        assertEquals("", DictionaryUtils.formatTerms(Collections.emptyList()));
    }

    @Test
    public void filterDisplayablePhonetics_dropsEmptyAndUsesFallback() {
        ApiResponse response = new ApiResponse();
        response.setPhonetic("/ˈmɔːnɪŋ/");

        Phonetics empty = new Phonetics();
        empty.setText("  ");
        empty.setAudio("");
        response.setPhonetics(Collections.singletonList(empty));

        List<Phonetics> filtered = DictionaryUtils.filterDisplayablePhonetics(response);
        assertEquals(1, filtered.size());
        assertEquals("/ˈmɔːnɪŋ/", filtered.get(0).getText());
    }

    @Test
    public void mergeResponses_combinesHomographsAndDeduplicatesPhonetics() {
        ApiResponse first = new ApiResponse();
        first.setWord("bank");
        Phonetics p1 = new Phonetics();
        p1.setText("/bæŋk/");
        p1.setAudio("https://example.com/bank.mp3");
        first.setPhonetics(Collections.singletonList(p1));
        Meanings m1 = new Meanings();
        m1.setPartOfSpeech("noun");
        first.setMeanings(Collections.singletonList(m1));

        ApiResponse second = new ApiResponse();
        second.setWord("bank");
        Phonetics p2 = new Phonetics();
        p2.setText("/bæŋk/");
        p2.setAudio("https://example.com/bank.mp3");
        second.setPhonetics(Collections.singletonList(p2));
        Meanings m2 = new Meanings();
        m2.setPartOfSpeech("verb");
        second.setMeanings(Collections.singletonList(m2));

        ApiResponse merged = DictionaryUtils.mergeResponses(Arrays.asList(first, second));
        assertNotNull(merged);
        assertEquals("bank", merged.getWord());
        assertEquals(1, merged.getPhonetics().size());
        assertEquals(2, merged.getMeanings().size());
        assertNull(DictionaryUtils.mergeResponses(Collections.emptyList()));
    }

    @Test
    public void formatShareSummary_formatsWordMeaningsAndExamples() {
        ApiResponse response = new ApiResponse();
        response.setWord("morning");
        response.setPhonetic("/ˈmɔːnɪŋ/");

        Definitions def = new Definitions();
        def.setDefinition("The part of the day from dawn to noon.");
        def.setExample("I'll see you tomorrow morning.");

        Meanings noun = new Meanings();
        noun.setPartOfSpeech("noun");
        noun.setDefinitions(Collections.singletonList(def));
        noun.setSynonyms(Arrays.asList("forenoon", "a.m."));
        response.setMeanings(Collections.singletonList(noun));

        String summary = DictionaryUtils.formatShareSummary(response);
        assertTrue(summary.contains("morning /ˈmɔːnɪŋ/"));
        assertTrue(summary.contains("[noun]"));
        assertTrue(summary.contains("1. The part of the day from dawn to noon."));
        assertTrue(summary.contains("Example: \"I'll see you tomorrow morning.\""));
        assertTrue(summary.contains("Synonyms: forenoon, a.m."));
    }
}
