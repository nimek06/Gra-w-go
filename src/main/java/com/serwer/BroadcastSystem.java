package com.serwer;

public interface BroadcastSystem {

    void receiveMessage(int id, String message);
    void addKlient(KlientHandler klient);
} 