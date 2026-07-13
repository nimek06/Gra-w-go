package com.kontrolagry;

/**
 * Pionek na planszy.
 *
 * <p>Przechowuje:
 * <ul>
 *   <li>kolor gracza,</li>
 *   <li>pozycję (x, y),</li>
 *   <li>liczbę oddechów wyliczoną przez logikę planszy.</li>
 * </ul>
 */
public class Pionek {
    private int ileOddechow;
    private char kolor;
    private int x;
    private int y;
    
    /**
     * Tworzy pionek.
     *
     * @param kolor kolor gracza
     * @param x współrzędna x
     * @param y współrzędna y
     */
    public Pionek(char kolor, int x, int y) {
        this.kolor = kolor;
        this.x = x;
        this.y = y;
        this.ileOddechow = 0;
    }
    
    /**
     * Zwraca liczbę oddechów pionka.
     *
     * @return liczba oddechów
     */
    public int getIleOddechow() { 
        return ileOddechow; 
    }

    /**
     * Ustawia liczbę oddechów pionka.
     *
     * @param oddechy nowa liczba oddechów
     */
    public void setIleOddechow(int oddechy) { 
        this.ileOddechow = oddechy;
    }
    
    /**
     * Zwraca kolor pionka.
     *
     * @return kolor pionka
     */
    public char getKolor() { 
        return kolor; 
    }
    
    /**
     * Zwraca współrzędną x pionka.
     *
     * @return x
     */
    public int getX() { 
        return x;
    }

    /**
     * Zwraca współrzędną y pionka.
     *
     * @return y
     */
    public int getY() { 
        return y; 
    }

    /**
     * Sprawdza, czy pionek ma co najmniej jeden oddech.
     *
     * @return {@code true} jeśli pionek jest żywy; inaczej {@code false}
     */
    public boolean czyZywy() {
        return ileOddechow > 0;
    }
}
