package com.komendybot;

import com.kontrolagry.GameControler;
import com.serwer.BotBroadcastSystem;

public class PasBot implements BotKomenda{
    @Override
    public void wykonaj(int id, char kolor, String[] argumenty, BotBroadcastSystem broadcastSystem,
            GameControler gameControler) {
        if(id>=0){
            if(kolor!=gameControler.czyjaTura()){
                broadcastSystem.sendToClient("INFO Nie twoja tura!");
                return;
            } 
            if(gameControler.graczPasuje(kolor)){
                int pktC = gameControler.getWynik('C');
                int pktB = gameControler.getWynik('B');
                broadcastSystem.sendToClient("ENDE "+pktC+"x"+pktB);
            } else {
                broadcastSystem.sendToClient("INFO Gracz rezygnuje z ruchu");
                broadcastSystem.sendToClient("INFO Tura gracza: "+gameControler.czyjaTura());
                broadcastSystem.sendToBot("PAS");
            }
        } else {
            if(gameControler.graczPasuje(kolor)){
                int pktC = gameControler.getWynik('C');
                int pktB = gameControler.getWynik('B');
                broadcastSystem.sendToClient("ENDE "+pktC+"x"+pktB);
            } else {
                broadcastSystem.sendToClient("INFO Bot zrezygnował z ruchu");
            }
        }
        


    }
}
