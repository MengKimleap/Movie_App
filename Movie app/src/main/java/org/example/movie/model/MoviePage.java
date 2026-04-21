package org.example.movie.model;

import java.util.List;

public record MoviePage(
        int page,
        int totalPages,
        int totalResults,
        List<MovieSummary> movies
) {
}

