package com.komendygame;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;
import com.serwer.KlientHandler;

/**
 * Komenda testowa.
 *
 * <p>Służy do sprawdzenia, czy serwer odbiera i odpowiada na komendy.
 */
public class TestKomenda implements GameKomenda{
    @Override
    /**
     * Odsyła prosty komunikat do nadawcy.
     */
    public void wykonaj(String[] argumenty, GameControler gameControler, GameBroadcastSystem broadcastSystem) {
        char kolor = argumenty[argumenty.length-1].charAt(0);
        broadcastSystem.sendToOne(kolor, "Testowa komenda dziala");
    }
    @Override
    /**
     * @return nazwa komendy
     */
    public String getName() {
        return "TestKomenda";
    }
}
