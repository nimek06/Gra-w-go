package com.kontrolagry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

/**
 * Testy jednostkowe obliczania oddechów na planszy.
 *
 * <p>Sprawdzają wybrane scenariusze: róg, krawędź, sąsiedztwo tego samego
 * i różnego koloru oraz pionek całkowicie otoczony.
 */
class OddechyTest {
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board(9, 9);
    }

    @Test
    void testBazowy() {
        board.setPole('B', 4, 4);
        
        Pionek pionek = board.getPionekAt(4, 4);
        assertThat(pionek.getIleOddechow()).isEqualTo(4);
    }

    @Test
    void pionekwRogu() {
        board.setPole('B', 0, 0);
        
        Pionek pionek = board.getPionekAt(0, 0);
        assertThat(pionek.getIleOddechow()).isEqualTo(2);
    }

    @Test
    void pionekNaKrawedzi() {
        // Pionek na krawędzi ma 3 oddechy
        board.setPole('B', 0, 4);
        
        Pionek pionek = board.getPionekAt(0, 4);
        assertThat(pionek.getIleOddechow()).isEqualTo(3);
    }


    //Ten sam kolor nie zabiera oddechu, dlatego 4
    @Test
    void pionkiTegoSamegoKoloru() {
        board.setPole('B', 4, 4);
        board.setPole('B', 4, 5);
        
        Pionek p1 = board.getPionekAt(4, 4);
        Pionek p2 = board.getPionekAt(4, 5);
        
        assertThat(p1.getIleOddechow()).isEqualTo(6);
        assertThat(p2.getIleOddechow()).isEqualTo(6);
    }

    @Test
    void pionkiRoznegoKoloru() {
        board.setPole('B', 4, 4);
        board.setPole('C', 4, 5);
        
        board.obliczOddechyPublic(4, 4);
        
        Pionek pb = board.getPionekAt(4, 4);
        Pionek pc = board.getPionekAt(4, 5);
        
        assertThat(pb.getIleOddechow()).isEqualTo(3);
        assertThat(pc.getIleOddechow()).isEqualTo(3);
    }

    @Test
    void pionekOtoczony() {
        board.setPole('B', 4, 4);
        board.setPole('C', 3, 4); 
        board.setPole('C', 5, 4); 
        board.setPole('C', 4, 3); 
        board.setPole('C', 4, 5);

        board.obliczOddechyPublic(4, 4);
        
        Pionek pb = board.getPionekAt(4, 4);
        assertThat(pb.getIleOddechow()).isEqualTo(0);
        assertThat(pb.czyZywy()).isFalse();
    }

    @Test
    void pionekOtoczonyTensamKolor() {
        board.setPole('B', 4, 4);
        board.setPole('B', 3, 4); 
        board.setPole('B', 5, 4); 
        board.setPole('B', 4, 3); 
        board.setPole('B', 4, 5); 
        board.obliczOddechyPublic(4, 4);
        
        Pionek pb = board.getPionekAt(4, 4);
        assertThat(pb.getIleOddechow()).isEqualTo(8);
        assertThat(pb.czyZywy()).isTrue();
    }

    @Test
    void wielePionkowTegoSamegoKoloru() {
        board.setPole('B', 4, 4);
        board.setPole('B', 4, 5);
        board.setPole('B', 5, 4);
        
        board.obliczOddechyPublic(4, 4);
        board.obliczOddechyPublic(4, 5);
        board.obliczOddechyPublic(5, 4);
        
        Pionek p1 = board.getPionekAt(4, 4);
        Pionek p2 = board.getPionekAt(4, 5);
        Pionek p3 = board.getPionekAt(5, 4);
        
        assertThat(p1.getIleOddechow()).isEqualTo(7);
        assertThat(p2.getIleOddechow()).isEqualTo(7);
        assertThat(p3.getIleOddechow()).isEqualTo(7);
    }
}
