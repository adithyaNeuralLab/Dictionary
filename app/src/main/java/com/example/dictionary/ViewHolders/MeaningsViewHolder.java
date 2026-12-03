package com.example.dictionary.ViewHolders;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dictionary.R;
import com.google.android.material.chip.ChipGroup;

public class MeaningsViewHolder extends RecyclerView.ViewHolder {
    public TextView textView_partsOfSpeech;
    public RecyclerView recycler_definitions;
    public TextView label_meaning_synonyms;
    public ChipGroup chips_meaning_synonyms;
    public TextView label_meaning_antonyms;
    public ChipGroup chips_meaning_antonyms;

    public MeaningsViewHolder(@NonNull View itemView) {
        super(itemView);
        textView_partsOfSpeech = itemView.findViewById(R.id.textView_partsOfSpeech);
        recycler_definitions = itemView.findViewById(R.id.recycler_definitions);
        label_meaning_synonyms = itemView.findViewById(R.id.label_meaning_synonyms);
        chips_meaning_synonyms = itemView.findViewById(R.id.chips_meaning_synonyms);
        label_meaning_antonyms = itemView.findViewById(R.id.label_meaning_antonyms);
        chips_meaning_antonyms = itemView.findViewById(R.id.chips_meaning_antonyms);
    }
}
