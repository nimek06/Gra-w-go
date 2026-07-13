package com.komendydatabase;

import java.util.List;

import com.database.SpringHolder;
import com.database.service.GameHistoryService;
import com.database.service.GameHistoryService.GameInfo;
import com.serwer.DataBaseBroadcastSystem;

public class DbListKomenda implements DataBaseKomenda {
    @Override
    public void wykonaj(int idKLienta, String[] argumenty, DataBaseBroadcastSystem dataBaseBroadcastSystem) {
        GameHistoryService hs = SpringHolder.getGameHistoryService();
        if (hs == null) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "WARN DB niedostepne");
            return;
        }

        List<GameInfo> games = hs.listGames();
        if (games.isEmpty()) {
            dataBaseBroadcastSystem.sendToKlient(idKLienta, "DBLIST");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < games.size(); i++) {
            GameInfo g = games.get(i);
            if (i > 0) {
                sb.append(';');
            }
            sb.append(g.id()).append('|')
                    .append(g.startedAt()).append('|')
                    .append(g.boardSize()).append('|')
                    .append(g.lastTurn());
        }

        dataBaseBroadcastSystem.sendToKlient(idKLienta, "DBLIST " + sb);
    }
}
