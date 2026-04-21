package org.example.movie.ui;

import org.example.movie.model.Genre;
import org.example.movie.model.MovieDetail;
import org.example.movie.model.MoviePage;
import org.example.movie.model.MovieSummary;
import org.example.movie.model.MovieVideo;
import org.example.movie.tmdb.TmdbClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private static final int VIDEO_COMMAND_LIMIT = 5;
    private static final int UI_WIDTH = 76;

    private final TmdbClient tmdbClient;
    private final TableFormatter tableFormatter;
    private final PaginationState paginationState;

    private BrowseMode browseMode;
    private String lastSearchQuery;
    private int selectedGenreId;
    private MoviePage currentPage;

    public ConsoleApp(TmdbClient tmdbClient) {
        this.tmdbClient = tmdbClient;
        this.tableFormatter = new TableFormatter();
        this.paginationState = new PaginationState();
        this.browseMode = BrowseMode.POPULAR;
        this.lastSearchQuery = "";
        this.selectedGenreId = 0;
    }

    public void run() {
        try (Scanner scanner = new Scanner(System.in)) {
            printBanner();
            loadPage(1);
            printHelpPanel();

            while (true) {
                printHint();
                System.out.print("> ");
                String input = readLineOrNull(scanner);
                if (input == null) {
                    System.out.println();
                    System.out.println("Input stream closed. Exiting.");
                    return;
                }
                input = input.trim();

                if (isQuitCommand(input)) {
                    System.out.println("Bye.");
                    return;
                }

                handleCommand(scanner, input);
            }
        }
    }

    private void handleCommand(Scanner scanner, String input) {
        try {
            if (input.isBlank()) {
                return;
            }

            String[] parts = input.split("\\s+", 2);
            String command = parts[0].toLowerCase();
            String argument = parts.length > 1 ? parts[1].trim() : "";

            switch (command) {
                case "m", "menu" -> showMenu(scanner);
                case "n", "next" -> {
                    if (paginationState.hasNext()) {
                        loadPage(paginationState.nextPage());
                    } else {
                        System.out.println("Already at the last page.");
                    }
                }
                case "p", "prev", "previous" -> {
                    if (paginationState.hasPrevious()) {
                        loadPage(paginationState.previousPage());
                    } else {
                        System.out.println("Already at the first page.");
                    }
                }
                case "d", "detail", "details" -> {
                    if (argument.isBlank()) {
                        argument = promptForIndex(scanner, "Detail index");
                        if (argument == null) {
                            return;
                        }
                    }
                    showDetailByIndex(argument);
                }
                case "v", "video", "videos", "trailer", "trailers" -> {
                    if (argument.isBlank()) {
                        argument = promptForIndex(scanner, "Video index");
                        if (argument == null) {
                            return;
                        }
                    }
                    showVideosByIndex(argument);
                }
                case "r", "refresh" -> loadPage(paginationState.page());
                case "h", "help", "?" -> printHelpPanel();
                default -> System.out.println("Unknown command. Type h/help to see all options.");
            }
        } catch (RuntimeException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private void showMenu(Scanner scanner) {
        System.out.println();
        printSectionHeader("Browse Menu");
        System.out.println("  1) Popular");
        System.out.println("  2) Top Rated");
        System.out.println("  3) Upcoming");
        System.out.println("  4) Search");
        System.out.println("  5) Browse by Genre");
        printDivider();
        System.out.print("Choose option: ");
        String choice = readLineOrNull(scanner);
        if (choice == null) {
            System.out.println("Input stream closed.");
            return;
        }
        choice = choice.trim();

        switch (choice) {
            case "1" -> {
                browseMode = BrowseMode.POPULAR;
                paginationState.reset();
                loadPage(1);
            }
            case "2" -> {
                browseMode = BrowseMode.TOP_RATED;
                paginationState.reset();
                loadPage(1);
            }
            case "3" -> {
                browseMode = BrowseMode.UPCOMING;
                paginationState.reset();
                loadPage(1);
            }
            case "4" -> {
                System.out.print("Search query: ");
                String query = readLineOrNull(scanner);
                if (query == null) {
                    System.out.println("Input stream closed.");
                    return;
                }
                lastSearchQuery = query.trim();
                if (lastSearchQuery.isBlank()) {
                    System.out.println("Query cannot be blank.");
                    return;
                }
                browseMode = BrowseMode.SEARCH;
                paginationState.reset();
                loadPage(1);
            }
            case "5" -> {
                selectedGenreId = pickGenre(scanner);
                if (selectedGenreId <= 0) {
                    return;
                }
                browseMode = BrowseMode.GENRE;
                paginationState.reset();
                loadPage(1);
            }
            default -> System.out.println("Invalid menu option.");
        }
    }

    private int pickGenre(Scanner scanner) {
        List<Genre> genres = tmdbClient.genres();
        List<String> headers = List.of("ID", "Genre");
        List<List<String>> rows = new ArrayList<>();
        for (Genre genre : genres) {
            rows.add(List.of(String.valueOf(genre.id()), genre.name()));
        }

        System.out.println(tableFormatter.render(headers, rows));
        System.out.print("Genre ID: ");
        String input = readLineOrNull(scanner);
        if (input == null) {
            System.out.println("Input stream closed.");
            return 0;
        }
        input = input.trim();

        try {
            int genreId = Integer.parseInt(input);
            boolean exists = genres.stream().anyMatch(g -> g.id() == genreId);
            if (!exists) {
                System.out.println("Genre not found.");
                return 0;
            }
            return genreId;
        } catch (NumberFormatException ex) {
            System.out.println("Invalid genre id.");
            return 0;
        }
    }

    private void showDetailByIndex(String token) {
        MovieSummary selected = movieByIndex(token);
        if (selected == null) {
            return;
        }
        MovieDetail detail = tmdbClient.movieDetail(selected.id());

        System.out.println();
        printSectionHeader("Movie Detail");
        printKeyValue("Title", detail.title());
        if (!detail.tagline().isBlank()) {
            printKeyValue("Tagline", detail.tagline());
        }
        printKeyValue("Release", safe(detail.releaseDate()));
        printKeyValue("Runtime", detail.runtime() + " min");
        printKeyValue("Rating", String.format("%.1f", detail.voteAverage()));
        printKeyValue("Genres", String.join(", ", detail.genres()));
        printKeyValue("Top Cast", String.join("; ", detail.topCast()));
        printWrappedKeyValue("Overview", detail.overview());

        List<MovieVideo> videos = tmdbClient.movieVideos(selected.id());
        printVideoUrls(videos, 3);
    }

    private void showVideosByIndex(String token) {
        MovieSummary selected = movieByIndex(token);
        if (selected == null) {
            return;
        }

        List<MovieVideo> videos = tmdbClient.movieVideos(selected.id());
        if (videos.isEmpty()) {
            System.out.println("No playable videos found for this movie.");
            return;
        }

        System.out.println();
        printSectionHeader("Video URLs");
        printKeyValue("Movie", selected.title());
        printVideoUrls(videos, VIDEO_COMMAND_LIMIT);
    }

    private void loadPage(int page) {
        currentPage = switch (browseMode) {
            case POPULAR -> tmdbClient.popular(page);
            case TOP_RATED -> tmdbClient.topRated(page);
            case UPCOMING -> tmdbClient.upcoming(page);
            case SEARCH -> tmdbClient.search(lastSearchQuery, page);
            case GENRE -> tmdbClient.discoverByGenre(selectedGenreId, page);
        };

        paginationState.update(currentPage.page(), currentPage.totalPages());
        printCurrentPage();
    }

    private void printCurrentPage() {
        System.out.println();
        printSectionHeader("Movie Browser");
        printKeyValue("Mode", displayMode());
        printKeyValue("Page", currentPage.page() + " / " + currentPage.totalPages());
        printKeyValue("Results", String.valueOf(currentPage.totalResults()));
        printDivider();

        List<String> headers = List.of("#", "Title", "Release", "Rating");
        List<List<String>> rows = new ArrayList<>();

        int i = 1;
        for (MovieSummary movie : currentPage.movies()) {
            rows.add(List.of(
                    String.valueOf(i++),
                    trim(movie.title(), 44),
                    safe(movie.releaseDate()),
                    String.format("%.1f", movie.voteAverage())
            ));
        }

        System.out.println(tableFormatter.render(headers, rows));
    }

    private void printBanner() {
        String border = "+" + "-".repeat(UI_WIDTH - 2) + "+";
        System.out.println(border);
        System.out.println(centerLine("TMDB MOVIE BROWSER (JAVA)"));
        System.out.println(centerLine("Discover movies, details, and trailers fast"));
        System.out.println(border);
    }

    private void printHint() {
        System.out.println("Type h/help to view all options. Quick: m(menu), n(next), p(prev), d <index>, v <index>, q(quit)");
    }

    private void printHelpPanel() {
        printDivider();
        System.out.println("ALL OPTIONS");
        printDivider();
        System.out.println("Browse Commands:");
        System.out.println("  m, menu            Open browse menu");
        System.out.println("  n, next            Next page");
        System.out.println("  p, prev            Previous page");
        System.out.println("  r, refresh         Reload current page");
        System.out.println();
        System.out.println("Movie Actions:");
        System.out.println("  d <index>          Show movie detail");
        System.out.println("  v <index>          Show video URLs (max 5)");
        System.out.println();
        System.out.println("Support:");
        System.out.println("  h, help, ?         Show this full options panel");
        System.out.println("  q, quit, exit      Quit application");
        System.out.println();
        System.out.println("Menu options inside m/menu:");
        System.out.println("  1) Popular   2) Top Rated   3) Upcoming   4) Search   5) Browse by Genre");
        System.out.println();
        System.out.println("Examples: d 1, v 2, next, menu");
        printDivider();
    }

    private String displayMode() {
        return switch (browseMode) {
            case POPULAR -> "Popular";
            case TOP_RATED -> "Top Rated";
            case UPCOMING -> "Upcoming";
            case SEARCH -> "Search [" + lastSearchQuery + "]";
            case GENRE -> "Genre [" + selectedGenreId + "]";
        };
    }

    private String trim(String value, int maxLen) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, maxLen - 3) + "...";
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private String readLineOrNull(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }

    private String promptForIndex(Scanner scanner, String label) {
        System.out.print(label + ": ");
        String value = readLineOrNull(scanner);
        if (value == null) {
            System.out.println("Input stream closed.");
            return null;
        }
        value = value.trim();
        if (value.isBlank()) {
            System.out.println("Command cancelled.");
            return null;
        }
        return value;
    }

    private boolean isQuitCommand(String input) {
        if (input == null) {
            return false;
        }
        String normalized = input.trim().toLowerCase();
        return normalized.equals("q") || normalized.equals("quit") || normalized.equals("exit");
    }

    private MovieSummary movieByIndex(String token) {
        int index;
        try {
            index = Integer.parseInt(token);
        } catch (NumberFormatException ex) {
            System.out.println("Index must be a number.");
            return null;
        }

        if (currentPage == null || index < 1 || index > currentPage.movies().size()) {
            System.out.println("Index out of range.");
            return null;
        }

        return currentPage.movies().get(index - 1);
    }

    private void printVideoUrls(List<MovieVideo> videos, int limit) {
        if (videos.isEmpty()) {
            printKeyValue("Video URLs", "-");
            return;
        }

        int count = 1;
        for (MovieVideo video : videos) {
            if (count > limit) {
                break;
            }
            String label = (video.type().isBlank() ? "Video" : video.type()) + (video.official() ? " [Official]" : "");
            String name = video.name().isBlank() ? "Untitled" : video.name();
            String prefix = count == 1 ? "Video URLs" : "";
            printKeyValue(prefix, label + " - " + name);
            printKeyValue("", video.url());
            count++;
        }

        if (videos.size() > limit) {
            printKeyValue("", "Showing first " + limit + " of " + videos.size() + " videos.");
        }
    }

    private void printSectionHeader(String title) {
        System.out.println("+" + "=".repeat(UI_WIDTH - 2) + "+");
        System.out.println(centerLine(title));
        System.out.println("+" + "=".repeat(UI_WIDTH - 2) + "+");
    }

    private void printDivider() {
        System.out.println("-".repeat(UI_WIDTH));
    }

    private void printKeyValue(String key, String value) {
        String left = key == null || key.isBlank() ? "" : key + ": ";
        System.out.println(left + (value == null ? "" : value));
    }

    private void printWrappedKeyValue(String key, String value) {
        if (value == null || value.isBlank()) {
            printKeyValue(key, "-");
            return;
        }
        int width = Math.max(20, UI_WIDTH - 14);
        String[] words = value.trim().split("\\s+");
        StringBuilder line = new StringBuilder();
        boolean first = true;

        for (String word : words) {
            if (line.length() == 0) {
                line.append(word);
                continue;
            }
            if (line.length() + 1 + word.length() > width) {
                printKeyValue(first ? key : "", line.toString());
                first = false;
                line.setLength(0);
                line.append(word);
            } else {
                line.append(' ').append(word);
            }
        }
        if (line.length() > 0) {
            printKeyValue(first ? key : "", line.toString());
        }
    }

    private String centerLine(String text) {
        String content = text == null ? "" : text;
        int innerWidth = UI_WIDTH - 2;
        if (content.length() >= innerWidth) {
            return "|" + content.substring(0, innerWidth) + "|";
        }
        int leftPadding = (innerWidth - content.length()) / 2;
        int rightPadding = innerWidth - content.length() - leftPadding;
        return "|" + " ".repeat(leftPadding) + content + " ".repeat(rightPadding) + "|";
    }
}
