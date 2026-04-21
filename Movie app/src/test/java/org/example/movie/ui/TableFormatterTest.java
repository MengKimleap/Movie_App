package org.example.movie.ui;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TableFormatterTest {

    @Test
    void rendersAlignedAsciiTable() {
        TableFormatter formatter = new TableFormatter();
        String table = formatter.render(
                List.of("#", "Title"),
                List.of(
                        List.of("1", "Interstellar"),
                        List.of("2", "Up")
                )
        );

        assertTrue(table.contains("| # | Title        |"));
        assertTrue(table.contains("| 2 | Up           |"));
    }
}

