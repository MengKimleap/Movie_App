package org.example.movie.model;

public record MovieVideo(
        String name,
        String site,
        String type,
        boolean official,
        String url
) {
}

