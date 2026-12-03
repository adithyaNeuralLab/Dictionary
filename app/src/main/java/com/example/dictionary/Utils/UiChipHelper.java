package com.example.dictionary.Utils;

import android.content.Context;
import android.view.View;

import com.example.dictionary.OnWordClickListener;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/**
 * Shared helper to render clickable synonym/antonym chips inside a ChipGroup.
 */
public final class UiChipHelper {

    private UiChipHelper() {
    }

    public static void bindTermChips(
            Context context,
            View label,
            ChipGroup chipGroup,
            List<String> terms,
            int maxChips,
            OnWordClickListener wordClickListener
    ) {
        chipGroup.removeAllViews();
        if (terms == null || terms.isEmpty()) {
            label.setVisibility(View.GONE);
            chipGroup.setVisibility(View.GONE);
            return;
        }
        label.setVisibility(View.VISIBLE);
        chipGroup.setVisibility(View.VISIBLE);
        int limit = Math.min(terms.size(), maxChips);
        for (int i = 0; i < limit; i++) {
            String term = terms.get(i);
            Chip chip = new Chip(context);
            chip.setText(term);
            chip.setClickable(true);
            chip.setCheckable(false);
            chip.setEnsureMinTouchTargetSize(false);
            chip.setOnClickListener(v -> {
                if (wordClickListener != null) {
                    wordClickListener.onWordClick(term);
                }
            });
            chipGroup.addView(chip);
        }
    }
}
