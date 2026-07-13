package com.komendybot;

import com.kontrolagry.GameControler;
import com.serwer.BotBroadcastSystem;

public class PrevBoardBot implements BotKomenda{
    @Override
    public void wykonaj(int id, char kolor, String[] argumenty, BotBroadcastSystem broadcastSystem,GameControler gameControler) {
        int n = Integer.parseInt(argumenty[0]);
        broadcastSystem.sendToClient("BOARDU "+ gameControler.getBoardById(n));
    }
}
