package com.example.dictionary.Models;

import java.util.Collections;
import java.util.List;

public class Meanings {
    private String partOfSpeech = "";
    private List<Definitions> definitions = null;
    private List<String> synonyms = null;
    private List<String> antonyms = null;

    public String getPartOfSpeech() {
        return partOfSpeech != null ? partOfSpeech : "";
    }

    public void setPartOfSpeech(String partOfSpeech) {
        this.partOfSpeech = partOfSpeech;
    }

    public List<Definitions> getDefinitions() {
        return definitions != null ? definitions : Collections.emptyList();
    }

    public void setDefinitions(List<Definitions> definitions) {
        this.definitions = definitions;
    }

    public List<String> getSynonyms() {
        return synonyms != null ? synonyms : Collections.emptyList();
    }

    public void setSynonyms(List<String> synonyms) {
        this.synonyms = synonyms;
    }

    public List<String> getAntonyms() {
        return antonyms != null ? antonyms : Collections.emptyList();
    }

    public void setAntonyms(List<String> antonyms) {
        this.antonyms = antonyms;
    }
}
