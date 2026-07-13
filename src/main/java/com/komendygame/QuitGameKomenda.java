package com.komendygame;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;

public class QuitGameKomenda implements GameKomenda{
    @Override
    public synchronized void wykonaj(String[] argumenty, GameControler gameControler, GameBroadcastSystem broadcastSystem) {
        int idKlienta = Integer.parseInt(argumenty[argumenty.length-2]);
        broadcastSystem.getKlient(idKlienta).quitGame();
        broadcastSystem.removeKlient(idKlienta);
        broadcastSystem.sendToGlobal(idKlienta, "RECONNECT");
        System.out.println("DISCONNECTED Klient ID: " + idKlienta + " FROM BROADCAST " + broadcastSystem.getID());
    }
    @Override
    public String getName() {
        return "GAMEQUIT";
    }
}
