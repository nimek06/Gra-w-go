package com.kontrolagry;

import com.serwer.BotBroadcastSystem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GoBot {
    private int idKlienta;
    private GameControler gameControler;
    private BotBroadcastSystem broadcastSystem;

    public GoBot(int idKlienta, BotBroadcastSystem broadcastSystem, GameControler gameControler){
        this.idKlienta=idKlienta;
        this.broadcastSystem=broadcastSystem;
        this.gameControler=gameControler;
    }

    /**
     * Prosta reprezentacja ruchu bota.
     */
    public static final class Move {
        public final boolean pass;
        public final int x; // 0-based
        public final int y; // 0-based

        private Move(boolean pass, int x, int y) {
            this.pass = pass;
            this.x = x;
            this.y = y;
        }

        public static Move pass() {
            return new Move(true, -1, -1);
        }

        public static Move at(int x, int y) {
            return new Move(false, x, y);
        }
    }

    /**
     * Wybiera ruch dla bota na podstawie aktualnego stanu gry.
     *
     * <p>Heurystyka 1-ruch do przodu:
     * <ul>
     *   <li>preferuje zbicia (różnica w {@link Board#getZbicia(char)}),</li>
     *   <li>unika self-atari (własny łańcuch z 1 oddechem po ruchu),</li>
    *   <li>preferuje ruchy w pobliżu istniejących kamieni,</li>
     *   <li>na pustej planszy próbuje zagrać w środek.</li>
     * </ul>
     *
     * <p>Legalność ruchu (samobójstwo/ko) jest weryfikowana przez {@link Board#applyMove(char, int, int)}
     * na kopii {@link Board#copy()}.
     *
     * @param kolor kolor bota ('B' lub 'C')
     * @return wybrany ruch lub PASS, jeśli brak legalnych
     */
    public Move chooseMove(char kolor) {
        Board board = gameControler.getBoardModel();

        if (board == null) {
            return Move.pass();
        }

        int rows = board.getWiersze();
        int cols = board.getKolumny();

        // pusta plansza -> środek
        if (policzPionki(board) == 0) {
            int cx = rows / 2;
            int cy = cols / 2;
            Board sim = board.copy();
            if (sim.applyMove(kolor, cx, cy)) {
                return Move.at(cx, cy);
            }
        }

        List<int[]> candidates = genCandList(board);
        int baseCaptures = board.getZbicia(kolor);

        int bestScore = Integer.MIN_VALUE;
        Move best = null;

        for (int[] c : candidates) {
            int x = c[0];
            int y = c[1];

            Board sim = board.copy();
            if (!sim.applyMove(kolor, x, y)) {
                continue;
            }

            int punkty = sim.getZbicia(kolor) - baseCaptures;
            int oddechy = sim.oddechyLancuch(sim.lancuch(x, y));
            boolean swojak = oddechy <= 1;

            int punktyRuchu = 0;
            punktyRuchu += 1000 * punkty;
            punktyRuchu += 2 * oddechy;
            if (swojak) {
                punktyRuchu -= 200;
            }

            if (punktyRuchu > bestScore) {
                bestScore = punktyRuchu;
                best = Move.at(x, y);
            }
        }

        if (best != null) {
            return best;
        }

        // nie wybrano wczesniej ruchu  
        for (int x = 0; x < rows; x++) {
            for (int y = 0; y < cols; y++) {
                if (!board.czyWolnePole(x, y)) {
                    continue;
                }
                Board sim = board.copy();
                if (sim.applyMove(kolor, x, y)) {
                    return Move.at(x, y);
                }
            }
        }

        return Move.pass();
    }

    private static int policzPionki(Board b) {
        int rows = b.getWiersze();
        int cols = b.getKolumny();
        int count = 0;
        for (int x = 0; x < rows; x++) {
            for (int y = 0; y < cols; y++) {
                if (b.getPionekAt(x, y) != null) {
                    count++;
                }
            }
        }
        return count;
    }

    private static List<int[]> genCandList(Board b) {
        int rows = b.getWiersze();
        int cols = b.getKolumny();
        Set<Integer> set = new HashSet<>();
        boolean anyStone = false;
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int x = 0; x < rows; x++) {
            for (int y = 0; y < cols; y++) {
                if (b.getPionekAt(x, y) == null) {
                    continue;
                }
                anyStone = true;
                for (int[] d : dirs) {
                    int nx = x + d[0];
                    int ny = y + d[1];
                    if (nx < 0 || ny < 0 || nx >= rows || ny >= cols) {
                        continue;
                    }
                    if (b.czyWolnePole(nx, ny)) {
                        set.add(nx * cols + ny);
                    }
                }
            }
        }

        List<int[]> out = new ArrayList<>();
        if (anyStone && !set.isEmpty()) {
            for (int id : set) {
                out.add(new int[]{id / cols, id % cols});
            }
            return out;
        }

        // brak kamieni to wszystkie pola sa kandydatami
        for (int x = 0; x < rows; x++) {
            for (int y = 0; y < cols; y++) {
                if (b.czyWolnePole(x, y)) {
                    out.add(new int[]{x, y});
                }
            }
        }
        return out;
    }

    public void receiveMessage(int id, String message){
        broadcastSystem.sendToClient(message);
    }
}
