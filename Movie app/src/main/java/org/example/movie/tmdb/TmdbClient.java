package org.example.movie.tmdb;

import org.example.movie.config.AppConfig;
import org.example.movie.http.HttpResponseData;
import org.example.movie.http.SimpleHttpClient;
import org.example.movie.json.JsonMaps;
import org.example.movie.json.JsonParser;
import org.example.movie.model.Genre;
import org.example.movie.model.MovieDetail;
import org.example.movie.model.MoviePage;
import org.example.movie.model.MovieVideo;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TmdbClient {
    private final AppConfig config;
    private final SimpleHttpClient httpClient;

    public TmdbClient(AppConfig config, SimpleHttpClient httpClient) {
        this.config = config;
        this.httpClient = httpClient;
    }

    public MoviePage popular(int page) {
        return toMoviePage(get("/movie/popular", Map.of("page", String.valueOf(page))));
    }

    public MoviePage topRated(int page) {
        return toMoviePage(get("/movie/top_rated", Map.of("page", String.valueOf(page))));
    }

    public MoviePage upcoming(int page) {
        return toMoviePage(get("/movie/upcoming", Map.of("page", String.valueOf(page))));
    }

    public MoviePage search(String query, int page) {
        return toMoviePage(get("/search/movie", Map.of(
                "query", query,
                "page", String.valueOf(page),
                "include_adult", "false"
        )));
    }

    public MoviePage discoverByGenre(int genreId, int page) {
        return toMoviePage(get("/discover/movie", Map.of(
                "with_genres", String.valueOf(genreId),
                "sort_by", "popularity.desc",
                "page", String.valueOf(page)
        )));
    }

    public MovieDetail movieDetail(int movieId) {
        Map<String, Object> detail = get("/movie/" + movieId, Map.of());
        Map<String, Object> credits = get("/movie/" + movieId + "/credits", Map.of());
        return TmdbMapper.toMovieDetail(detail, credits);
    }

    public List<Genre> genres() {
        Map<String, Object> payload = get("/genre/movie/list", Map.of());
        return TmdbMapper.toGenres(payload);
    }

    public List<MovieVideo> movieVideos(int movieId) {
        Map<String, Object> payload = get("/movie/" + movieId + "/videos", Map.of());
        return TmdbMapper.toMovieVideos(payload);
    }

    private MoviePage toMoviePage(Map<String, Object> payload) {
        return TmdbMapper.toMoviePage(payload);
    }

    private Map<String, Object> get(String endpoint, Map<String, String> queryParams) {
        try {
            Map<String, String> allParams = new LinkedHashMap<>();
            allParams.put("language", config.language());
            allParams.putAll(queryParams);
            if (!config.useBearerToken()) {
                allParams.put("api_key", config.apiKey());
            }

            String url = buildUrl(endpoint, allParams);
            Map<String, String> headers = new LinkedHashMap<>();
            headers.put("accept", "application/json");
            if (config.useBearerToken()) {
                headers.put("Authorization", "Bearer " + config.bearerToken());
            }

            HttpResponseData response = httpClient.get(url, headers);
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("TMDB request failed [" + response.statusCode() + "]: " + response.body());
            }

            Object json = JsonParser.parse(response.body());
            return JsonMaps.map(json);
        } catch (IOException ex) {
            throw new IllegalStateException("Network error while calling TMDB: " + ex.getMessage(), ex);
        }
    }

    private String buildUrl(String endpoint, Map<String, String> queryParams) {
        StringBuilder sb = new StringBuilder(config.baseUrl());
        sb.append(endpoint);
        if (!queryParams.isEmpty()) {
            sb.append('?');
            boolean first = true;
            for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                if (!first) {
                    sb.append('&');
                }
                first = false;
                sb.append(encode(entry.getKey())).append('=').append(encode(entry.getValue()));
            }
        }
        return sb.toString();
    }

    private String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}

