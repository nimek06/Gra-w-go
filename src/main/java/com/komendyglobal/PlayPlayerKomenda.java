package com.komendyglobal;

import com.serwer.GlobalBroadcastSystem;

public class PlayPlayerKomenda implements GlobalKomenda{
    @Override
    public void wykonaj(int id, String[] argumenty, GlobalBroadcastSystem broadcastSystem) {
        broadcastSystem.sendToId(id, "ROOM "+broadcastSystem.getAllRoomsPlayerCount());
    }
}
