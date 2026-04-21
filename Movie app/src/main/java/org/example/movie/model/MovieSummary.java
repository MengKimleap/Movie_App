package org.example.movie.model;

public record MovieSummary(
        int id,
        String title,
        String releaseDate,
        double voteAverage,
        String overview
) {
}

