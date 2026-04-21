package org.example.movie.model;

import java.util.List;

public record MovieDetail(
        int id,
        String title,
        String tagline,
        String releaseDate,
        int runtime,
        double voteAverage,
        List<String> genres,
        String overview,
        List<String> topCast
) {
}

