package org.example.movie.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaginationStateTest {

    @Test
    void navigatesWithinBoundaries() {
        PaginationState state = new PaginationState();
        state.update(1, 3);

        assertFalse(state.hasPrevious());
        assertTrue(state.hasNext());
        assertEquals(2, state.nextPage());
        assertEquals(3, state.nextPage());
        assertEquals(3, state.nextPage());
        assertEquals(2, state.previousPage());
    }
}

