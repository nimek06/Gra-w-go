package com.komendybot;

import com.kontrolagry.GameControler;
import com.serwer.BotBroadcastSystem;

public class QuitGameBot implements BotKomenda{
    @Override
    public void wykonaj(int id, char kolor, String[] argumenty, BotBroadcastSystem broadcastSystem,
            GameControler gameControler) {
        broadcastSystem.getKlient().quitGame();
        broadcastSystem.removeKlient();
        broadcastSystem.sendToGlobal(id, "RECONNECT");
        System.out.println("DISCONNECTED Klient ID: " + id + " FROM BOTBROADCAST " + broadcastSystem.getID());
    }
    
}
