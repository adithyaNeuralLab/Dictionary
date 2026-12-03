package com.example.dictionary.Models;

import java.util.Collections;
import java.util.List;

public class Definitions {
    private String definition = "";
    private String example = "";
    private List<String> synonyms = null;
    private List<String> antonyms = null;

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

    public String getDefinition() {
        return definition != null ? definition : "";
    }

    public void setDefinition(String definition) {
        this.definition = definition;
    }

    public String getExample() {
        return example != null ? example : "";
    }

    public void setExample(String example) {
        this.example = example;
    }
}
