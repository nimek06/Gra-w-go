package com.komendygame;

import java.util.Arrays;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;

/**
 * Komenda czatu.
 *
 * <p>Składa wiadomość tekstową i wysyła ją do drugiego gracza.
 */
public class CzatKomenda implements GameKomenda {
    @Override
    /**
     * Wysyła wiadomość czatu do przeciwnika.
     */
    public void wykonaj(String[] argumenty, GameControler gameControler, GameBroadcastSystem broadcastSystem) {
        char kolor = argumenty[argumenty.length-1].charAt(0);
        String[] args = Arrays.copyOfRange(argumenty, 0, argumenty.length-1);
        String message="CZAT GRACZ "+kolor+": ";
        for (String string : args) {
            message = message + string + " ";
        }
        broadcastSystem.sendToOther(kolor, message);

        
    }
    @Override
    /**
     * @return nazwa komendy
     */
    public String getName() {
        
        return "CZAT";
    }
    
}
