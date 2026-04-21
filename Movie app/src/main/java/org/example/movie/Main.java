package org.example.movie;

import org.example.movie.config.AppConfig;
import org.example.movie.http.JavaNetHttpClient;
import org.example.movie.tmdb.TmdbClient;
import org.example.movie.ui.ConsoleApp;

public class Main {
    public static void main(String[] args) {
        try {

            AppConfig config = new AppConfig(
                    "https://api.themoviedb.org/3", // baseUrl
                    "c392f01771ff4dfb7b166e378bc634c7", // apiKey
                    "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJjMzkyZjAxNzcxZmY0ZGZiN2IxNjZlMzc4YmM2MzRjNyIsIm5iZiI6MTc3Njc0MTU4NC41NDgsInN1YiI6IjY5ZTZlY2QwOTc2YWQ4YzA5NzAzZTcyYSIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.Wwhtak5yCAV2e8knXOrymCGvg_7uUkh9e2bI6cr7lA4", // bearer
                    "en-US", // language
                    10000, // timeout
                    20 // default page size
            );

            TmdbClient client = new TmdbClient(
                    config,
                    new JavaNetHttpClient(config.timeoutMillis())
            );

            ConsoleApp app = new ConsoleApp(client);

            app.run();

        } catch (Exception ex) {
            ex.printStackTrace();
            System.exit(1);
        }
    }
}

