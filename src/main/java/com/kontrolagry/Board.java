package com.kontrolagry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Model planszy gry Go.
 *
 * <p>Odpowiada za stan pól, wykonywanie ruchu (w tym samobójstwo i proste ko),
 * wykrywanie zbić oraz liczenie punktów (zbicia i terytorium).
 *
 * <p>Kolory graczy są reprezentowane znakami: 'B' oraz 'C'.
 */
public class Board {
    private int wiersze;
    private int kolumny;
    private Pionek[][] plansza;

    private final List<String> history = new ArrayList<>();
    private String lastState;
    private String twoBackState;
    private int zbiciaB;
    private int zbiciaC;

    Board(int wiersze, int kolumny){
        this.wiersze = wiersze;
        this.kolumny = kolumny;
        plansza = new Pionek[wiersze][kolumny];
        initPLansza(wiersze, kolumny);

        history.clear();
        String init = stringFormat();
        history.add(init);
        lastState = init;
        twoBackState = null;

        zbiciaB = 0;
        zbiciaC = 0;
    }

    /**
     * Zwraca liczbę wierszy planszy.
     *
     * @return liczba wierszy
     */
    public int getWiersze() {
        return wiersze;
    }

    /**
     * Zwraca liczbę kolumn planszy.
     *
     * @return liczba kolumn
     */
    public int getKolumny() {
        return kolumny;
    }

    /**
     * Tworzy głęboką kopię planszy do symulacji ruchów (np. bot).
     *
     * <p>Kopia zawiera stan pól, liczniki zbić oraz historię potrzebną do prostego ko.
     *
     * @return niezależna kopia obiektu {@link Board}
     */
    public Board copy() {
        Board copy = new Board(this.wiersze, this.kolumny);

        // kopiujemy planszę
        Pionek[][] newPlansza = new Pionek[wiersze][kolumny];
        for (int w = 0; w < wiersze; w++) {
            for (int k = 0; k < kolumny; k++) {
                Pionek p = this.plansza[w][k];
                if (p == null) {
                    newPlansza[w][k] = null;
                } else {
                    Pionek pc = new Pionek(p.getKolor(), p.getX(), p.getY());
                    pc.setIleOddechow(p.getIleOddechow());
                    newPlansza[w][k] = pc;
                }
            }
        }
        copy.plansza = newPlansza;

        // kopiujemy historię/ko
        copy.history.clear();
        copy.history.addAll(this.history);
        copy.lastState = this.lastState;
        copy.twoBackState = this.twoBackState;

        // kopiujemy liczniki zbić
        copy.zbiciaB = this.zbiciaB;
        copy.zbiciaC = this.zbiciaC;

        return copy;
    }

    /**
     * Zwraca kopię historii stanów planszy w formacie {@link #stringFormat()}.
     *
     * @return kopia historii (modyfikacje nie wpływają na obiekt {@link Board})
     */
    public List<String> getHistorySnapshot() {
        return new ArrayList<>(history);
    }

    public void initPLansza(int wiersze, int kolumny){
        for(int w=0;w<wiersze;w++){
            for(int k=0;k<kolumny;k++){
                plansza[w][k] = null;
            }
        }
    }

    /**
     * Formatuje planszę do postaci stringa (wiersze oddzielone spacją).
     * Puste pole ma znak 'o'.
     *
     * @return stan planszy jako string
     */
    public String stringFormat(){
        String planszaString="";
        for(int w=0;w<wiersze;w++){
            for(int k=0;k<kolumny;k++){
                planszaString = planszaString + (plansza[w][k] == null ? 'o' : plansza[w][k].getKolor());
            }
            planszaString = planszaString +" ";
        }
        return planszaString;
    }

    public String drawBoard(){
        String planszaString="BOARD\n";
        planszaString = planszaString +"  ";
        for(int i=1;i<=kolumny;i++){
            planszaString = planszaString + " "+i+" ";
        }
        planszaString = planszaString +"\n";
        for(int w=0;w<wiersze;w++){
            planszaString = planszaString +(w+1)+" ";
            for(int k=0;k<kolumny;k++){
                char symbol = (plansza[w][k] == null ? 'o' : plansza[w][k].getKolor());
                planszaString = planszaString +"["+symbol+"]";
            }
            planszaString = planszaString +"\n";
        }
        return planszaString;
    }
    public String getPrevBoard(int n){
        return history.get(n);
    }

    public void setPole(char kolor, int x, int y){
        plansza[x][y] = new Pionek(kolor, x, y);
        obliczOddechy(x, y);
        if(!plansza[x][y].czyZywy()) {
            plansza[x][y] = null;
        }
    }

    /**
     * Próbuje wykonać ruch na planszy.
     *
     * <p>Weryfikuje:
     * <ul>
     *   <li>czy pole jest wolne i w granicach,</li>
     *   <li>czy ruch nie jest samobójstwem (łańcuch ma &gt;0 oddechów),</li>
     *   <li>czy nie łamie reguły prostego ko (powtórka pozycji sprzed 2 ruchów).</li>
     * </ul>
     *
     * <p>W przypadku ruchu nielegalnego przywracany jest stan planszy oraz liczniki zbić.
     *
     * @param kolor kolor gracza ('B' lub 'C')
     * @param x współrzędna wiersza (0-based)
     * @param y współrzędna kolumny (0-based)
     * @return {@code true} jeśli ruch wykonano; {@code false} jeśli nielegalny
     */
    public boolean applyMove(char kolor, int x, int y) {
        if (!inBounds(x, y)) {
            return false;
        }
        if (plansza[x][y] != null) {
            return false;
        }

        Pionek[][] snapshot = snapshotPlansza();
        int zbiciaB0 = zbiciaB;
        int zbiciaC0 = zbiciaC;

        plansza[x][y] = new Pionek(kolor, x, y);

        // po postawieniu sprawdzamy bicie przeciwnika
        int zbite = wykonajZbiciaPoRuchu(kolor);
        if (kolor == 'B') {
            zbiciaB += zbite;
        } else if (kolor == 'C') {
            zbiciaC += zbite;
        }

        // teraz oceniamy, czy nasza grupa ma oddechy
        Set<Integer> group = lancuch(x, y);
        int oddechyGrupy = oddechyLancuch(group);
        for (int cur : group) {
            int gx = xPos(cur);
            int gy = yPos(cur);
            plansza[gx][gy].setIleOddechow(oddechyGrupy);
        }

        if (oddechyGrupy == 0) {
            restorePlansza(snapshot);
            zbiciaB = zbiciaB0;
            zbiciaC = zbiciaC0;
            return false;
        }

        String after = stringFormat();
        if (twoBackState != null && twoBackState.equals(after)) {
            restorePlansza(snapshot);
            zbiciaB = zbiciaB0;
            zbiciaC = zbiciaC0;
            return false;
        }

        pushHistory(after);
        return true;
    }

    /**
     * Zwraca łączną liczbę zbić (zdjętych pionków przeciwnika) wykonaną przez gracza.
     *
     * @param kolor 'B' albo 'C'
     * @return liczba zbić
     */
    public int getZbicia(char kolor) {
        if (kolor == 'B') {
            return zbiciaB;
        }
        if (kolor == 'C') {
            return zbiciaC;
        }
        return 0;
    }

    /**
     * Zwraca terytorium gracza (puste pola otoczone wyłącznie przez ten kolor).
     *
     * @param kolor 'B' albo 'C'
     * @return terytorium
     */
    public int getTerytorium(char kolor) {
        int[] t = policzTerytorium();
        if (kolor == 'B') {
            return t[0];
        }
        if (kolor == 'C') {
            return t[1];
        }
        return 0;
    }

    /**
     * Wynik liczony jako: {@code terytorium + zbicia}.
     *
     * @param kolor 'B' albo 'C'
     * @return wynik
     */
    public int getWynik(char kolor) {
        return getTerytorium(kolor) + getZbicia(kolor);
    }

    public void cleanPole(int x, int y){
        plansza[x][y] = null;
    }

    public boolean czyWolnePole(int x, int y){
        return plansza[x][y] == null;
    }

    public Pionek getPionekAt(int x, int y){
        return plansza[x][y];
    }

    public void obliczOddechyPublic(int x, int y){
        obliczOddechy(x, y);
    }

    /**
     * Zwraca liczbę oddechów (liberties) łańcucha zawierającego pole (x,y).
     *
     * <p>Metoda nie modyfikuje planszy.
     *
     * @param x współrzędna wiersza (0-based)
     * @param y współrzędna kolumny (0-based)
     * @return liczba oddechów łańcucha; 0 jeśli poza planszą lub brak pionka
     */
    public int sprawdzOddechy(int x, int y) {
        if (!inBounds(x, y)) {
            return 0;
        }
        if (plansza[x][y] == null) {
            return 0;
        }
        Set<Integer> group = lancuch(x, y);
        return oddechyLancuch(group);
    }

    /**
     * Wykrywa zbicia pionków przeciwnika po ruchu gracza {@code kolor}.
     *
     * <p>Ta metoda modyfikuje planszę: usuwa zbite łańcuchy przeciwnika oraz
     * aktualizuje pola {@link Pionek#setIleOddechow(int)} dla pozostałych.
     *
     * @param kolor kolor gracza, który właśnie wykonał ruch
     * @return liczba usuniętych pionków przeciwnika
     */
    public int wykonajZbiciaPoRuchu(char kolor) {
        // sprawdzamy pionki przeciwnika
        // tego uzywamy zeby nie liczyc kilka razy tych samych pionkow
        boolean[][] visited = new boolean[wiersze][kolumny];
        int removedTotal = 0;

        for(int w = 0; w < wiersze; w++) {
            for(int k = 0; k < kolumny; k++) {
                if(visited[w][k]) {
                    continue;
                }
                if(plansza[w][k] == null) {
                    continue;
                }
                // pomijamy wlasne pionki
                if(plansza[w][k].getKolor() == kolor) {
                    continue;
                }

                // ustalamy lancuch zeby nie liczyc kilka razy tych samych pionkow
                Set<Integer> group = lancuch(w, k);
                for(int cur : group) {
                    visited[xPos(cur)][yPos(cur)] = true;
                }

                //jezeli lancuch nie oddycha to zabijamy
                int oddechy = oddechyLancuch(group);
                if(oddechy == 0) {
                    removedTotal += usunLancuch(group);
                    continue;
                }

                // ustawiamy oddechy dla calego lancucha
                for(int cur : group) {
                    int gx = xPos(cur);
                    int gy = yPos(cur);
                    plansza[gx][gy].setIleOddechow(oddechy);
                }
            }
        }

        return removedTotal;
    }

    private int usunLancuch(Set<Integer> group) {
        int removed = 0;
        for(int cur : group) {
            int x = xPos(cur);
            int y = yPos(cur);
            plansza[x][y] = null;
            removed++;
        }

        return removed;
    }

    /**
     * Liczy terytorium metodą flood-fill po pustych polach.
     *
     * <p>Spójny obszar pustych pól zalicza się do koloru, jeśli dotyka wyłącznie tego koloru.
     * Jeśli dotyka obu kolorów, nie jest liczone.
     *
     * @return tablica: {@code [terytoriumB, terytoriumC]}
     */
    public int[] policzTerytorium() {
        boolean[][] visited = new boolean[wiersze][kolumny];
        int terrB = 0;
        int terrC = 0;

        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int sx = 0; sx < wiersze; sx++) {
            for (int sy = 0; sy < kolumny; sy++) {
                if (plansza[sx][sy] != null) {
                    continue;
                }
                if (visited[sx][sy]) {
                    continue;
                }

                Deque<Integer> q = new ArrayDeque<>();
                q.addLast(pos(sx, sy));
                visited[sx][sy] = true;

                int regionSize = 0;
                boolean touchesB = false;
                boolean touchesC = false;

                while (!q.isEmpty()) {
                    int cur = q.removeFirst();
                    int x = xPos(cur);
                    int y = yPos(cur);
                    regionSize++;

                    for (int[] d : dirs) {
                        int nx = x + d[0];
                        int ny = y + d[1];
                        if (!inBounds(nx, ny)) {
                            continue;
                        }

                        if (plansza[nx][ny] == null) {
                            if (!visited[nx][ny]) {
                                visited[nx][ny] = true;
                                q.addLast(pos(nx, ny));
                            }
                        } else {
                            char c = plansza[nx][ny].getKolor();
                            if (c == 'B') {
                                touchesB = true;
                            } else if (c == 'C') {
                                touchesC = true;
                            }
                        }
                    }
                }

                if (touchesB && !touchesC) {
                    terrB += regionSize;
                } else if (touchesC && !touchesB) {
                    terrC += regionSize;
                }
            }
        }

        return new int[]{terrB, terrC};
    }

    // sprawdza czy nie poza granicami planszy
    private boolean inBounds(int x, int y) {
        return x >= 0 && x < wiersze && y >= 0 && y < kolumny;
    }

    // pozycja obliczona jako pos, zeby latwiej przechowywac w setach
    private int pos(int x, int y) {
        return x * kolumny + y;
    }

    private int xPos(int id) {
        return id / kolumny;
    }

    private int yPos(int id) {
        return id % kolumny;
    }

    /**
     * Zwraca zbiór pól (jako id = x*kolumny+y) tworzących łańcuch (spójny obszar) pionków tego samego koloru.
     *
     * <p>Metoda nie modyfikuje planszy.
     *
     * @param startX współrzędna wiersza (0-based)
     * @param startY współrzędna kolumny (0-based)
     * @return zbiór pól łańcucha; pusty zbiór jeśli brak pionka
     */
    public Set<Integer> lancuch(int startX, int startY) {
        Pionek start = plansza[startX][startY];
        if (start == null) {
            return Set.of();
        }
        char kolor = start.getKolor();
        Set<Integer> visited = new HashSet<>();
        Deque<Integer> q = new ArrayDeque<>();

        int startId = pos(startX, startY);
        visited.add(startId);
        q.add(startId);

        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        //przechodzimy po pionkach i dodajemy do setu(visited), potem go uzywamy do liczenia oddechow
        while (!q.isEmpty()) {
            int cur = q.removeFirst();
            int x = xPos(cur);
            int y = yPos(cur);

            for (int[] d : dirs) {
                int nx = x + d[0];
                int ny = y + d[1];
                if (!inBounds(nx, ny)){
                    continue;
                }

                Pionek pn = plansza[nx][ny];
                if (pn == null){
                    continue;
                }

                if (pn.getKolor() != kolor){
                    continue;
                }

                int nid = pos(nx, ny);
                if (visited.add(nid)) {
                    q.addLast(nid);
                }
            }
        }

        return visited;
    }

    /**
     * Liczy liczbę oddechów (liberties) dla podanego łańcucha.
     *
     * <p>Metoda nie modyfikuje planszy.
     *
     * @param group zbiór pól tworzących łańcuch
     * @return liczba oddechów
     */
    public int oddechyLancuch(Set<Integer> group) {
        Set<Integer> liberties = new HashSet<>();
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int cur : group) {
            int x = xPos(cur);
            int y = yPos(cur);
            for (int[] d : dirs) {
                int nx = x + d[0];
                int ny = y + d[1];
                if (!inBounds(nx, ny)) {
                    continue;
                }

                if (plansza[nx][ny] == null) {
                    liberties.add(pos(nx, ny));
                }
            }
        }

        return liberties.size();
    }

    private void obliczOddechy(int x, int y) {
        if (!inBounds(x, y)) {
            return;
        }
        if (plansza[x][y] == null) {
            return;
        }

        Set<Integer> group = lancuch(x, y);
        int oddechyGrupy = oddechyLancuch(group);

        //ustawianie oddechow dla kazdego pionka w lancuchu
        for (int cur : group) {
            int gx = xPos(cur);
            int gy = yPos(cur);
            plansza[gx][gy].setIleOddechow(oddechyGrupy);
        }
    }

    private void pushHistory(String state) {
        history.add(state);
        twoBackState = lastState;
        lastState = state;
    }

    private Pionek[][] snapshotPlansza() {
        Pionek[][] snapshot = new Pionek[wiersze][kolumny];
        for (int w = 0; w < wiersze; w++) {
            for (int k = 0; k < kolumny; k++) {
                Pionek p = plansza[w][k];
                if (p == null) {
                    snapshot[w][k] = null;
                } else {
                    Pionek copy = new Pionek(p.getKolor(), p.getX(), p.getY());
                    copy.setIleOddechow(p.getIleOddechow());
                    snapshot[w][k] = copy;
                }
            }
        }
        return snapshot;
    }

    private void restorePlansza(Pionek[][] snapshot) {
        for (int w = 0; w < wiersze; w++) {
            for (int k = 0; k < kolumny; k++) {
                plansza[w][k] = snapshot[w][k];
            }
        }
    }
}




