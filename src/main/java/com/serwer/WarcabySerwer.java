package com.serwer;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import com.database.SpringHolder;





/**
 * Serwer gry: akceptuje połączenia i tworzy handlery dla dwóch graczy.
 */
public class WarcabySerwer {
    private static final int PORT = 11311;
    
    //private static List<KlientHandler> listaKlientow = new ArrayList<KlientHandler>();
    
    /**
     * Uruchamia serwer i oczekuje na połączenia.
     *
     * @param args argumenty programu (nieużywane)
     */
    private static int n;
    private static List<KlientHandler> listaKlient;

    public static void main(String args[]){
        try {
            SpringHolder.init(args);
        } catch (Exception e) {
            System.err.println("Nie udalo sie uruchomic Spring/DB. Historia partii zostanie tylko w pamieci.");
            e.printStackTrace();
        }

        listaKlient = new ArrayList<>();

        BroadcastSystem broadcastSystem = new GlobalBroadcastSystem();
        n = 0;
        

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Serwer wystartował na porcie: "+PORT+"\n");
            while (true) {
                
                Socket clientSocket = serverSocket.accept();

                listaKlient.add(new KlientHandler(n, clientSocket, broadcastSystem));
                listaKlient.getLast().start();
                broadcastSystem.addKlient(listaKlient.getLast());
                n++;
                    
            }
            
        } catch (Exception e){
            e.printStackTrace();
        } 
        

    }

}
