package com.example.dictionary;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.dictionary.Adapters.MeaningAdapter;
import com.example.dictionary.Adapters.PhoneticsAdapter;
import com.example.dictionary.Models.ApiResponse;
import com.example.dictionary.Models.Phonetics;
import com.example.dictionary.Storage.WordPreferencesManager;
import com.example.dictionary.Utils.DictionaryUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {
    private static final String DEFAULT_WORD = "morning";
    private static final String[] SAMPLE_WORDS = {
            "morning", "serendipity", "ephemeral", "eloquent",
            "resilience", "quintessential", "lucid", "ubiquitous"
    };

    private NestedScrollView nestedScrollView;
    private SearchView searchView;
    private LinearProgressIndicator progressLoading;
    private LinearLayout layoutHistory;
    private ChipGroup chipsHistory;
    private View layoutErrorState;
    private TextView textViewErrorMessage;
    private LinearLayout layoutResultContainer;
    private TextView textViewWord;
    private TextView textViewTopPhonetic;
    private TextView labelPhonetics;
    private RecyclerView recyclerPhonetics;
    private RecyclerView recyclerMeanings;
    private ImageButton buttonBookmark;

    private RequestManager requestManager;
    private WordPreferencesManager preferencesManager;
    private PhoneticsAdapter phoneticsAdapter;
    private TextToSpeech textToSpeech;
    private boolean ttsReady = false;

    private ApiResponse currentResponse;
    private String lastRequestedWord = DEFAULT_WORD;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        requestManager = new RequestManager(this);
        preferencesManager = new WordPreferencesManager(this);
        initTextToSpeech();
        setupListeners();
        renderHistoryChips();

        searchWord(DEFAULT_WORD);
    }

    private void bindViews() {
        nestedScrollView = findViewById(R.id.nested_scroll_view);
        searchView = findViewById(R.id.search_view);
        progressLoading = findViewById(R.id.progress_loading);
        layoutHistory = findViewById(R.id.layout_history);
        chipsHistory = findViewById(R.id.chips_history);
        layoutErrorState = findViewById(R.id.layout_error_state);
        textViewErrorMessage = findViewById(R.id.textView_error_message);
        layoutResultContainer = findViewById(R.id.layout_result_container);
        textViewWord = findViewById(R.id.textView_word);
        textViewTopPhonetic = findViewById(R.id.textView_top_phonetic);
        labelPhonetics = findViewById(R.id.label_phonetics);
        recyclerPhonetics = findViewById(R.id.recycler_phonetics);
        recyclerMeanings = findViewById(R.id.recycler_meanings);
        buttonBookmark = findViewById(R.id.button_bookmark);

        recyclerPhonetics.setLayoutManager(new LinearLayoutManager(this));
        recyclerMeanings.setLayoutManager(new LinearLayoutManager(this));
    }

    private void initTextToSpeech() {
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = textToSpeech.setLanguage(Locale.US);
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
    }

    private void setupListeners() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchView.clearFocus();
                searchWord(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });

        findViewById(R.id.button_clear_history).setOnClickListener(v -> {
            preferencesManager.clearHistory();
            renderHistoryChips();
        });

        MaterialButton buttonRetry = findViewById(R.id.button_retry);
        buttonRetry.setOnClickListener(v -> searchWord(lastRequestedWord));

        findViewById(R.id.button_random).setOnClickListener(v -> {
            String candidate = SAMPLE_WORDS[random.nextInt(SAMPLE_WORDS.length)];
            if (SAMPLE_WORDS.length > 1 && candidate.equalsIgnoreCase(lastRequestedWord)) {
                candidate = SAMPLE_WORDS[(random.nextInt(SAMPLE_WORDS.length - 1) + 1) % SAMPLE_WORDS.length];
            }
            searchView.setQuery(candidate, false);
            searchWord(candidate);
        });

        findViewById(R.id.button_favorites).setOnClickListener(v -> showFavoritesDialog());
        findViewById(R.id.button_tts).setOnClickListener(v -> speakCurrentWord());
        buttonBookmark.setOnClickListener(v -> toggleCurrentFavorite());
        findViewById(R.id.button_copy).setOnClickListener(v -> copyCurrentDefinition());
        findViewById(R.id.button_share).setOnClickListener(v -> shareCurrentDefinition());
    }

    private void searchWord(String rawQuery) {
        String sanitized = DictionaryUtils.sanitizeQuery(rawQuery);
        if (!DictionaryUtils.isNotBlank(sanitized)) {
            Toast.makeText(this, "Please enter a word to search", Toast.LENGTH_SHORT).show();
            return;
        }
        lastRequestedWord = sanitized;
        progressLoading.setVisibility(View.VISIBLE);
        layoutErrorState.setVisibility(View.GONE);
        if (phoneticsAdapter != null) {
            phoneticsAdapter.releasePlayer();
        }
        requestManager.getWordMeaning(listener, sanitized);
    }

    private final OnFetchDataListener listener = new OnFetchDataListener() {
        @Override
        public void onFetchData(ApiResponse apiResponse, String message) {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            progressLoading.setVisibility(View.GONE);
            if (apiResponse == null) {
                showError("No definitions found for \"" + lastRequestedWord + "\".");
                return;
            }
            currentResponse = apiResponse;
            preferencesManager.addToHistory(apiResponse.getWord());
            renderHistoryChips();
            showData(apiResponse);
        }

        @Override
        public void onError(String message) {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            progressLoading.setVisibility(View.GONE);
            showError(DictionaryUtils.isNotBlank(message) ? message : "Unable to load definition.");
        }
    };

    private void showError(String message) {
        layoutResultContainer.setVisibility(View.GONE);
        layoutErrorState.setVisibility(View.VISIBLE);
        textViewErrorMessage.setText(message);
    }

    private void showData(ApiResponse apiResponse) {
        layoutErrorState.setVisibility(View.GONE);
        layoutResultContainer.setVisibility(View.VISIBLE);

        textViewWord.setText(apiResponse.getWord());
        String topPhonetic = DictionaryUtils.pickBestPhoneticText(apiResponse);
        if (DictionaryUtils.isNotBlank(topPhonetic)) {
            textViewTopPhonetic.setVisibility(View.VISIBLE);
            textViewTopPhonetic.setText(topPhonetic);
        } else {
            textViewTopPhonetic.setVisibility(View.GONE);
        }

        updateBookmarkIcon();

        List<Phonetics> phonetics = DictionaryUtils.filterDisplayablePhonetics(apiResponse);
        if (phonetics.isEmpty()) {
            labelPhonetics.setVisibility(View.GONE);
            recyclerPhonetics.setVisibility(View.GONE);
        } else {
            labelPhonetics.setVisibility(View.VISIBLE);
            recyclerPhonetics.setVisibility(View.VISIBLE);
            phoneticsAdapter = new PhoneticsAdapter(this, phonetics);
            recyclerPhonetics.setAdapter(phoneticsAdapter);
        }

        MeaningAdapter meaningAdapter = new MeaningAdapter(
                this,
                apiResponse.getMeanings(),
                word -> {
                    searchView.setQuery(word, false);
                    searchWord(word);
                    nestedScrollView.smoothScrollTo(0, 0);
                }
        );
        recyclerMeanings.setAdapter(meaningAdapter);
    }

    private void renderHistoryChips() {
        List<String> history = preferencesManager.getHistory();
        chipsHistory.removeAllViews();
        if (history.isEmpty()) {
            layoutHistory.setVisibility(View.GONE);
            return;
        }
        layoutHistory.setVisibility(View.VISIBLE);
        for (String word : history) {
            Chip chip = new Chip(this);
            chip.setText(word);
            chip.setClickable(true);
            chip.setCheckable(false);
            chip.setEnsureMinTouchTargetSize(false);
            chip.setOnClickListener(v -> {
                searchView.setQuery(word, false);
                searchWord(word);
            });
            chipsHistory.addView(chip);
        }
    }

    private void updateBookmarkIcon() {
        if (currentResponse == null) {
            return;
        }
        boolean isFav = preferencesManager.isFavorite(currentResponse.getWord());
        buttonBookmark.setImageResource(isFav ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_border);
    }

    private void toggleCurrentFavorite() {
        if (currentResponse == null || !DictionaryUtils.isNotBlank(currentResponse.getWord())) {
            return;
        }
        String word = currentResponse.getWord();
        boolean added = preferencesManager.toggleFavorite(word);
        updateBookmarkIcon();
        Toast.makeText(
                this,
                getString(added ? R.string.added_to_favorites : R.string.removed_from_favorites, word),
                Toast.LENGTH_SHORT
        ).show();
    }

    private void showFavoritesDialog() {
        List<String> favorites = preferencesManager.getFavorites();
        if (favorites.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.favorites_title)
                    .setMessage(R.string.favorites_empty)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }
        String[] items = favorites.toArray(new String[0]);
        new AlertDialog.Builder(this)
                .setTitle(R.string.favorites_title)
                .setItems(items, (dialog, which) -> {
                    String selected = items[which];
                    searchView.setQuery(selected, false);
                    searchWord(selected);
                    nestedScrollView.smoothScrollTo(0, 0);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void speakCurrentWord() {
        if (currentResponse == null || !DictionaryUtils.isNotBlank(currentResponse.getWord())) {
            return;
        }
        if (!ttsReady || textToSpeech == null) {
            Toast.makeText(this, R.string.tts_not_ready, Toast.LENGTH_SHORT).show();
            return;
        }
        textToSpeech.speak(currentResponse.getWord(), TextToSpeech.QUEUE_FLUSH, null, "dict_word_tts");
    }

    private void copyCurrentDefinition() {
        String summary = DictionaryUtils.formatShareSummary(currentResponse);
        if (!DictionaryUtils.isNotBlank(summary)) {
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText(currentResponse.getWord(), summary));
            Toast.makeText(
                    this,
                    getString(R.string.copied_to_clipboard, currentResponse.getWord()),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void shareCurrentDefinition() {
        String summary = DictionaryUtils.formatShareSummary(currentResponse);
        if (!DictionaryUtils.isNotBlank(summary)) {
            return;
        }
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, currentResponse.getWord());
        sendIntent.putExtra(Intent.EXTRA_TEXT, summary);
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_chooser_title)));
    }

    @Override
    protected void onDestroy() {
        if (requestManager != null) {
            requestManager.cancel();
        }
        if (phoneticsAdapter != null) {
            phoneticsAdapter.releasePlayer();
        }
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}
