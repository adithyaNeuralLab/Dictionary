package com.example.dictionary.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dictionary.Models.Definitions;
import com.example.dictionary.OnWordClickListener;
import com.example.dictionary.R;
import com.example.dictionary.Utils.DictionaryUtils;
import com.example.dictionary.Utils.UiChipHelper;
import com.example.dictionary.ViewHolders.DefinitionViewHolder;

import java.util.List;

public class DefinitionAdapter extends RecyclerView.Adapter<DefinitionViewHolder> {
    private static final int MAX_DEFINITION_CHIPS = 10;

    private final Context context;
    private final List<Definitions> definitionsList;
    private final OnWordClickListener wordClickListener;

    public DefinitionAdapter(Context context, List<Definitions> definitionsList, OnWordClickListener wordClickListener) {
        this.context = context;
        this.definitionsList = definitionsList;
        this.wordClickListener = wordClickListener;
    }

    @NonNull
    @Override
    public DefinitionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new DefinitionViewHolder(
                LayoutInflater.from(context).inflate(R.layout.definitions_list_items, parent, false)
        );
    }

    @Override
    public void onBindViewHolder(@NonNull DefinitionViewHolder holder, int position) {
        Definitions item = definitionsList.get(position);
        String definitionText = (position + 1) + ". " + item.getDefinition();
        holder.textView_definition.setText(definitionText);

        String example = item.getExample();
        if (DictionaryUtils.isNotBlank(example)) {
            holder.textView_example.setVisibility(View.VISIBLE);
            holder.textView_example.setText(context.getString(R.string.example_format, example.trim()));
        } else {
            holder.textView_example.setVisibility(View.GONE);
        }

        UiChipHelper.bindTermChips(
                context,
                holder.label_synonyms,
                holder.chips_synonyms,
                DictionaryUtils.deduplicateTerms(item.getSynonyms()),
                MAX_DEFINITION_CHIPS,
                wordClickListener
        );
        UiChipHelper.bindTermChips(
                context,
                holder.label_antonyms,
                holder.chips_antonyms,
                DictionaryUtils.deduplicateTerms(item.getAntonyms()),
                MAX_DEFINITION_CHIPS,
                wordClickListener
        );
    }

    @Override
    public int getItemCount() {
        return definitionsList != null ? definitionsList.size() : 0;
    }
}
