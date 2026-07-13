package com.komendygame;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;

/**
 * Komenda wykonania ruchu.
 *
 * <p>Waliduje turę i koordynaty, a następnie zleca wykonanie ruchu do {@link GameControler}.
 */
public class RuchKomenda implements GameKomenda{// wiersz kolumna kolor
    @Override
    /**
     * Wykonuje ruch na podstawie argumentów (x, y oraz kolor nadawcy na końcu).
     */
    public void wykonaj(String[] argumenty, GameControler gameControler, GameBroadcastSystem broadcastSystem) {
        char kolor = argumenty[argumenty.length-1].charAt(0);
        if(kolor==gameControler.czyjaTura()){
            int x = Integer.parseInt(argumenty[0]);
            int y = Integer.parseInt(argumenty[1]);
            if(x<=gameControler.wielkoscPlanszy()&&y<=gameControler.wielkoscPlanszy()&&x>0&&y>0){
                if(gameControler.wykonajRuch(kolor, x, y)){
                    broadcastSystem.sendToAll("BOARD"+" "+gameControler.getTura()+" "+gameControler.getBoard());
                    broadcastSystem.sendToAll("PKT "+gameControler.getZbicia('C')+"x"+gameControler.getZbicia('B'));
                    broadcastSystem.sendToAll("INFO Ruch wykonany, "+x+" "+y);
                    broadcastSystem.sendToAll("INFO Tura gracza: "+gameControler.czyjaTura());

                } else {
                    broadcastSystem.sendToOne(kolor, "INFO Nie mozna w to miejsce polozyc pionka");
                }
                
            } else {
                broadcastSystem.sendToOne(kolor, "INFO Nie trafiłeś w planszę");
            }
        } else {
            broadcastSystem.sendToOne(kolor, "INFO Nie twoja tura");
        }
        
    }
    @Override
    /**
     * @return nazwa komendy (może być niewykorzystywana)
     */
    public String getName() {
        return null;
    }
}
