package com.example.dictionary;

import android.content.Context;

import com.example.dictionary.Models.ApiResponse;
import com.example.dictionary.Utils.DictionaryUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Path;

public class RequestManager {
    private static final String BASE_URL = "https://api.dictionaryapi.dev/api/v2/";
    private static volatile Retrofit retrofitInstance;

    private final CallDictionary callDictionary;
    private Call<List<ApiResponse>> activeCall;

    public RequestManager(Context context) {
        this.callDictionary = getRetrofit().create(CallDictionary.class);
    }

    private static Retrofit getRetrofit() {
        if (retrofitInstance == null) {
            synchronized (RequestManager.class) {
                if (retrofitInstance == null) {
                    OkHttpClient client = new OkHttpClient.Builder()
                            .connectTimeout(15, TimeUnit.SECONDS)
                            .readTimeout(15, TimeUnit.SECONDS)
                            .build();
                    retrofitInstance = new Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .client(client)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                }
            }
        }
        return retrofitInstance;
    }

    public void getWordMeaning(OnFetchDataListener listener, String word) {
        String sanitized = DictionaryUtils.sanitizeQuery(word);
        if (!DictionaryUtils.isNotBlank(sanitized)) {
            listener.onError("Please enter a word to search.");
            return;
        }

        cancel();

        activeCall = callDictionary.callMeanings(sanitized);
        activeCall.enqueue(new Callback<List<ApiResponse>>() {
            @Override
            public void onResponse(Call<List<ApiResponse>> call, Response<List<ApiResponse>> response) {
                if (call.isCanceled()) {
                    return;
                }
                if (!response.isSuccessful()) {
                    if (response.code() == 404) {
                        listener.onError("No definitions found for \"" + sanitized + "\".");
                    } else {
                        listener.onError("Request error (" + response.code() + "). Please try again.");
                    }
                    return;
                }
                List<ApiResponse> body = response.body();
                ApiResponse merged = DictionaryUtils.mergeResponses(body);
                if (merged == null) {
                    listener.onError("No definitions found for \"" + sanitized + "\".");
                    return;
                }
                listener.onFetchData(merged, response.message());
            }

            @Override
            public void onFailure(Call<List<ApiResponse>> call, Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                String detail = (t != null && DictionaryUtils.isNotBlank(t.getLocalizedMessage()))
                        ? t.getLocalizedMessage()
                        : "Please check your internet connection.";
                listener.onError("Request failed: " + detail);
            }
        });
    }

    public void cancel() {
        if (activeCall != null && !activeCall.isCanceled()) {
            activeCall.cancel();
        }
        activeCall = null;
    }

    public interface CallDictionary {
        @GET("entries/en/{word}")
        Call<List<ApiResponse>> callMeanings(@Path("word") String word);
    }
}
