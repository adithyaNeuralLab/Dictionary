package com.example.dictionary.Models;

import java.util.Collections;
import java.util.List;

public class ApiResponse {
    private String word = "";
    private String phonetic = "";
    private List<Phonetics> phonetics = null;
    private List<Meanings> meanings = null;
    private List<String> sourceUrls = null;

    public String getWord() {
        return word != null ? word : "";
    }

    public void setWord(String word) {
        this.word = word;
    }

    public String getPhonetic() {
        return phonetic != null ? phonetic : "";
    }

    public void setPhonetic(String phonetic) {
        this.phonetic = phonetic;
    }

    public List<Phonetics> getPhonetics() {
        return phonetics != null ? phonetics : Collections.emptyList();
    }

    public void setPhonetics(List<Phonetics> phonetics) {
        this.phonetics = phonetics;
    }

    public List<Meanings> getMeanings() {
        return meanings != null ? meanings : Collections.emptyList();
    }

    public void setMeanings(List<Meanings> meanings) {
        this.meanings = meanings;
    }

    public List<String> getSourceUrls() {
        return sourceUrls != null ? sourceUrls : Collections.emptyList();
    }

    public void setSourceUrls(List<String> sourceUrls) {
        this.sourceUrls = sourceUrls;
    }
}
