package org.example.movie.config;


public record AppConfig(
        String baseUrl,
        String apiKey,
        String bearerToken,
        String language,
        int timeoutMillis,
        int defaultPageSize
) {

    public static AppConfig fromEnvironment() {

        // 🔥 Hardcoded TMDB credentials (no environment variables)
        String apiKey = "c392f01771ff4dfb7b166e378bc634c7";
        String bearerToken = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJjMzkyZjAxNzcxZmY0ZGZiN2IxNjZlMzc4YmM2MzRjNyIsIm5iZiI6MTc3Njc0MTU4NC41NDgsInN1YiI6IjY5ZTZlY2QwOTc2YWQ4YzA5NzAzZTcyYSIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.Wwhtak5yCAV2e8knXOrymCGvg_7uUkh9e2bI6cr7lA4";

        String baseUrl = "https://api.themoviedb.org/3";
        String language = "en-US";
        int timeoutMillis = 10000;
        int defaultPageSize = 10;

        return new AppConfig(
                baseUrl,
                apiKey,
                bearerToken,
                language,
                timeoutMillis,
                defaultPageSize
        );
    }

    public boolean useBearerToken() {
        return bearerToken != null && !bearerToken.isBlank();
    }
}