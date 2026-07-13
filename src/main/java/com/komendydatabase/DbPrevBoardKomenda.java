package com.komendydatabase;

import com.database.SpringHolder;
import com.database.service.GameHistoryService;
import com.serwer.DataBaseBroadcastSystem;

public class DbPrevBoardKomenda implements DataBaseKomenda {
    @Override
    public void wykonaj(int idKLienta, String[] argumenty, DataBaseBroadcastSystem dataBaseBroadcastSystem) {
        if (argumenty.length < 1) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "WARN Brak numeru tury");
            return;
        }

        int turn;
        try {
            turn = Integer.parseInt(argumenty[0]);
        } catch (Exception e) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "WARN Zly numer tury");
            return;
        }

        long gameId = dataBaseBroadcastSystem.getActiveGameId(idKLienta);
        if (gameId < 0) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "WARN Najpierw wybierz gre: DBLOAD <id>");
            return;
        }

        GameHistoryService hs = SpringHolder.getGameHistoryService();
        if (hs == null) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "WARN DB niedostepne");
            return;
        }

        String state = hs.getBoardState(gameId, turn);
        if (state == null) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "WARN Brak zapisu dla tury " + turn);
            return;
        }

        dataBaseBroadcastSystem.sendToKlient(idKLienta, "BOARDU " + state);
    }
}
