package com.komendybot;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.kontrolagry.GameControler;
import com.serwer.BotBroadcastSystem;



public class BotKomendaManager {
    private Map<String, BotKomenda> listaKomend;
    private BotBroadcastSystem broadcastSystem;
    private GameControler gameControler;

    public BotKomendaManager(BotBroadcastSystem broadcastSystem, GameControler gameControler){
        this.broadcastSystem=broadcastSystem;
        this.gameControler=gameControler;
        this.listaKomend = new HashMap<>();

        listaKomend.put("START",new StartBot());
        listaKomend.put("RUCH",new RuchBot());
        listaKomend.put("PREVB",new PrevBoardBot());
        listaKomend.put("PODDANIE",new PoddanieBot());
        listaKomend.put("GAMEQUIT",new QuitGameBot());
        listaKomend.put("PAS", new PasBot());
        listaKomend.put("ENDE", new EndeBot());

    }

    public synchronized void processCommand(int idKlienta, char kolor, String input){
        System.out.println("idKlienta: "+idKlienta+" kolor: "+kolor);
        String[] args = input.split(" ");
        String command = args[0].toUpperCase(Locale.ROOT);
        String[] argumenty = Arrays.copyOfRange(args, 1, args.length);

        if(commandExists(command)){
            listaKomend.get(command).wykonaj(idKlienta,kolor,argumenty,broadcastSystem,gameControler);
        } else {
            broadcastSystem.sendToClient("WARN Nieznana komenda "+command);
        }

    }

    private boolean commandExists(String command){
        return listaKomend.containsKey(command);
    }

    
}
