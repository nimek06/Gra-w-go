package com.komendygame;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;


/**
 * Interfejs komendy wykonywanej po stronie serwera.
 *
 * <p>Komenda jest identyfikowana nazwą (np. "RUCH", "PAS") i wykonywana
 * na podstawie argumentów przesłanych przez klienta.
 */
public interface GameKomenda {
    /**
     * Wykonuje komendę.
     *
     * @param argumenty argumenty komendy (ostatnim elementem bywa kolor nadawcy)
     * @param gameControler kontroler gry
     * @param broadcastSystem system rozgłoszeniowy serwera
     */
    void wykonaj(String[] argumenty, GameControler gameControler, GameBroadcastSystem broadcastSystem);

    /**
     * Zwraca nazwę komendy.
     *
     * @return nazwa komendy
     */
    String getName();
}
