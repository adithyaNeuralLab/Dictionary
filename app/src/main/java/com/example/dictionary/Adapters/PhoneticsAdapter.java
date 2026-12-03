package com.example.dictionary.Adapters;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dictionary.Models.Phonetics;
import com.example.dictionary.R;
import com.example.dictionary.Utils.DictionaryUtils;
import com.example.dictionary.ViewHolders.PhoneticViewHolder;

import java.util.List;

public class PhoneticsAdapter extends RecyclerView.Adapter<PhoneticViewHolder> {
    private final Context context;
    private final List<Phonetics> phoneticsList;
    private MediaPlayer activePlayer;

    public PhoneticsAdapter(Context context, List<Phonetics> phoneticsList) {
        this.context = context;
        this.phoneticsList = phoneticsList;
    }

    @NonNull
    @Override
    public PhoneticViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new PhoneticViewHolder(
                LayoutInflater.from(context).inflate(R.layout.phonetic_list_items, parent, false)
        );
    }

    @Override
    public void onBindViewHolder(@NonNull PhoneticViewHolder holder, int position) {
        Phonetics item = phoneticsList.get(position);
        String phoneticText = item.getText();
        String audioUrl = DictionaryUtils.normalizeAudioUrl(item.getAudio());

        if (DictionaryUtils.isNotBlank(phoneticText)) {
            holder.textView_phonetic.setText(phoneticText);
        } else {
            holder.textView_phonetic.setText(R.string.audio_pronunciation_label);
        }

        if (!DictionaryUtils.isNotBlank(audioUrl)) {
            holder.imageButton_audio.setVisibility(View.GONE);
            holder.imageButton_audio.setOnClickListener(null);
            return;
        }

        holder.imageButton_audio.setVisibility(View.VISIBLE);
        holder.imageButton_audio.setContentDescription(
                context.getString(R.string.play_pronunciation_cd, phoneticText)
        );
        holder.imageButton_audio.setOnClickListener(view -> playAudio(audioUrl));
    }

    private void playAudio(String audioUrl) {
        releasePlayer();
        MediaPlayer player = new MediaPlayer();
        activePlayer = player;
        try {
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build());
            player.setDataSource(audioUrl);
            player.setOnPreparedListener(MediaPlayer::start);
            player.setOnCompletionListener(mp -> releasePlayer());
            player.setOnErrorListener((mp, what, extra) -> {
                releasePlayer();
                Toast.makeText(context, R.string.audio_play_error, Toast.LENGTH_SHORT).show();
                return true;
            });
            player.prepareAsync();
        } catch (Exception e) {
            releasePlayer();
            Toast.makeText(context, R.string.audio_play_error, Toast.LENGTH_SHORT).show();
        }
    }

    public void releasePlayer() {
        if (activePlayer != null) {
            try {
                if (activePlayer.isPlaying()) {
                    activePlayer.stop();
                }
            } catch (IllegalStateException ignored) {
            }
            activePlayer.release();
            activePlayer = null;
        }
    }

    @Override
    public int getItemCount() {
        return phoneticsList != null ? phoneticsList.size() : 0;
    }
}
