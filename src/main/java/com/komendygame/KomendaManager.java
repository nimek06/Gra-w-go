package com.komendygame;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import com.kontrolagry.GameControler;
import com.serwer.GameBroadcastSystem;

/**
 * Rejestr i dispatcher komend tekstowych odbieranych od klientów.
 *
 * <p>Tworzy mapę nazw komend na implementacje {@link GameKomenda} i deleguje
 * wykonanie na podstawie pierwszego tokena wejścia.
 */
public class KomendaManager {
    private Map<String, GameKomenda> listaKomend = new HashMap<>();//mapa z komendami
    private GameControler gameControler;
    private GameBroadcastSystem broadcastSystem;

    /**
     * Tworzy managera i rejestruje dostępne komendy.
     *
     * @param gameControler kontroler gry
     * @param broadcastSystem system rozgłoszeniowy serwera
     */
    public KomendaManager(GameControler gameControler, GameBroadcastSystem broadcastSystem){
        this.broadcastSystem=broadcastSystem;
        this.gameControler=gameControler;

        listaKomend.put("TEST", new TestKomenda());//tak o sie dodaje nowe komendy jak cos
        listaKomend.put("START", new StartKomenda());
        listaKomend.put("RUCH", new RuchKomenda());
        listaKomend.put("CZAT", new CzatKomenda());
        listaKomend.put("PAS", new PasKomenda());
        listaKomend.put("PODDANIE", new PoddanieKomenda());
        listaKomend.put("ENDE",new EndeKomenda());
        listaKomend.put("GETKOLOR", new GetKolorKomenda());
        listaKomend.put("PREVB",new PrevBoardKomenda());
        listaKomend.put("GAMEQUIT",new QuitGameKomenda());
    }

    /**
     * Przetwarza linię tekstu z klienta: wyciąga nazwę komendy i argumenty.
     *
     * @param kolor kolor gracza wysyłającego
     * @param input wejście tekstowe
     */
    public synchronized void processKomenda(int id, String input, char kolor){
        
        input = input+" "+id+" "+kolor;
        String[] args = input.split(" "); //podzial jak strtok
        String komenda = args[0].toUpperCase(); //wyciaganie komendy i do upper zeby nie bylo case sensitive
        String[] argumenty = Arrays.copyOfRange(args, 1, args.length);//i tu jej argumenty

        if(komendaExists(komenda)){//jesli istnieje to wykonujemy
            GameKomenda kom = listaKomend.get(komenda);// bierzemy ją sobie
            kom.wykonaj(argumenty, gameControler, broadcastSystem);//wykonanie
        } else{
            broadcastSystem.sendToOne(kolor, "WARN Nieznana komenda: "+komenda);//no zla komenda
        }
    }



    /**
     * Sprawdza, czy komenda o danej nazwie jest zarejestrowana.
     *
     * @param komenda nazwa komendy
     * @return {@code true} jeśli istnieje; inaczej {@code false}
     */
    public Boolean komendaExists(String komenda){ //czy istnieje szmata
        return listaKomend.containsKey(komenda);
    }
}
