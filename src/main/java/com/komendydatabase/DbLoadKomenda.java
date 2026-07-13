package com.komendydatabase;

import com.database.SpringHolder;
import com.database.service.GameHistoryService;
import com.database.service.GameHistoryService.GameInfo;
import com.serwer.DataBaseBroadcastSystem;

public class DbLoadKomenda implements DataBaseKomenda {
    @Override
    public void wykonaj(int idKLienta, String[] argumenty, DataBaseBroadcastSystem dataBaseBroadcastSystem) {
        if (argumenty.length < 1) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "WARN Brak id gry");
            return;
        }

        long gameId;
        try {
            gameId = Long.parseLong(argumenty[0]);
        } catch (Exception e) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "WARN Zle id gry");
            return;
        }

        GameHistoryService hs = SpringHolder.getGameHistoryService();
        if (hs == null) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "WARN DB niedostepne");
            return;
        }

        GameInfo info = hs.getGameInfo(gameId);
        if (info == null) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "WARN Nie znaleziono gry id=" + gameId);
            return;
        }

        int lastTurn = info.lastTurn();
        String lastState = hs.getBoardState(gameId, lastTurn);
        if (lastState == null) {
            lastTurn = 0;
            lastState = hs.getBoardState(gameId, 0);
        }
        if (lastState == null) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "WARN Brak zapisanej historii dla gry id=" + gameId);
            return;
        }

        dataBaseBroadcastSystem.setActiveGame(idKLienta, gameId, info.boardSize(), lastTurn);

        int n = info.boardSize();
        dataBaseBroadcastSystem.sendToKlient(idKLienta, "START GRY, Plansza: " + n + "x" + n);
        dataBaseBroadcastSystem.sendToKlient(idKLienta, "BOARD " + lastTurn + " " + lastState);
        dataBaseBroadcastSystem.sendToKlient(idKLienta,
                "INFO Wczytano gre id=" + gameId + " (" + info.startedAt() + ")");
    }
}
