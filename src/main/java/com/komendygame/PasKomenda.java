package com.komendygame;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;

/**
 * Komenda PAS (pass).
 *
 * <p>Jeśli nastąpią dwa pasy z rzędu, rozsyła komunikat końca gry z aktualnym wynikiem.
 */
public class PasKomenda implements GameKomenda{

    @Override
    public void wykonaj(String[] argumenty, GameControler gameControler, GameBroadcastSystem broadcastSystem) {
        char kolor = argumenty[argumenty.length-1].charAt(0);
        if(kolor!=gameControler.czyjaTura()){
            broadcastSystem.sendToOne(kolor, "INFO Nie twoja tura!");
            return;
        }

        if(gameControler.graczPasuje(kolor)){
            int pktC = gameControler.getWynik('C');
            int pktB = gameControler.getWynik('B');
            broadcastSystem.sendToAll("ENDE "+pktC+"x"+pktB);
        } else {
            broadcastSystem.sendToOther(kolor, "INFO Gracz "+kolor+" rezygnuje z ruchu");
        }
         
        
    }
    @Override
    public String getName() {
        return "PAS";
    }
}
