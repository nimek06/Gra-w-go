package com.komendybot;

import com.kontrolagry.GameControler;
import com.serwer.BotBroadcastSystem;

public interface BotKomenda {
    void wykonaj(int id, char kolor, String[] argumenty, BotBroadcastSystem broadcastSystem, GameControler gameControler);
} 