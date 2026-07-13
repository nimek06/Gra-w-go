package com.komendygame;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;

/**
 * Komenda ENDE – potwierdzanie zakończenia gry.
 *
 * <p>Po dwóch potwierdzeniach (od obu graczy) rozsyła wynik WIN/LOSE.
 */
public class EndeKomenda implements GameKomenda{
    @Override
    public void wykonaj(String[] argumenty, GameControler gameControler, GameBroadcastSystem broadcastSystem) {
        char kolor = argumenty[argumenty.length-1].charAt(0);
        String wybor = argumenty[0];
        
        if("T".equals(wybor)){
            if(gameControler.graEnde()){
                if(gameControler.getWynik('C')>gameControler.getWynik('B')){
                    broadcastSystem.sendToOne('C', "WIN");
                    broadcastSystem.sendToOne('B', "LOSE");
                } else {
                    broadcastSystem.sendToOne('B', "WIN");
                    broadcastSystem.sendToOne('C', "LOSE");
                }
                broadcastSystem.stopGame();
            }
        } else {
            gameControler.nieEnde();
            broadcastSystem.sendToOther(kolor, "INFO Gracz: "+kolor+" chce kontynuować.");
        }
    }
    @Override
    public String getName() {
        return "ENDE";
    }
}
