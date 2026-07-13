package com.klient;

import javax.swing.*;
import com.gui.BoardPanel;
import com.gui.GameGUI;
import com.gui.MenuGry;
import com.gui.WarcabyMenu;
import com.gui.WyborPokoju;

/**
 * Manager klienta (po stronie GUI).
 *
 * <p>Odpowiada za:
 * <ul>
 *   <li>przetwarzanie komunikatów od serwera,</li>
 *   <li>utrzymywanie historii stanów planszy otrzymanych z serwera,</li>
 *   <li>inicjalizację i przełączanie ekranów GUI (menu / gra),</li>
 *   <li>wysyłanie akcji użytkownika do serwera.</li>
 * </ul>
 */
public class WarcabyKlientManager {
    private WarcabyKlient klient;
    private BoardPanel panel;
    private WarcabyMenu mpanel;
    private MenuGry menuGryPanel;
    private GameGUI gamePanel;
    private WyborPokoju wyborPokojuPanel;
    private char kolor;
    private int tura;
    private int turapom;
    private JFrame mainFrame; 
    private boolean dbAnalysisMode;

    /**
     * Tworzy managera klienta i pokazuje tymczasowe okno "łączenie z serwerem".
     *
     * @param klient klient sieciowy, przez którego wysyłane są komendy
     */
    WarcabyKlientManager(WarcabyKlient klient){
        this.klient=klient;
        tura=0;
        turapom=0;
        dbAnalysisMode = false;

        SwingUtilities.invokeLater(() -> {
            mainFrame = new JFrame("GoGame");
            mainFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            mainFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                    System.out.println("Zamykanie aplikacji...");
                    if (klient != null) {
                        klient.sendCommand("SQUIT"); 
                        klient.disconnect(); 
                    }
                    System.exit(0);
                }
            });
            mainFrame.setSize(400, 400);
            mainFrame.setLocationRelativeTo(null);
            mainFrame.add(new JLabel("Łączenie z serwerem...", SwingConstants.CENTER));
            mainFrame.setVisible(true);
        });
    }

    /**
     * Przekazuje komunikat z serwera do obsługi w EDT (Event Dispatch Thread).
     *
     * @param message komunikat otrzymany od serwera
     */
    public synchronized void processCommand(String message){
        SwingUtilities.invokeLater(() -> {
            proccesComm(message);
        });
    }   

    private synchronized void proccesComm(String message) {
        if (message == null || message.isEmpty()) {return;}

        String[] parts = message.split(" ", 2);
        String command = parts[0];
        String data = parts.length > 1 ? parts[1] : "";

        switch (command) {
            case "ROOM" -> handleRoomChoosing(data);
            case "ROOMU" -> handleRoomChoosingPlayerUpdate(data);
            case "BOARD" -> handleBoardUpdate(data);
            case "BOARDU"-> handleBoardChange(data);
            case "DBLIST"-> handleDbList(data);
            case "KOLOR" -> handleColorSetup(message); 
            case "START" -> handleGameStart(message);
            case "CZAT"  -> gamePanel.receiveMessage(data);
            case "INFO"  -> gamePanel.receiveMessage(data);
            case "PKT"   -> gamePanel.refreshPoints(data);
            case "PREV"  -> navigateHistory(-1);
            case "NEXT"  -> navigateHistory(1);
            case "WIN"   -> showEndGameDialog(true);
            case "LOSE"  -> showEndGameDialog(false);
            case "ENDE"  -> handleEnde(data);
            case "CONNECTED" -> {
                dbAnalysisMode = false;
                initializeGUI();
            }
            case "FULL"  -> handleFullSerwer();
            case "WARN" -> handleWarning(data);
            case "BOTCONNECT" -> handleBotConnect(data);
            case "CONNECTED_DB" -> handleDataBaseConnect(data);
            default      -> System.out.println("Nieznana komenda: " + command);
        }
    }

    public boolean isDbAnalysisMode() {
        return dbAnalysisMode;
    }



    private void handleBoardUpdate(String boardData) {
        String[] parts = boardData.split(" ", 2);
        tura = Integer.parseInt(parts[0]);
        turapom = tura;
        panel.setBoard(parts[1]);
        panel.repaint();
    }
    private void handleBoardChange(String boardData){
        panel.setBoard(boardData);
        panel.repaint();
    }

    private void handleColorSetup(String rawMessage) {
        kolor = rawMessage.charAt(rawMessage.length() - 1);
        initializeColorGUI();
    }

    private void handleGameStart(String rawMessage) {
        try {
            int n = Integer.parseInt(rawMessage.split("x")[1]);
            initializeGameGUI(n);
        } catch (Exception e) {
            System.err.println("Błąd formatu START: " + rawMessage);
        }
    }

    private void navigateHistory(int direction) {
        turapom += direction;
        turapom = Math.max(0, Math.min(turapom, tura));
        processAction("PREVB "+turapom);
    }

    private void showEndGameDialog(boolean won) {
        String title = "Koniec Gry";
        String msg = won ? "Gratulacje, WYGRAŁEŚ!!!" : "PRZEGRANA, powodzenia następnym razem.";
        JOptionPane.showMessageDialog(mainFrame, msg, title, JOptionPane.INFORMATION_MESSAGE);
        //sprzątanie
        tura=-1;
        turapom=0;
        processAction("GAMEQUIT");
        initializeGUI();
    }

    public synchronized void processAction(String message){
        klient.sendCommand(message);
    }
    private void initializeGUI(){
        mainFrame.getContentPane().removeAll();
        mainFrame.setSize(500,500);

        menuGryPanel = new MenuGry(this);
        mainFrame.add(menuGryPanel);
        mainFrame.setTitle("Menu Gry w Go");
        
        mainFrame.repaint();
        mainFrame.revalidate();
    }   

    private void initializeColorGUI(){
        mainFrame.getContentPane().removeAll();
        mainFrame.setSize(400,400);
        if (kolor == 'C') {
            mpanel = new WarcabyMenu(this); 
            mainFrame.add(mpanel);
            mainFrame.setTitle("GoGame - Jesteś Czarny");
        } else {
            JLabel label = new JLabel("Jesteś Biały. Oczekiwanie na wybór planszy przez Czarnego...", SwingConstants.CENTER);
            mainFrame.add(label);
            mainFrame.setTitle("GoGame - Jesteś Biały");
        }
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private void initializeGameGUI(int n){
        System.out.println("Start gry: " + n + "x" + n);
        mainFrame.getContentPane().removeAll();

        mainFrame.setSize(650,422);
        gamePanel = new GameGUI(n, this);

        this.panel = gamePanel.getBoardPanel();
        mainFrame.add(gamePanel);
        
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    private void handleEnde(String mes){
        String[] pkt = mes.split("x");
        int response = JOptionPane.showConfirmDialog(mainFrame,"Czy na pewno chcesz zakończyć grę?\nPunkty czarny: "+pkt[0]+" Punkty biały: "+pkt[1],"Koniec gry?", JOptionPane.YES_NO_OPTION );
        if(response==JOptionPane.YES_OPTION){
            processAction("ENDE T");
        } else {
            processAction("ENDE N");
        }
    }

    private void handleFullSerwer(){
        JOptionPane.showMessageDialog(mainFrame, "Serwer jest pełny", "Wiadomość", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleWarning(String mes){
        JOptionPane.showMessageDialog(mainFrame, mes, "WARNING", JOptionPane.ERROR_MESSAGE);
    }

    private void handleBotConnect(String data){
        JOptionPane.showMessageDialog(mainFrame, "Dołączono do pokoju z botem", "Wiadomość", JOptionPane.INFORMATION_MESSAGE);

    }

    private void handleRoomChoosing(String data){
        mainFrame.getContentPane().removeAll();
        mainFrame.setSize(500,500);

        wyborPokojuPanel = new WyborPokoju(this,data);
        mainFrame.add(wyborPokojuPanel);

        mainFrame.repaint();
        mainFrame.revalidate();
        
    }
    public void handleRoomChoosingPlayerUpdate(String data){
        wyborPokojuPanel.updatePlayers(data);
    }

    public void handleDataBaseConnect(String data){
        dbAnalysisMode = true;
        JOptionPane.showMessageDialog(mainFrame, "Tryb analizy gier (baza danych)", "Wiadomość",
                JOptionPane.INFORMATION_MESSAGE);
        processAction("DBLIST");
    }

    private void handleDbList(String data) {
        if (data == null || data.isBlank()) {
            JOptionPane.showMessageDialog(mainFrame, "Brak zapisanych gier w bazie.", "Wiadomość",
                    JOptionPane.INFORMATION_MESSAGE);
            processAction("RECONNECT");
            return;
        }

        String[] entries = data.split(";");
        String[] options = new String[entries.length];
        for (int i = 0; i < entries.length; i++) {
            options[i] = entries[i].replace('|', ' ');
        }

        Object selected = JOptionPane.showInputDialog(mainFrame, "Wybierz grę do odtworzenia:\n(id data size lastTurn)",
                "Lista gier", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (selected == null) {
            processAction("RECONNECT");
            return;
        }

        String chosen = String.valueOf(selected).trim();
        if (chosen.isEmpty()) {
            return;
        }

        String idStr = chosen.split(" ", 2)[0];
        processAction("DBLOAD " + idStr);
    }
}

