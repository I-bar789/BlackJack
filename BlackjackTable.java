import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class BlackjackTable extends JFrame {
    private JPanel tablePanel, playerPanel, dealerPanel, buttonPanel;
    private JButton hitButton, standButton, restartButton;
    private JLabel statusLabel;
    private ArrayList<String> deck;
    private ArrayList<String> playerHand, dealerHand;
    private Random rand = new Random();
    private boolean gameOver;

    public BlackjackTable() {
        setTitle("Blackjack");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Table background (green felt)
        tablePanel = new JPanel(new GridLayout(2, 1));
        tablePanel.setBackground(new Color(0, 100, 0)); // dark green

        // Dealer and Player panels
        dealerPanel = new JPanel();
        dealerPanel.setOpaque(false);
        playerPanel = new JPanel();
        playerPanel.setOpaque(false);

        tablePanel.add(dealerPanel);
        tablePanel.add(playerPanel);

        add(tablePanel, BorderLayout.CENTER);

        // Buttons
        buttonPanel = new JPanel();
        hitButton = new JButton("Hit");
        standButton = new JButton("Stand");
        restartButton = new JButton("Restart");
        buttonPanel.add(hitButton);
        buttonPanel.add(standButton);
        buttonPanel.add(restartButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Status label
        statusLabel = new JLabel("Welcome to Blackjack!", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Serif", Font.BOLD, 18));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(new Color(0, 80, 0));
        add(statusLabel, BorderLayout.NORTH);

        // Button actions
        hitButton.addActionListener(e -> hit());
        standButton.addActionListener(e -> stand());
        restartButton.addActionListener(e -> startGame());

        startGame();
    }

    private void startGame() {
        // Build new deck
        deck = new ArrayList<>();
        String[] suits = {"hearts", "diamonds", "clubs", "spades"};
        String[] ranks = {"2","3","4","5","6","7","8","9","10","jack","queen","king","ace"};
        for (String s : suits) {
            for (String r : ranks) {
                deck.add(r + "_of_" + s);
            }
        }
        Collections.shuffle(deck);

        // Deal hands
        playerHand = new ArrayList<>();
        dealerHand = new ArrayList<>();
        playerHand.add(drawCard());
        playerHand.add(drawCard());
        dealerHand.add(drawCard());
        dealerHand.add(drawCard());

        gameOver = false;
        updateDisplay();
    }

    private void hit() {
        if (gameOver) return;
        playerHand.add(drawCard());
        if (handValue(playerHand) > 21) {
            statusLabel.setText("You bust! Dealer wins.");
            gameOver = true;
        }
        updateDisplay();
    }

    private void stand() {
        if (gameOver) return;
        while (handValue(dealerHand) < 17) {
            dealerHand.add(drawCard());
        }
        int playerVal = handValue(playerHand);
        int dealerVal = handValue(dealerHand);

        if (dealerVal > 21) statusLabel.setText("Dealer busts! You win!");
        else if (dealerVal > playerVal) statusLabel.setText("Dealer wins.");
        else if (dealerVal < playerVal) statusLabel.setText("You win!");
        else statusLabel.setText("It's a tie!");

        gameOver = true;
        updateDisplay();
    }

    private String drawCard() {
        return deck.remove(rand.nextInt(deck.size()));
    }

    private int handValue(ArrayList<String> hand) {
        int value = 0;
        int aces = 0;
        for (String card : hand) {
            if (card.startsWith("jack") || card.startsWith("queen") || card.startsWith("king")) {
                value += 10;
            } else if (card.startsWith("ace")) {
                value += 11;
                aces++;
            } else {
                value += Integer.parseInt(card.split("_")[0]);
            }
        }
        while (value > 21 && aces > 0) {
            value -= 10;
            aces--;
        }
        return value;
    }

    private void updateDisplay() {
        dealerPanel.removeAll();
        playerPanel.removeAll();

        for (String c : dealerHand) {
            dealerPanel.add(loadCard(c));
        }
        for (String c : playerHand) {
            playerPanel.add(loadCard(c));
        }

        dealerPanel.revalidate();
        dealerPanel.repaint();
        playerPanel.revalidate();
        playerPanel.repaint();

        if (!gameOver) {
            statusLabel.setText("Your total: " + handValue(playerHand) +
                                " | Dealer shows " + handValue(dealerHand));
        }
    }

    private JLabel loadCard(String name) {
        try {
            ImageIcon icon = new ImageIcon("PlayingCards/" + name + ".png");
            Image img = icon.getImage().getScaledInstance(80, 120, Image.SCALE_SMOOTH);
            return new JLabel(new ImageIcon(img));
        } catch (Exception e) {
            return new JLabel("[missing " + name + "]");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BlackjackTable().setVisible(true);
        });
    }
}
