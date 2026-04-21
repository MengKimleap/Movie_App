# TMDB Movie Browser (Java + Gradle)

Console movie browser built with Java and Gradle, with manual implementations for:
- HTTP data fetching
- JSON parsing (no Jackson/Gson)
- Pagination state
- ASCII table rendering UI

## Features
- Browse **Popular**, **Top Rated**, and **Upcoming** movies
- Search movies by keyword
- View movie details (runtime, genres, cast, overview)
- Query trailer/video URLs for a selected movie
- Browse movies by genre (extra TMDB endpoint)
- Page navigation with `next` and `prev`

## Requirements
- Java 17+
- A TMDB API credential:
  - `TMDB_API_KEY`, or
  - `TMDB_BEARER_TOKEN`

## Run
```powershell
$env:TMDB_API_KEY="your_api_key"
./gradlew run
```

## Test
```powershell
./gradlew test
```

## Commands in app
- `m` open menu
- `n` next page
- `p` previous page
- `d <index>` show detailed movie info
- `v <index>` show trailer/video URLs
- `r` refresh current page
- `q` quit

