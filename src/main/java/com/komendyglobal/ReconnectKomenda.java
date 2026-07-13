package com.komendyglobal;

import com.serwer.GlobalBroadcastSystem;

public class ReconnectKomenda implements GlobalKomenda{
    @Override
    public synchronized void wykonaj(int idKlienta, String[] argumenty, GlobalBroadcastSystem broadcastSystem) {
        broadcastSystem.getKlient(idKlienta).setBroadcast(broadcastSystem);
    }
    
}
