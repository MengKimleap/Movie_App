package org.example.movie.tmdb;

import org.example.movie.json.JsonMaps;
import org.example.movie.json.JsonParser;
import org.example.movie.model.MoviePage;
import org.example.movie.model.MovieVideo;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TmdbMapperTest {

    @Test
    void mapsMoviePagePayload() {
        String payload = """
                {
                  \"page\": 1,
                  \"total_pages\": 10,
                  \"total_results\": 200,
                  \"results\": [
                    {\"id\": 11, \"title\": \"Inception\", \"release_date\": \"2010-07-15\", \"vote_average\": 8.3, \"overview\": \"Dream heist\"}
                  ]
                }
                """;

        Map<String, Object> json = JsonMaps.map(JsonParser.parse(payload));
        MoviePage page = TmdbMapper.toMoviePage(json);

        assertEquals(1, page.page());
        assertEquals(10, page.totalPages());
        assertEquals(1, page.movies().size());
        assertEquals("Inception", page.movies().get(0).title());
    }

    @Test
    void mapsMovieVideosToPlayableUrls() {
        String payload = """
                {
                  "results": [
                    {"name": "Official Trailer", "site": "YouTube", "type": "Trailer", "official": true, "key": "abc123"},
                    {"name": "Teaser", "site": "Vimeo", "type": "Teaser", "official": false, "key": "9988"},
                    {"name": "Ignored", "site": "DailyMotion", "type": "Clip", "official": false, "key": "x1"}
                  ]
                }
                """;

        Map<String, Object> json = JsonMaps.map(JsonParser.parse(payload));
        List<MovieVideo> videos = TmdbMapper.toMovieVideos(json);

        assertEquals(2, videos.size());
        assertTrue(videos.get(0).official());
        assertEquals("https://www.youtube.com/watch?v=abc123", videos.get(0).url());
        assertEquals("https://vimeo.com/9988", videos.get(1).url());
    }
}

