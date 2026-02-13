package com.repocheck.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.repocheck.data.api.GitHubApiService;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Provides network dependencies (Retrofit, OkHttp)
 */
public class NetworkModule {
    private static final String GITHUB_BASE_URL = "https://api.github.com/";
    private static final int TIMEOUT_SECONDS = 30;

    private static GitHubApiService gitHubApiService;

    public static GitHubApiService getGitHubApiService() {
        if (gitHubApiService == null) {
            gitHubApiService = createGitHubApiService();
        }
        return gitHubApiService;
    }

    private static GitHubApiService createGitHubApiService() {
        // Logging interceptor for debugging
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BASIC);

        // OkHttp client
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor)
                .addInterceptor(chain -> {
                    // Add GitHub Accept header and Authorization if token exists
                    okhttp3.Request.Builder builder = chain.request().newBuilder()
                            .addHeader("Accept", "application/vnd.github.v3+json");

                    if (Constants.GITHUB_TOKEN != null && !Constants.GITHUB_TOKEN.trim().isEmpty()
                            && !Constants.GITHUB_TOKEN.equals("YOUR_GITHUB_TOKEN_HERE")) {
                        builder.addHeader("Authorization", "token " + Constants.GITHUB_TOKEN);
                    }

                    return chain.proceed(builder.build());
                })
                .build();

        // Gson
        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        // Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(GITHUB_BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        return retrofit.create(GitHubApiService.class);
    }
}
