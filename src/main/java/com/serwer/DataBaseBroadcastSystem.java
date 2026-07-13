package com.serwer;

import java.util.HashMap;
import java.util.Map;

import com.komendydatabase.DataBaseKomendaManager;

public class DataBaseBroadcastSystem implements BroadcastSystem{

    private final GlobalBroadcastSystem globalBroadcastSystem;
    private final Map<Integer, KlientHandler> klienci;
    private final DataBaseKomendaManager dataBaseKomendaManager;

    private final Map<Integer, Long> activeGameIdByClient = new HashMap<>();
    private final Map<Integer, Integer> activeBoardSizeByClient = new HashMap<>();
    private final Map<Integer, Integer> activeLastTurnByClient = new HashMap<>();

    public DataBaseBroadcastSystem(GlobalBroadcastSystem globalBroadcastSystem){
        this.globalBroadcastSystem = globalBroadcastSystem;
        this.klienci = new HashMap<>();
        this.dataBaseKomendaManager = new DataBaseKomendaManager(this);
    }


    @Override
    public void addKlient(KlientHandler klient) {
        klienci.put(klient.getKlientId(),klient);
        klient.sendMessageToKlient("CONNECTED_DB");    
    }

    @Override
    public void receiveMessage(int idKlienta, String message) {
        if(message.startsWith("SQUIT")){
            klienci.remove(idKlienta);
            activeGameIdByClient.remove(idKlienta);
            activeBoardSizeByClient.remove(idKlienta);
            activeLastTurnByClient.remove(idKlienta);
            System.out.println("DISCONNECTED Klient ID: "+idKlienta+" FROM DataBaseBroadcast");
            globalBroadcastSystem.receiveMessage(idKlienta, "SQUIT");
        } else {
            dataBaseKomendaManager.processCommand(idKlienta, message);
        }    
    }

    public void sendToKlient(int idKLienta, String message){
        klienci.get(idKLienta).sendMessageToKlient(message);
    }

    public void reconnectToGlobal(int clientId) {
        KlientHandler klient = klienci.get(clientId);
        if (klient == null) {
            return;
        }

        activeGameIdByClient.remove(clientId);
        activeBoardSizeByClient.remove(clientId);
        activeLastTurnByClient.remove(clientId);

        klient.setBroadcast(globalBroadcastSystem);
        klient.quitGame();
        sendToKlient(clientId, "CONNECTED");
    }

    public void setActiveGame(int clientId, long gameId, int boardSize, int lastTurn) {
        activeGameIdByClient.put(clientId, gameId);
        activeBoardSizeByClient.put(clientId, boardSize);
        activeLastTurnByClient.put(clientId, lastTurn);
    }

    public long getActiveGameId(int clientId) {
        return activeGameIdByClient.getOrDefault(clientId, -1L);
    }

    public int getActiveBoardSize(int clientId) {
        return activeBoardSizeByClient.getOrDefault(clientId, 0);
    }

    public int getActiveLastTurn(int clientId) {
        return activeLastTurnByClient.getOrDefault(clientId, 0);
    }
}
