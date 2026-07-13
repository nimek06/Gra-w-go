package com.komendygame;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;

public class GetKolorKomenda implements GameKomenda{
    @Override
    public void wykonaj(String[] argumenty, GameControler gameControler, GameBroadcastSystem broadcastSystem) {
        int id = Integer.parseInt(argumenty[argumenty.length-2]);
        if(broadcastSystem.liczbaGraczy()>=2){
            return;
        }
        
    }
    @Override
    public String getName() {
        return "GETKOLOR";
    }
}
