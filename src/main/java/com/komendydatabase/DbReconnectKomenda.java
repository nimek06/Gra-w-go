package com.komendydatabase;

import com.serwer.DataBaseBroadcastSystem;

public class DbReconnectKomenda implements DataBaseKomenda {
    @Override
    public void wykonaj(int idKLienta, String[] argumenty, DataBaseBroadcastSystem dataBaseBroadcastSystem) {
        dataBaseBroadcastSystem.reconnectToGlobal(idKLienta);
    }
}
