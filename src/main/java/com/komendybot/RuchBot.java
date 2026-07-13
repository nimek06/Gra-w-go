package com.komendybot;

import com.kontrolagry.GameControler;
import com.serwer.BotBroadcastSystem;


public class RuchBot implements BotKomenda{
    @Override
    public void wykonaj(int id, char kolor, String[] argumenty, BotBroadcastSystem broadcastSystem, GameControler gameControler){
        if(kolor==gameControler.czyjaTura()){
            int x = Integer.parseInt(argumenty[0]);
            int y = Integer.parseInt(argumenty[1]);
            if(x<=gameControler.wielkoscPlanszy()&&y<=gameControler.wielkoscPlanszy()&&x>0&&y>0){
                if(gameControler.wykonajRuch(kolor, x, y)){
                    broadcastSystem.sendToClient("BOARD"+" "+gameControler.getTura()+" "+gameControler.getBoard());
                    broadcastSystem.sendToClient("PKT "+gameControler.getZbicia('C')+"x"+gameControler.getZbicia('B'));
                    broadcastSystem.sendToClient("INFO Ruch wykonany, "+x+" "+y);
                    broadcastSystem.sendToClient("INFO Tura gracza: "+gameControler.czyjaTura());

                    broadcastSystem.sendToBot("RUCH");

                } else {
                    broadcastSystem.sendToClient("INFO Nie mozna w to miejsce polozyc pionka");
                }
                
            } else {
                broadcastSystem.sendToClient("INFO Nie trafiłeś w planszę");
            }
        } else {
            broadcastSystem.sendToClient("INFO Nie twoja tura");
        }
        
    }
}
