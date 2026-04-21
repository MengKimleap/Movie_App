package org.example.movie.tmdb;

import org.example.movie.json.JsonMaps;
import org.example.movie.model.Genre;
import org.example.movie.model.MovieDetail;
import org.example.movie.model.MoviePage;
import org.example.movie.model.MovieSummary;
import org.example.movie.model.MovieVideo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class TmdbMapper {
    private TmdbMapper() {
    }

    public static MoviePage toMoviePage(Map<String, Object> payload) {
        int page = JsonMaps.integer(payload, "page");
        int totalPages = JsonMaps.integer(payload, "total_pages");
        int totalResults = JsonMaps.integer(payload, "total_results");

        List<MovieSummary> items = new ArrayList<>();
        for (Object rawMovie : JsonMaps.list(payload.get("results"))) {
            Map<String, Object> movie = JsonMaps.map(rawMovie);
            items.add(new MovieSummary(
                    JsonMaps.integer(movie, "id"),
                    titleOf(movie),
                    JsonMaps.string(movie, "release_date"),
                    JsonMaps.decimal(movie, "vote_average"),
                    JsonMaps.string(movie, "overview")
            ));
        }

        return new MoviePage(page, totalPages, totalResults, items);
    }

    public static MovieDetail toMovieDetail(Map<String, Object> detail, Map<String, Object> credits) {
        List<String> genres = new ArrayList<>();
        for (Object genreObj : JsonMaps.list(detail.get("genres"))) {
            Map<String, Object> genre = JsonMaps.map(genreObj);
            String name = JsonMaps.string(genre, "name");
            if (!name.isBlank()) {
                genres.add(name);
            }
        }

        List<String> cast = new ArrayList<>();
        int count = 0;
        for (Object castObj : JsonMaps.list(credits.get("cast"))) {
            if (count >= 5) {
                break;
            }
            Map<String, Object> actor = JsonMaps.map(castObj);
            String actorName = JsonMaps.string(actor, "name");
            String character = JsonMaps.string(actor, "character");
            if (!actorName.isBlank()) {
                cast.add(character.isBlank() ? actorName : actorName + " as " + character);
                count++;
            }
        }

        return new MovieDetail(
                JsonMaps.integer(detail, "id"),
                titleOf(detail),
                JsonMaps.string(detail, "tagline"),
                JsonMaps.string(detail, "release_date"),
                JsonMaps.integer(detail, "runtime"),
                JsonMaps.decimal(detail, "vote_average"),
                genres,
                JsonMaps.string(detail, "overview"),
                cast
        );
    }

    public static List<Genre> toGenres(Map<String, Object> payload) {
        List<Genre> genres = new ArrayList<>();
        for (Object genreObj : JsonMaps.list(payload.get("genres"))) {
            Map<String, Object> genre = JsonMaps.map(genreObj);
            int id = JsonMaps.integer(genre, "id");
            String name = JsonMaps.string(genre, "name");
            if (id > 0 && !name.isBlank()) {
                genres.add(new Genre(id, name));
            }
        }
        return genres;
    }

    public static List<MovieVideo> toMovieVideos(Map<String, Object> payload) {
        List<MovieVideo> videos = new ArrayList<>();
        for (Object rawVideo : JsonMaps.list(payload.get("results"))) {
            Map<String, Object> video = JsonMaps.map(rawVideo);
            String site = JsonMaps.string(video, "site");
            String key = JsonMaps.string(video, "key");
            String url = buildVideoUrl(site, key);
            if (url.isBlank()) {
                continue;
            }

            videos.add(new MovieVideo(
                    JsonMaps.string(video, "name"),
                    site,
                    JsonMaps.string(video, "type"),
                    Boolean.TRUE.equals(video.get("official")),
                    url
            ));
        }
        videos.sort((a, b) -> Boolean.compare(b.official(), a.official()));
        return videos;
    }

    private static String titleOf(Map<String, Object> movie) {
        String title = JsonMaps.string(movie, "title");
        return title.isBlank() ? JsonMaps.string(movie, "name") : title;
    }

    private static String buildVideoUrl(String site, String key) {
        if (key.isBlank()) {
            return "";
        }
        if ("YouTube".equalsIgnoreCase(site)) {
            return "https://www.youtube.com/watch?v=" + key;
        }
        if ("Vimeo".equalsIgnoreCase(site)) {
            return "https://vimeo.com/" + key;
        }
        return "";
    }
}

