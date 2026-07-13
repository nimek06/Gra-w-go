package com.serwer;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Wątek obsługujący pojedynczego klienta.
 *
 * <p>Odczytuje linie z gniazda i przekazuje je do {@link GameBroadcastSystem}.
 */
public class KlientHandler extends Thread{
    private char kolor='o';
    private int id;
    //private Socket socket; 
    private PrintWriter out;
    private BufferedReader in;
    private BroadcastSystem broadcastSystem;
    private boolean inGame;
    /**
     * Tworzy handler klienta.
     *
     * @param kolor kolor przypisany klientowi
     * @param socket gniazdo połączenia
     * @param broadcastSystem system rozgłoszeniowy serwera
     */
    public KlientHandler(int id,Socket socket, BroadcastSystem broadcastSystem){
        this.id = id;
        this.kolor='o';
        this.broadcastSystem=broadcastSystem;

        try{
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (Exception e){
            e.printStackTrace();
        }
    }
    @Override
    /**
     * Pętla odczytu danych z połączenia klienta.
     */
    public void run(){
        String input;
        try{
            while ((input=in.readLine())!=null){
                broadcastSystem.receiveMessage(id,input);
            }
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * Wysyła pojedynczy komunikat tekstowy do klienta.
     *
     * @param message komunikat
     */
    public void sendMessageToKlient(String message){
        out.println(message);
    }

    /**
     * Zwraca kolor przypisany klientowi.
     *
     * @return kolor
     */
    public char getKolor(){
        return kolor;
    }
    public void setKolor(char kolor){
        System.out.println("w tym momencie kurwa");
        this.kolor=kolor;
    }
    public int getKlientId(){
        return id;
    }
    public void setBroadcast(BroadcastSystem broadcastSystem){
        this.broadcastSystem=broadcastSystem;
    }

    public void playGame(){
        inGame = true;
    }
    public void quitGame(){
        inGame = false;
    }
    public boolean isInGame(){
        return inGame;
    }
}
