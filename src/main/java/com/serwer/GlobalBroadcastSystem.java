package com.serwer;

import java.util.HashMap;
import java.util.Map;

import com.komendyglobal.GlobalKomendaManager;

public class GlobalBroadcastSystem implements BroadcastSystem{
    private volatile Map<Integer, BotBroadcastSystem> botPokojeGry;    
    private int botPokojeGryCount;
    private volatile Map<Integer, KlientHandler> klienci;

    private GameBroadcastSystem room1BroadcastSystem;
    private GameBroadcastSystem room2BroadcastSystem;
    private GameBroadcastSystem room3BroadcastSystem;
    private DataBaseBroadcastSystem dataBaseBroadcastSystem;

    private volatile GlobalKomendaManager komendaManager;

    public GlobalBroadcastSystem(){
        klienci = new HashMap<>();
        komendaManager = new GlobalKomendaManager(this);
        room1BroadcastSystem = new GameBroadcastSystem(1,this);
        room2BroadcastSystem = new GameBroadcastSystem(2,this);
        room3BroadcastSystem = new GameBroadcastSystem(3,this);
        dataBaseBroadcastSystem = new DataBaseBroadcastSystem(this);
        botPokojeGry = new HashMap<>();
        this.botPokojeGryCount=0;
    }

    @Override
    public synchronized void addKlient(KlientHandler handler){
        klienci.put(handler.getKlientId(),handler);
        sendToId(handler.getKlientId(), "CONNECTED");
        System.out.println("CONNECTED Klient ID: "+handler.getKlientId());
    }

    @Override
    public synchronized void receiveMessage(int idKlienta, String message){
        if(message.startsWith("SQUIT")){
            klienci.remove(idKlienta);
            System.out.println("DISCONNECTED Klient ID: "+idKlienta+" FROM SERVER");
        } else {
            komendaManager.processCommand(idKlienta, message);
        }
        
    }

    public synchronized void sendToId(int idKlienta, String message){
        klienci.get(idKlienta).sendMessageToKlient(message);
    }

    public synchronized void sendToAll(String message){
        for(int i=0;i<klienci.size();i++){
            if(klienci.containsKey(i)){
                KlientHandler klient = klienci.get(i);
                if(!klient.isInGame()){
                    klient.sendMessageToKlient(message);
                }
            }
            
        }
    }


    public String getAllRoomsPlayerCount(){
        return room1BroadcastSystem.liczbaGraczy() + " " + room2BroadcastSystem.liczbaGraczy() + " " + room3BroadcastSystem.liczbaGraczy();
    }
    
    public int getRoomPlayerCount(int id){
        switch(id){
            case 1: return room1BroadcastSystem.liczbaGraczy();
            case 2: return room2BroadcastSystem.liczbaGraczy();
            case 3: return room3BroadcastSystem.liczbaGraczy();
            default: return 0;
        }
    }

    public void przypiszKlientaDoGry(int idKlienta,int idRoom){
        KlientHandler klient = klienci.get(idKlienta);
        klient.playGame();
        switch(idRoom){
            case 1: {
                room1BroadcastSystem.addKlient(klient);
                klient.setBroadcast(room1BroadcastSystem);
                break;
            }
            case 2: {
                room2BroadcastSystem.addKlient(klient);
                klient.setBroadcast(room2BroadcastSystem);
                break;
            }
            case 3: {
                room3BroadcastSystem.addKlient(klient);
                klient.setBroadcast(room3BroadcastSystem);
                break;
            }
            default: sendToId(idKlienta, "WARN Zły numer pokoju!");
        }
    }

    public void przypiszKlientaDoBazyDanych(int idKlienta){
        KlientHandler klient = klienci.get(idKlienta);
        dataBaseBroadcastSystem.addKlient(klient);
        klient.setBroadcast(dataBaseBroadcastSystem);
    }

    public synchronized void przypiszKlientaDoBotPokoju(int idKLienta){
        botPokojeGryCount++;
        KlientHandler klient = klienci.get(idKLienta);
        BotBroadcastSystem botBroadcastSystem = new BotBroadcastSystem(botPokojeGryCount,this);
        botPokojeGry.put(botPokojeGryCount, botBroadcastSystem);
        klient.setBroadcast(botBroadcastSystem);
        botBroadcastSystem.addKlient(klient);
    }



    public KlientHandler getKlient(int idKlienta){{
        return klienci.get(idKlienta);
    }}
}
