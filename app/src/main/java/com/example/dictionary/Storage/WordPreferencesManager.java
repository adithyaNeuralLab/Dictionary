package com.example.dictionary.Storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.dictionary.Utils.DictionaryUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Persists recent search history and bookmarked favorite words in SharedPreferences.
 */
public class WordPreferencesManager {
    private static final String PREFS_NAME = "dictionary_prefs";
    private static final String KEY_HISTORY = "search_history";
    private static final String KEY_FAVORITES = "favorite_words";
    private static final int MAX_HISTORY = 15;

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private final Type stringListType = new TypeToken<List<String>>() {}.getType();

    public WordPreferencesManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public List<String> getHistory() {
        return readList(KEY_HISTORY);
    }

    public void addToHistory(String word) {
        String clean = DictionaryUtils.sanitizeQuery(word);
        if (!DictionaryUtils.isNotBlank(clean)) {
            return;
        }
        List<String> history = readList(KEY_HISTORY);
        history.remove(clean);
        history.add(0, clean);
        if (history.size() > MAX_HISTORY) {
            history = new ArrayList<>(history.subList(0, MAX_HISTORY));
        }
        writeList(KEY_HISTORY, history);
    }

    public void clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply();
    }

    public List<String> getFavorites() {
        return readList(KEY_FAVORITES);
    }

    public boolean isFavorite(String word) {
        String clean = DictionaryUtils.sanitizeQuery(word);
        return DictionaryUtils.isNotBlank(clean) && readList(KEY_FAVORITES).contains(clean);
    }

    /**
     * Toggles a word's favorite status and returns true if it is now favorited.
     */
    public boolean toggleFavorite(String word) {
        String clean = DictionaryUtils.sanitizeQuery(word);
        if (!DictionaryUtils.isNotBlank(clean)) {
            return false;
        }
        List<String> favorites = readList(KEY_FAVORITES);
        boolean added;
        if (favorites.contains(clean)) {
            favorites.remove(clean);
            added = false;
        } else {
            favorites.add(0, clean);
            added = true;
        }
        writeList(KEY_FAVORITES, favorites);
        return added;
    }

    private List<String> readList(String key) {
        String json = prefs.getString(key, null);
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            List<String> list = gson.fromJson(json, stringListType);
            return list != null ? new ArrayList<>(list) : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private void writeList(String key, List<String> list) {
        prefs.edit().putString(key, gson.toJson(list)).apply();
    }
}
