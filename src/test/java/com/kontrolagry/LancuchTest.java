package com.kontrolagry;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Testy jednostkowe zachowania łańcuchów (oddechy i zbicia).
 */
class LancuchTest {

    @Test
    void jedenOddech() {
        Board board = new Board(5, 5);

        assertThat(board.applyMove('B', 2, 1)).isTrue();
        assertThat(board.applyMove('B', 2, 2)).isTrue();

        assertThat(board.applyMove('C', 1, 1)).isTrue();
        assertThat(board.applyMove('C', 3, 1)).isTrue();
        assertThat(board.applyMove('C', 2, 0)).isTrue();
        assertThat(board.applyMove('C', 1, 2)).isTrue();
        assertThat(board.applyMove('C', 3, 2)).isTrue();

        assertThat(board.getPionekAt(2, 1)).isNotNull();
        assertThat(board.getPionekAt(2, 2)).isNotNull();
        assertThat(board.getPionekAt(2, 1).getIleOddechow()).isEqualTo(1);
        assertThat(board.getPionekAt(2, 2).getIleOddechow()).isEqualTo(1);
    }

    @Test
    void bicieLancucha() {
        Board board = new Board(5, 5);

        assertThat(board.applyMove('B', 2, 1)).isTrue();
        assertThat(board.applyMove('B', 2, 2)).isTrue();

        assertThat(board.applyMove('C', 1, 1)).isTrue();
        assertThat(board.applyMove('C', 3, 1)).isTrue();
        assertThat(board.applyMove('C', 2, 0)).isTrue();
        assertThat(board.applyMove('C', 1, 2)).isTrue();
        assertThat(board.applyMove('C', 3, 2)).isTrue();

        assertThat(board.applyMove('C', 2, 3)).isTrue();

        assertThat(board.getPionekAt(2, 1)).isNull();
        assertThat(board.getPionekAt(2, 2)).isNull();
        assertThat(board.getZbicia('C')).isEqualTo(2);
    }
}
