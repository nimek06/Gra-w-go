package com.komendyglobal;

import com.serwer.GlobalBroadcastSystem;

public class ConnectDataBaseKomenda implements GlobalKomenda{
    @Override
    public void wykonaj(int id, String[] argumenty, GlobalBroadcastSystem broadcastSystem) {
        broadcastSystem.przypiszKlientaDoBazyDanych(id);
    }
}
