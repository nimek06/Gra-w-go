package com.kontrolagry;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Testy jednostkowe liczenia terytorium metodą flood-fill.
 */
class TerytoriumTest {

    @Test
    void terytoriumJednoPoleOtoczonePrzezC() {
        Board board = new Board(9, 9);

        board.setPole('C', 1, 2);
        board.setPole('C', 2, 1);
        board.setPole('C', 2, 3);
        board.setPole('C', 3, 2);
        board.setPole('B', 7, 7);

        assertThat(board.getTerytorium('C')).isEqualTo(1);
        assertThat(board.getTerytorium('B')).isEqualTo(0);
    }

    @Test
    void terytoriumNieJestLiczoneGdyObszarDotykaObuKolorow() {
        Board board = new Board(3, 3);

        board.setPole('C', 0, 1);
        board.setPole('B', 2, 1);

        assertThat(board.getTerytorium('C')).isEqualTo(0);
        assertThat(board.getTerytorium('B')).isEqualTo(0);
    }

    @Test
    void terytoriumLiczySieNiezaleznieDlaObuKolorow() {
        Board board = new Board(9, 9);

        board.setPole('C', 0, 1);
        board.setPole('C', 1, 0);
        board.setPole('C', 1, 2);
        board.setPole('C', 2, 1);

        board.setPole('B', 2, 3);
        board.setPole('B', 3, 2);
        board.setPole('B', 3, 4);
        board.setPole('B', 4, 3);

        assertThat(board.getTerytorium('C')).isEqualTo(2);
        assertThat(board.getTerytorium('B')).isEqualTo(1);
    }
}
