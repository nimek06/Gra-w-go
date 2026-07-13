package com.kontrolagry;

import com.database.SpringHolder;
import com.database.service.GameHistoryService;

//to do - kontrola gry, broadcast system tu będzie wysyłał linie, działanie jak KlientHandler 
//będzie przechowywał boarda i wykonywał na nim zmiany, kontrola tury - B lub C 
//pytanie czy on będzie wysyłał komunikaty do broadcastsystemu czy nie ale raczej nie zeby oddzielic logike 
//ale raczej kazda metoda to bedzie boolean i broadcastsystem bedzie sprawdzal czy zwrocona prawda czy falsz 
//i wtedy bedzie jazda ze zwracaniem bledow -> chyba najlepsza opcja

/**
 * Kontroler logiki rozgrywki (tury, wykonywanie ruchów, pasy/koniec gry).
 *
 * <p>Deleguje walidację ruchu i punktację do {@link Board}.
 */
public class GameControler {
    private Board board;    
    int tura;
    int wielkosc=0;
    private int pas;
    private int ende;

    private long gameId = -1;
    private GameHistoryService historyService;

    private GameHistoryService history() {
        if (historyService != null) {
            return historyService;
        }
        historyService = SpringHolder.getGameHistoryService();
        return historyService;
    }

    /**
     * Inicjalizuje nową grę i tworzy planszę.
     *
     * @param wiersze liczba wierszy planszy
     * @param kolumny liczba kolumn planszy
     */
    public void startGame(int wiersze, int kolumny){
        board = new Board(wiersze, kolumny);
        this.wielkosc = wiersze;
        this.tura = 0;
        pas=0;
        ende=0;

        GameHistoryService hs = history();
        if (hs != null) {
            try {
                gameId = hs.startNewGame(wiersze, board.stringFormat());
            } catch (Exception ignored) {
                gameId = -1;
            }
        } else {
            gameId = -1;
        }
    }

    public String getStringBoard(){
        return board.stringFormat();
    }

    public String getBoard(){
        return board.stringFormat();
    }

    /**
     * Zwraca model planszy.
     *
     * <p>Do symulacji ruchów (np. bot) używaj {@link Board#copy()}, aby nie modyfikować gry.
     *
     * @return model planszy
     */
    public Board getBoardModel() {
        return board;
    }
    public String getBoardById(int n){
        GameHistoryService hs = history();
        if (hs != null && gameId >= 0) {
            try {
                String state = hs.getBoardState(gameId, n);
                if (state != null) {
                    return state;
                }
            } catch (Exception ignored) {
                // fallback niżej
            }
        }
        return board.getPrevBoard(n);
    }
    public int getTura(){
        return tura;
    }
    /**
     * Próbuje wykonać ruch gracza na planszy.
     *
     * @param kolor kolor gracza ('B' lub 'C')
     * @param x współrzędna wiersza (1-based)
     * @param y współrzędna kolumny (1-based)
     * @return {@code true} jeśli ruch wykonano; w przeciwnym razie {@code false}
     */
    public boolean wykonajRuch(char kolor, int x, int y){
        pas=0;
        ende=0;
        if (board.applyMove(kolor, x - 1, y - 1)) {
            tura++;

            GameHistoryService hs = history();
            if (hs != null && gameId >= 0) {
                try {
                    hs.saveState(gameId, tura, board.stringFormat());
                } catch (Exception ignored) {
                }
            }
            return true;
        }
        return false;
    }

    public char czyjaTura(){
        if(tura % 2 == 0){
            return 'C';
        } else {
            return 'B';
        }
    }

    public int wielkoscPlanszy(){
        return wielkosc;
    }

    public Pionek getPionek(int x, int y){
        return board.getPionekAt(x-1, y-1);
    }

    /**
     * Rejestruje PASS aktualnego gracza.
     *
     * <p>Zwraca {@code true}, jeśli nastąpiły dwa pasy z rzędu (koniec gry i liczenie punktów).
     * W przeciwnym razie przełącza turę i zwraca {@code false}.
     *
     * @return czy po tym pasie gra powinna się zakończyć
     */
    public boolean graczPasuje(){
        char kolor = czyjaTura();
        return graczPasuje(kolor);
    }

    public boolean graczPasuje(char kolor){
        pas++;
        tura++;

        GameHistoryService hs = history();
        if (hs != null && gameId >= 0) {
            try {
                hs.saveState(gameId, tura, board.stringFormat());
            } catch (Exception ignored) {
            }
        }

        if(pas==2){
            pas=0;
            return true;
        }
        return false;
    }

    /**
     * Zwraca wynik gracza jako {@code terytorium + zbicia}.
     *
     * @param kolor 'B' albo 'C'
     * @return wynik
     */
    public int getWynik(char kolor){
        return board.getWynik(kolor);
    }

    /**
     * Zwraca liczbę zbić wykonanych przez gracza.
     *
     * @param kolor 'B' albo 'C'
     * @return liczba zbić
     */
    public int getZbicia(char kolor){
        return board.getZbicia(kolor);
    }

    /**
     * Mechanizm potwierdzenia zakończenia gry (np. "ENDE").
     *
     * @return {@code true} jeśli obaj gracze potwierdzili zakończenie
     */
    public boolean graEnde(){
        ende++;
        return ende==2;
    }

    /**
     * Czyści stan potwierdzania zakończenia gry.
     */
    public void nieEnde(){
        ende=0;
    }
}
