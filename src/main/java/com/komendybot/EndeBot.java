package com.komendybot;

import com.kontrolagry.GameControler;
import com.serwer.BotBroadcastSystem;

public class EndeBot implements BotKomenda {
    @Override
    public void wykonaj(int id, char kolor, String[] argumenty, BotBroadcastSystem broadcastSystem,
            GameControler gameControler) {
        if (argumenty.length < 1) {
            broadcastSystem.sendToClient("WARN Brak argumentu ENDE");
            return;
        }

        String wybor = argumenty[0];
        char kolorGracza = kolor;
        char kolorBota = (kolorGracza == 'C') ? 'B' : 'C';

        if ("T".equalsIgnoreCase(wybor)) {
            int pktGracz = gameControler.getWynik(kolorGracza);
            int pktBot = gameControler.getWynik(kolorBota);
            if (pktGracz > pktBot) {
                broadcastSystem.sendToClient("WIN");
            } else {
                broadcastSystem.sendToClient("LOSE");
            }
            broadcastSystem.stopGame();
        } else {
            gameControler.nieEnde();
            broadcastSystem.sendToClient("INFO Gracz chce kontynuować.");
            broadcastSystem.sendToClient("INFO Tura gracza: " + gameControler.czyjaTura());
        }
    }
}
