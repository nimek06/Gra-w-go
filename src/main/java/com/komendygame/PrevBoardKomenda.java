package com.komendygame;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;

public class PrevBoardKomenda implements GameKomenda{
    @Override
    public void wykonaj(String[] argumenty, GameControler gameControler, GameBroadcastSystem broadcastSystem) {
        int n = Integer.parseInt(argumenty[0]);
        char kolor = argumenty[argumenty.length-1].charAt(0);
        broadcastSystem.sendToOne(kolor,"BOARDU "+ gameControler.getBoardById(n));
        
    }
    @Override
    public String getName() {
        return "PREVB";
    }
}
