package com.komendyglobal;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import com.serwer.GameBroadcastSystem;
import com.serwer.GlobalBroadcastSystem;
import com.serwer.KlientHandler;

public class GlobalKomendaManager {
    private Map<String, GlobalKomenda> listaKomend = new HashMap<>();
    private GlobalBroadcastSystem broadcastSystem;
    

    public GlobalKomendaManager(GlobalBroadcastSystem broadcastSystem){
        this.broadcastSystem=broadcastSystem;
        
        listaKomend.put("PLAYPLAYER", new PlayPlayerKomenda());
        listaKomend.put("CONNECTROOM", new ConnectRoomKomenda());
        listaKomend.put("PLAYBOT", new PlayBotKomenda());
        listaKomend.put("CONNECTDB", new ConnectDataBaseKomenda());
        listaKomend.put("RECONNECT", new ReconnectKomenda());


    }


    public synchronized void processCommand(int idKlienta, String input){
        String[] args = input.split(" ");
        String command = args[0].toUpperCase();
        String[] argumenty = Arrays.copyOfRange(args, 1, args.length);

        if(commandExists(command)){
            listaKomend.get(command).wykonaj(idKlienta,argumenty,broadcastSystem);
        } else {
            broadcastSystem.sendToId(idKlienta, "WARN Nieznana Komenda!");
        }

    }

    private boolean commandExists(String command){
        return listaKomend.containsKey(command);
    }

}
