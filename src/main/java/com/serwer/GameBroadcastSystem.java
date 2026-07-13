package com.serwer;

import java.util.HashMap;
import java.util.Map;

import com.komendygame.KomendaManager;
import com.kontrolagry.GameControler;

//to do broadcast system musi dostać komendę start od klienta przez handler -> broadcast utworzy gamecontroler z zasadami
//w argumentach, i wtedy juz reszta logiki uruchamiania pojdzie w gamecontrolerze -> budowanie planszy itd 
//ten system bedzie tylko jako oczy i uszy serwera i bedzie mówił do wszystkich i słuchał od wszystkich 
//naruszy swoją logikę tylko przy startowaniu bo zamiast komend juz ładnie sparsowanych przed komendaManager
//uzyje metody gamecontrolera do startu 
/**
 * System rozgłoszeniowy serwera.
 *
 * <p>Utrzymuje listę podłączonych klientów, rozsyła komunikaty oraz przekazuje
 * wejście z handlerów do {@link com.komendygame.KomendaManager}.
 */
public class GameBroadcastSystem implements BroadcastSystem{
    private GlobalBroadcastSystem globalBroadcastSystem;
    private volatile Map<Character, KlientHandler> gracze = new HashMap<>();
    GameControler gameControler;
    KomendaManager managerKomend;
    private boolean activeGame;
    private int n;
    private int id;
    /**
     * Tworzy system rozgłoszeniowy wraz z kontrolerem gry i managerem komend.
     */
    GameBroadcastSystem(int id,GlobalBroadcastSystem globalBroadcastSystem){
        this.globalBroadcastSystem=globalBroadcastSystem;    
        gameControler = new GameControler();
        managerKomend = new KomendaManager(gameControler,this);
        activeGame=false;
        this.id=id;
    }

    /**
     * Rejestruje klienta w systemie.
     *
     * @param handler handler klienta
     */
    @Override
    public synchronized void addKlient(KlientHandler klient){
        char kolor;
        if(!gracze.containsKey('C')){
            kolor = 'C';
        } else {
            kolor = 'B';
        }
        gracze.put(kolor,klient);
        gracze.get(kolor).sendMessageToKlient("KOLOR "+kolor);
        System.out.println("CLIENT "+klient.getKlientId()+" CONNECTED TO BROADCAST: "+id);
        if(activeGame){
            sendToOne(kolor, "START GRY, Plansza: "+n+"x"+n);
            sendToOne(kolor, "BOARD"+" "+gameControler.getTura()+" "+gameControler.getBoard());
            sendToOne(kolor, "INFO Tura gracza: "+gameControler.czyjaTura());
        }
    }


    /**
     * Wysyła komunikat do obu graczy.
     *
     * @param message komunikat
     */
    public synchronized void sendToAll(String message){
        if(gracze.containsKey('C')){
            gracze.get('C').sendMessageToKlient(message);
        }
        if(gracze.containsKey('B')){
            gracze.get('B').sendMessageToKlient(message);
        }
    }

    /**
     * Wysyła komunikat do przeciwnika danego koloru.
     *
     * @param kolor kolor nadawcy
     * @param message komunikat
     */
    public synchronized void sendToOther(char kolor, String message){ 
        if(kolor == 'C'){
            if(gracze.containsKey('B')){
                gracze.get('B').sendMessageToKlient(message);
            }
        } else {
            if(gracze.containsKey('C')){
                gracze.get('C').sendMessageToKlient(message);
            }
        }
    } 
    

    /**
     * Wysyła komunikat do wskazanego gracza.
     *
     * @param kolor kolor odbiorcy
     * @param message komunikat
     */
    public synchronized void sendToOne(char kolor, String message){
        if(gracze.containsKey(kolor)){
            gracze.get(kolor).sendMessageToKlient(message);
        }
    }
    /**
     * Odbiera wejście z handlera i przekazuje je do przetworzenia managerowi komend.
     *
     * @param kolor kolor gracza wysyłającego
     * @param input tekst wejściowy
     */
    @Override
    public synchronized void receiveMessage(int idKlienta, String input){
        if(input.startsWith("SQUIT")){
            gracze.remove(getPlayerColor(idKlienta));
            System.out.println("DISCONNECTED Klient ID: "+idKlienta+" FROM BROADCAST "+this.id);
            globalBroadcastSystem.receiveMessage(idKlienta, "SQUIT");
        } else {
            managerKomend.processKomenda(idKlienta, input, getPlayerColor(idKlienta));
        }
    }

    /**
     * Zwraca liczbę aktualnie podłączonych graczy.
     *
     * @return liczba graczy
     */
    public int liczbaGraczy(){
        return gracze.size();
    }
    
    public void playGame(int n){
        this.n=n;
        activeGame = true;
    }

    public void stopGame(){
        activeGame=false;
    }

    private char getPlayerColor(int id){
        if(gracze.containsKey('C')){
            if(gracze.get('C').getKlientId()==id){
                return 'C';
            } else {
                return 'B';
            }
        } else {
            return 'B';
        }
    }

    public int getID(){
        return this.id;
    }

    public synchronized void sendToGlobal(int idKlienta, String message){
        globalBroadcastSystem.receiveMessage(idKlienta, message);
    }
    public KlientHandler getKlient(int idKLienta){
        return gracze.get(getPlayerColor(idKLienta));
    }
    public void removeKlient(int idKlienta){
        gracze.remove(getPlayerColor(idKlienta));
    }
}
