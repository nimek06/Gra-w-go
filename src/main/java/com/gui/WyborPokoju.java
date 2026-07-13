package com.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import com.klient.WarcabyKlientManager;

public class WyborPokoju extends JPanel {
    private WarcabyKlientManager manager;

    private final Color BACKGROUND_COLOR = new Color(50, 50, 50);
    private final Color TEXT_COLOR = new Color(230, 230, 230);
    private final Color BUTTON_COLOR = new Color(70, 70, 70);

    private JLabel room1Label;
    private JLabel room2Label;
    private JLabel room3Label;

    public WyborPokoju(WarcabyKlientManager manager, String input) {
        this.manager = manager;
        
        String[] args = (input != null) ? input.split(" ") : new String[]{"0", "0", "0"};
        if(args.length < 3) { args = new String[]{"0", "0", "0"}; }

        setBackground(BACKGROUND_COLOR);
        setLayout(new GridBagLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        JLabel title = new JLabel("Wybierz pokój");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT_COLOR);
        title.setAlignmentX(CENTER_ALIGNMENT);
        title.setBorder(new EmptyBorder(0, 0, 30, 0));

        contentPanel.add(title);
        contentPanel.add(createRoomPanel("ROOM 1", "CONNECTROOM 1", args[0], 1));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        contentPanel.add(createRoomPanel("ROOM 2", "CONNECTROOM 2", args[1], 2));
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        contentPanel.add(createRoomPanel("ROOM 3", "CONNECTROOM 3", args[2], 3));

        add(contentPanel);
    }

    private JPanel createRoomPanel(String btnText, String command, String playersCount, int roomNum) {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 5));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(300, 100));

        JButton btn = createStyledButton(btnText, command);
        JLabel lbl = createStyledLabel("PLAYERS: " + playersCount + "/2");
        
        if (roomNum == 1) room1Label = lbl;
        else if (roomNum == 2) room2Label = lbl;
        else if (roomNum == 3) room3Label = lbl;

        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(btn);
        panel.add(lbl);
        return panel;
    }

    public void updatePlayers(String input) {
        if (input == null) return;
        String[] args = input.split(" ");
        if (args.length >= 3) {
            room1Label.setText("PLAYERS: " + args[0] + "/2");
            room2Label.setText("PLAYERS: " + args[1] + "/2");
            room3Label.setText("PLAYERS: " + args[2] + "/2");
            revalidate();
            repaint();
        }
    }

    private JButton createStyledButton(String text, String command) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(BUTTON_COLOR);
        btn.setForeground(TEXT_COLOR);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 100)),
                BorderFactory.createEmptyBorder(10, 40, 10, 40)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> manager.processAction(command));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT_COLOR);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }
}