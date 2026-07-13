package com.komendybot;

import com.kontrolagry.GameControler;
import com.serwer.BotBroadcastSystem;

public class PoddanieBot implements BotKomenda{
    @Override
    public void wykonaj(int id, char kolor, String[] argumenty, BotBroadcastSystem broadcastSystem,
            GameControler gameControler) {
        if(id>=0){
            broadcastSystem.sendToBot("WIN");
            broadcastSystem.sendToClient("LOSE");
        } else {
            broadcastSystem.sendToBot("LOSE");
            broadcastSystem.sendToClient("WIN");
        }
    }
}
