package com.komendyglobal;

import com.serwer.GlobalBroadcastSystem;

public class PlayBotKomenda implements GlobalKomenda{
    @Override
    public void wykonaj(int id, String[] argumenty, GlobalBroadcastSystem broadcastSystem) {
        broadcastSystem.przypiszKlientaDoBotPokoju(id);
    }
}
