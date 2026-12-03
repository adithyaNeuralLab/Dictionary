package com.example.dictionary.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dictionary.Models.Meanings;
import com.example.dictionary.OnWordClickListener;
import com.example.dictionary.R;
import com.example.dictionary.Utils.DictionaryUtils;
import com.example.dictionary.Utils.UiChipHelper;
import com.example.dictionary.ViewHolders.MeaningsViewHolder;

import java.util.List;
import java.util.Locale;

public class MeaningAdapter extends RecyclerView.Adapter<MeaningsViewHolder> {
    private static final int MAX_MEANING_CHIPS = 12;

    private final Context context;
    private final List<Meanings> meaningsList;
    private final OnWordClickListener wordClickListener;
    private final RecyclerView.RecycledViewPool viewPool = new RecyclerView.RecycledViewPool();

    public MeaningAdapter(Context context, List<Meanings> meaningsList, OnWordClickListener wordClickListener) {
        this.context = context;
        this.meaningsList = meaningsList;
        this.wordClickListener = wordClickListener;
    }

    @NonNull
    @Override
    public MeaningsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MeaningsViewHolder(
                LayoutInflater.from(context).inflate(R.layout.meanings_list_items, parent, false)
        );
    }

    @Override
    public void onBindViewHolder(@NonNull MeaningsViewHolder holder, int position) {
        Meanings meaning = meaningsList.get(position);
        String pos = meaning.getPartOfSpeech();
        if (DictionaryUtils.isNotBlank(pos)) {
            String formattedPos = pos.substring(0, 1).toUpperCase(Locale.ROOT) + pos.substring(1);
            holder.textView_partsOfSpeech.setText(formattedPos);
        } else {
            holder.textView_partsOfSpeech.setText(R.string.part_of_speech_unknown);
        }

        holder.recycler_definitions.setLayoutManager(new LinearLayoutManager(context));
        holder.recycler_definitions.setRecycledViewPool(viewPool);
        holder.recycler_definitions.setNestedScrollingEnabled(false);
        DefinitionAdapter definitionAdapter = new DefinitionAdapter(
                context,
                meaning.getDefinitions(),
                wordClickListener
        );
        holder.recycler_definitions.setAdapter(definitionAdapter);

        UiChipHelper.bindTermChips(
                context,
                holder.label_meaning_synonyms,
                holder.chips_meaning_synonyms,
                DictionaryUtils.deduplicateTerms(meaning.getSynonyms()),
                MAX_MEANING_CHIPS,
                wordClickListener
        );
        UiChipHelper.bindTermChips(
                context,
                holder.label_meaning_antonyms,
                holder.chips_meaning_antonyms,
                DictionaryUtils.deduplicateTerms(meaning.getAntonyms()),
                MAX_MEANING_CHIPS,
                wordClickListener
        );
    }

    @Override
    public int getItemCount() {
        return meaningsList != null ? meaningsList.size() : 0;
    }
}
