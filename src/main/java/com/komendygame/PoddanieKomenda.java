package com.komendygame;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;

/**
 * Komenda poddania gry.
 *
 * <p>Informuje przeciwnika o wygranej (WIN) oraz nadawcę o przegranej (LOSE).
 */
public class PoddanieKomenda implements GameKomenda{
    @Override
    /**
     * Wysyła komunikaty kończące rozgrywkę po poddaniu.
     */
    public void wykonaj(String[] argumenty, GameControler gameControler, GameBroadcastSystem broadcastSystem) {
        char kolor = argumenty[argumenty.length-1].charAt(0);
        broadcastSystem.sendToOther(kolor, "WIN");
        broadcastSystem.sendToOne(kolor, "LOSE");
        broadcastSystem.stopGame();
    }
    @Override
    /**
     * @return nazwa komendy
     */
    public String getName() {
        
        return "PODDANIE";
    }
}
