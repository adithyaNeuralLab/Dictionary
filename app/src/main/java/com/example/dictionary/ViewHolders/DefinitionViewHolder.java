package com.example.dictionary.ViewHolders;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dictionary.R;
import com.google.android.material.chip.ChipGroup;

public class DefinitionViewHolder extends RecyclerView.ViewHolder {
    public TextView textView_definition;
    public TextView textView_example;
    public TextView label_synonyms;
    public ChipGroup chips_synonyms;
    public TextView label_antonyms;
    public ChipGroup chips_antonyms;

    public DefinitionViewHolder(@NonNull View itemView) {
        super(itemView);
        textView_definition = itemView.findViewById(R.id.textView_definition);
        textView_example = itemView.findViewById(R.id.textView_example);
        label_synonyms = itemView.findViewById(R.id.label_synonyms);
        chips_synonyms = itemView.findViewById(R.id.chips_synonyms);
        label_antonyms = itemView.findViewById(R.id.label_antonyms);
        chips_antonyms = itemView.findViewById(R.id.chips_antonyms);
    }
}
