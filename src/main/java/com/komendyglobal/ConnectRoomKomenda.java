package com.komendyglobal;

import com.serwer.GlobalBroadcastSystem;

public class ConnectRoomKomenda implements GlobalKomenda{
    @Override
    public void wykonaj(int id, String[] argumenty, GlobalBroadcastSystem broadcastSystem) {
        int idRoom = Integer.parseInt(argumenty[0]);
        if(broadcastSystem.getRoomPlayerCount(idRoom)<2){
            broadcastSystem.przypiszKlientaDoGry(id, idRoom);
            broadcastSystem.sendToAll("ROOMU "+broadcastSystem.getAllRoomsPlayerCount());
        } else {
            broadcastSystem.sendToId(id, "WARN Pokój pełny!");
        }
    }
    
}
