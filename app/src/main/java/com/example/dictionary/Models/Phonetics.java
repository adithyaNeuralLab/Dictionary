package com.example.dictionary.Models;

public class Phonetics {
    private String text = "";
    private String audio = "";
    private String sourceUrl = "";

    public String getText() {
        return text != null ? text : "";
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getAudio() {
        return audio != null ? audio : "";
    }

    public void setAudio(String audio) {
        this.audio = audio;
    }

    public String getSourceUrl() {
        return sourceUrl != null ? sourceUrl : "";
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }
}
