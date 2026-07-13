package com.komendydatabase;

import com.serwer.DataBaseBroadcastSystem;

public interface DataBaseKomenda {
    void wykonaj(int idKLienta, String[] argumenty, DataBaseBroadcastSystem dataBaseBroadcastSystem);
} 
