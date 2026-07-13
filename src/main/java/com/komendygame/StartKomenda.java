package com.komendygame;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;

/**
 * Komenda startu gry.
 *
 * <p>Inicjalizuje rozgrywkę i ustala rozmiar planszy.
 */
public class StartKomenda implements GameKomenda{
    @Override
    /**
     * Uruchamia grę na podstawie argumentu rozmiaru planszy.
     */
    public void wykonaj(String[] argumenty, GameControler gameControler, GameBroadcastSystem broadcastSystem) {
        int n=0;
        char kolor = argumenty[argumenty.length-1].charAt(0);
        if(kolor=='C'&&broadcastSystem.liczbaGraczy()==2){
            try{
                n = Integer.parseInt(argumenty[0]);
                gameControler.startGame(n, n);
                broadcastSystem.sendToAll("START GRY, Plansza: "+n+"x"+n);
                broadcastSystem.sendToAll("INFO START GRY, Plansza: "+n+"x"+n);
                broadcastSystem.sendToAll("INFO Tura gracza: "+gameControler.czyjaTura());
                broadcastSystem.playGame(n);

            } catch (Exception e){
                broadcastSystem.sendToOne(kolor,"Jeśli chcesz wystartować grę to wpisz 'START liczbaWierszy'");
                e.printStackTrace();
            }
            
        } else {
            broadcastSystem.sendToOne(kolor, "WARN Poczekaj na drugiego gracza!");
        }
        
    }
    @Override
    /**
     * @return nazwa komendy (może być niewykorzystywana)
     */
    public String getName() {
        return "START";
    }
}
