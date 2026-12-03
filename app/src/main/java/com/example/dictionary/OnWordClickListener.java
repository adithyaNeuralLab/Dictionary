package com.example.dictionary;

/**
 * Callback invoked when a user taps a related word (e.g., synonym, antonym, history, or favorite).
 */
public interface OnWordClickListener {
    void onWordClick(String word);
}
