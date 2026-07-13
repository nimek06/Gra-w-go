package com.komendybot;

import com.kontrolagry.GameControler;
import com.serwer.BotBroadcastSystem;

public class StartBot implements BotKomenda{
    @Override
    public void wykonaj(int id, char kolor, String[] argumenty, BotBroadcastSystem broadcastSystem, GameControler gameControler){
        int n = Integer.parseInt(argumenty[0]);
        gameControler.startGame(n, n);
        broadcastSystem.sendToClient("START GRY, Plansza: "+n+"x"+n);
        broadcastSystem.sendToClient("BOARD "+gameControler.getTura()+" "+gameControler.getBoard());
        broadcastSystem.sendToClient("INFO START GRY, Plansza: "+n+"x"+n);
        broadcastSystem.sendToClient("INFO Tura gracza: "+gameControler.czyjaTura());
        broadcastSystem.playGame(n);
    }
}
