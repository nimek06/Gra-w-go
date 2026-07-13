package com.serwer;

import com.komendybot.BotKomendaManager;
import com.kontrolagry.Board;
import com.kontrolagry.GameControler;
import com.kontrolagry.GoBot;

public class BotBroadcastSystem implements BroadcastSystem{

    private KlientHandler klient=null;
    private GoBot goBot;
    private GameControler gameControler;
    private BotKomendaManager komendaManager;
    private GlobalBroadcastSystem globalBroadcastSystem;
    private int id;
    private boolean activeGame=false;
    private int n=0;


    public BotBroadcastSystem(int id,GlobalBroadcastSystem globalBroadcastSystem){
        this.gameControler = new GameControler();
        this.goBot = new GoBot(1,this,this.gameControler);
        this.globalBroadcastSystem = globalBroadcastSystem;
        this.id = id;
        komendaManager = new BotKomendaManager(this, gameControler);
        
    }

    @Override
    public void addKlient(KlientHandler klient){
        this.klient=klient;
        klient.sendMessageToKlient("BOTCONNECT");
        klient.sendMessageToKlient("KOLOR C");
        klient.setKolor('C');

    }
    
    @Override
    public void receiveMessage(int idKlienta, String input){
        if(input.startsWith("SQUIT")){
            klient=null;
            System.out.println("DISCONNECTED Klient ID: "+idKlienta+" FROM BOTBROADCAST "+this.id);
            globalBroadcastSystem.receiveMessage(idKlienta, "SQUIT");
        } else {
            if(idKlienta>=0){
                komendaManager.processCommand(idKlienta, klient.getKolor(), input);
            } else {
                komendaManager.processCommand(idKlienta, getBotKolor(klient.getKolor()), input);
            }   
            
        }
    }

    public void sendToClient(String message){
        klient.sendMessageToKlient(message);
    }

    public void sendToBot(String message){

        if (klient == null) {
            return;
        }
        if (!activeGame) {
            return;
        }

        char botKolor = getBotKolor(klient.getKolor());
        if (gameControler.czyjaTura() != botKolor) {
            return;
        }

        if ("PAS".equalsIgnoreCase(message)) {
            int[] captureMove = findBestCaptureMove(botKolor);
            if (captureMove != null) {
                int x1 = captureMove[0] + 1;
                int y1 = captureMove[1] + 1;
                if (gameControler.wykonajRuch(botKolor, x1, y1)) {
                    sendToClient("BOARD " + gameControler.getTura() + " " + gameControler.getBoard());
                    sendToClient("PKT " + gameControler.getZbicia('C') + "x" + gameControler.getZbicia('B'));
                    sendToClient("INFO Bot wykonal zbicie, " + x1 + " " + y1);
                    sendToClient("INFO Tura gracza: " + gameControler.czyjaTura());
                } else {
                    sendToClient("INFO Bot nie mogl wykonac ruchu");
                }
                return;
            }

            if (gameControler.graczPasuje(botKolor)) {
                int pktC = gameControler.getWynik('C');
                int pktB = gameControler.getWynik('B');
                sendToClient("ENDE " + pktC + "x" + pktB);
            } else {
                sendToClient("INFO Bot rezygnuje z ruchu");
                sendToClient("INFO Tura gracza: " + gameControler.czyjaTura());
            }
            return;
        }

        GoBot.Move move = goBot.chooseMove(botKolor);
        if (move.pass) {
            if (gameControler.graczPasuje(botKolor)) {
                int pktC = gameControler.getWynik('C');
                int pktB = gameControler.getWynik('B');
                sendToClient("ENDE " + pktC + "x" + pktB);
            } else {
                sendToClient("INFO Bot rezygnuje z ruchu");
                sendToClient("INFO Tura gracza: " + gameControler.czyjaTura());
            }
            return;
        }

        int x1 = move.x + 1;
        int y1 = move.y + 1;

        if (gameControler.wykonajRuch(botKolor, x1, y1)) {
            sendToClient("BOARD " + gameControler.getTura() + " " + gameControler.getBoard());
            sendToClient("PKT " + gameControler.getZbicia('C') + "x" + gameControler.getZbicia('B'));
            sendToClient("INFO Bot wykonal ruch, " + x1 + " " + y1);
            sendToClient("INFO Tura gracza: " + gameControler.czyjaTura());
        } else {
            sendToClient("INFO Bot nie mogl wykonac ruchu");
        }
    }

    private int[] findBestCaptureMove(char botKolor) {
        Board board = gameControler.getBoardModel();
        if (board == null) {
            return null;
        }

        int bestDelta = 0;
        int bestX = -1;
        int bestY = -1;

        int rows = board.getWiersze();
        int cols = board.getKolumny();

        for (int x = 0; x < rows; x++) {
            for (int y = 0; y < cols; y++) {
                Board tmp = board.copy();
                int before = tmp.getZbicia(botKolor);
                if (!tmp.applyMove(botKolor, x, y)) {
                    continue;
                }
                int after = tmp.getZbicia(botKolor);
                int delta = after - before;
                if (delta > bestDelta) {
                    bestDelta = delta;
                    bestX = x;
                    bestY = y;
                }
            }
        }

        if (bestDelta <= 0) {
            return null;
        }
        return new int[] { bestX, bestY, bestDelta };
    }
    public boolean zajetyBotPokoj(){
        return klient == null;
    }

    private char getBotKolor(char kolorKlienta){
        if(kolorKlienta=='C'){
            return 'B';
        } else {
            return 'C';
        }
    }

    public void playGame(int n){
        this.n=n;
        activeGame=true;
    }
    public void stopGame(){
        activeGame=false;
    }

    public KlientHandler getKlient(){
        return klient;
    }

    public void sendToGlobal(int idKlienta, String message){
        globalBroadcastSystem.receiveMessage(idKlienta, message);
    }

    public int getID(){
        return id;
    }
    public void removeKlient(){
        klient=null;
    }
}
