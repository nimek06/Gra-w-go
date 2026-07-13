// com.klient.GameClient.java
package com.klient;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Klient sieciowy łączący się z serwerem i przekazujący wiadomości do listenera.
 */
public class WarcabyKlient {
    private static final String HOST = "localhost";
    private static final int PORT = 11311;
    
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private char playerColor;
    private MessageListener messageListener;

    /**
     * Tworzy klienta i ustawia listener odbieranych wiadomości.
     *
     * @param listener obiekt odbierający wiadomości z serwera
     */
    public WarcabyKlient(MessageListener listener) {
        this.messageListener = listener;
    }

    /**
     * Nawiązuje połączenie z serwerem i uruchamia wątek nasłuchujący.
     *
     * @return {@code true} jeśli połączenie zostało zestawione; w przeciwnym razie {@code false}
     */
    public boolean connectToServer() {
        try {
            socket = new Socket(HOST, PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            // Wątek nasłuchujący wiadomości od serwera
            new Thread(new Runnable() {
                @Override
                public void run() {
                    listenForMessages();
                }
            }).start();
            
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void listenForMessages() {
        try {
            String message;
            while (!socket.isClosed() && (message = in.readLine()) != null) {
                if (messageListener != null) {
                    messageListener.onMessageReceived(message);
                }
            }
        } catch (java.net.SocketException e) {
            System.out.println("Połączenie z serwerem zakończone");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Wysyła komendę tekstową do serwera.
     *
     * @param command komenda do wysłania
     */
    public void sendCommand(String command) {
        if (out != null) {
            out.println(command);
        }
    }

    /**
     * Zamyka połączenie z serwerem.
     */
    public void disconnect() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FunctionalInterface
    /**
     * Listener asynchronicznych wiadomości otrzymywanych z serwera.
     */
    public interface MessageListener {
        /**
         * Wywoływane po odebraniu komunikatu tekstowego.
         *
         * @param message komunikat z serwera
         */
        void onMessageReceived(String message);
    }
}