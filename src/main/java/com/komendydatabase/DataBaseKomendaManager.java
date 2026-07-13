package com.komendydatabase;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.serwer.DataBaseBroadcastSystem;

public class DataBaseKomendaManager {

    private Map<String, DataBaseKomenda> listaKomend;
    private DataBaseBroadcastSystem dataBaseBroadcastSystem;

    public DataBaseKomendaManager(DataBaseBroadcastSystem dataBaseBroadcastSystem){
        this.dataBaseBroadcastSystem=dataBaseBroadcastSystem;

        this.listaKomend = new HashMap<>();

        listaKomend.put("DBLIST", new DbListKomenda());
        listaKomend.put("DBLOAD", new DbLoadKomenda());
        listaKomend.put("PREVB", new DbPrevBoardKomenda());
        listaKomend.put("RECONNECT", new DbReconnectKomenda());

    }


    public void processCommand(int idKlienta, String input){
        String[] args = input.split(" ");
        String command = args[0].toUpperCase(Locale.ROOT);
        String[] argumenty = Arrays.copyOfRange(args, 1, args.length);

        if(commandExists(command)){
            listaKomend.get(command).wykonaj(idKlienta,argumenty,dataBaseBroadcastSystem);
        } else {
            dataBaseBroadcastSystem.sendToKlient(idKlienta, "WARN Nieznana komenda!");
        }

    }

    private boolean commandExists(String command){
        return listaKomend.containsKey(command);
    }
}
