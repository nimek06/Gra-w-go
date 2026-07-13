package com.kontrolagry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

/**
 * Testy jednostkowe klasy {@link Pionek}.
 *
 * <p>Weryfikują podstawowe własności obiektu: kolor, współrzędne i logikę
 * metody {@link Pionek#czyZywy()} zależną od liczby oddechów.
 */
class PionekTest {
    private Pionek pionek;

    @BeforeEach
    void setUp() {
        pionek = new Pionek('B', 5, 3);
    }

    @Test
    void testTworzeniePionka() {
        assertThat(pionek.getKolor()).isEqualTo('B');
        assertThat(pionek.getX()).isEqualTo(5);
        assertThat(pionek.getY()).isEqualTo(3);
    }

    @Test
    void testInicjalnoscOddechow() {
        assertThat(pionek.getIleOddechow()).isEqualTo(0);
    }

    @Test
    void testCzyZywyFalseGdy0Oddechow() {
        pionek.setIleOddechow(0);
        assertThat(pionek.czyZywy()).isFalse();
    }

    @Test
    void testCzyZywyTrueGdy1Oddechu() {
        pionek.setIleOddechow(1);
        assertThat(pionek.czyZywy()).isTrue();
    }

    @Test
    void testCzyZywyTrueGdyWieceOddechow() {
        pionek.setIleOddechow(4);
        assertThat(pionek.czyZywy()).isTrue();
    }

    @Test
    void testSetIleOddechow() {
        pionek.setIleOddechow(3);
        assertThat(pionek.getIleOddechow()).isEqualTo(3);
    }

    @Test
    void testSetIleOddechowNaZero() {
        pionek.setIleOddechow(2);
        pionek.setIleOddechow(0);
        assertThat(pionek.getIleOddechow()).isEqualTo(0);
        assertThat(pionek.czyZywy()).isFalse();
    }

    @Test
    void testTworzeniePionkaGraczaCzarny() {
        Pionek pionekC = new Pionek('C', 0, 0);
        assertThat(pionekC.getKolor()).isEqualTo('C');
    }
}
