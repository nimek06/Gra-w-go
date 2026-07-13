package com.klient;

import java.util.Scanner;

/**
 * Punkt wejścia aplikacji klienckiej.
 *
 * <p>Tworzy klienta sieciowego oraz {@link WarcabyKlientManager}, a następnie:
 * <ul>
 *   <li>łączy się z serwerem,</li>
 *   <li>przekazuje wpisywane komendy do serwera,</li>
 *   <li>deleguje odebrane wiadomości do managera GUI.</li>
 * </ul>
 */
public class WarcabyKlientMain implements WarcabyKlient.MessageListener {
    private WarcabyKlient client;
    private WarcabyKlientManager managerG;

    /**
     * Inicjalizuje klienta i managera GUI.
     */
    public WarcabyKlientMain() {
        // Tworzymy klienta i przekazujemy 'this' jako listener
        this.client = new WarcabyKlient(this);
        this.managerG = new WarcabyKlientManager(client);
    }

    /**
     * Uruchamia pętlę klienta: łączy się z serwerem i czyta komendy z konsoli.
     */
    public void start() {
        // Łączymy się z serwerem
        if (!client.connectToServer()) {
            System.out.println("Nie udało się połączyć z serwerem");
            return;
        }

        // Czytamy komendy od użytkownika
        Scanner scanner = new Scanner(System.in);
        System.out.println("Połączono z serwerem. Wpisz komendy (quit aby wyjść):");
        
    while (true) {
        System.out.print("> ");
        String input = scanner.nextLine();
        
        if (input.equalsIgnoreCase("quit")) {
            break;
        }
        
        // Wysyłamy komendę do serwera
        client.sendCommand(input);
    }

    scanner.close();
    client.disconnect();
    }

    /**
     * Obsługuje komunikaty z serwera.
     *
     * @param message komunikat z serwera
     */
    @Override
    public void onMessageReceived(String message) {
        // Tu obsługujemy wiadomości otrzymane od serwera
        managerG.processCommand(message);
        System.out.println("[Serwer]: " + message);
        //System.out.print("> ");
    }

    /**
     * Uruchamia aplikację kliencką.
     *
     * @param args argumenty programu (nieużywane)
     */
    public static void main(String[] args) {
        WarcabyKlientMain clientApp = new WarcabyKlientMain();
        clientApp.start();
    }
}
