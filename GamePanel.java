/**
 * GamePanel.java
 * This class is the core of the game logic:
 * - Maintains the list of birds, score, timer, and win/loss state
 * - Handles mouse events
 * - Runs the game loop via a Swing Timer
 * - Renders all visual elements (birds, score, timer, messages)
 * - Manages resetting and retrying the game
 */

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class GamePanel extends JPanel implements ActionListener, MouseListener, MouseMotionListener {
    private Timer gameTimer;
    private ArrayList<Bird> birds;
    private int mouseX = 0, mouseY = 0;
    private int score = 0;
    private int timeLeft = 60;
    private boolean gameOver = false;
    private boolean gameWon = false;
    private JButton retryButton;
    private static final int MAX_BIRDS = 10;
    private static final int FLOCKING_COUNT = 5;

    public GamePanel() {
        setBackground(Color.CYAN);
        setFocusable(true);
        setLayout(null);
        addMouseListener(this);
        addMouseMotionListener(this);

        retryButton = new JButton("Retry");
        retryButton.setBounds(340, 320, 120, 40);
        retryButton.setVisible(false);
        retryButton.addActionListener(e -> resetGame());
        add(retryButton);

        birds = new ArrayList<>();
        spawnBirds();
    }

    private void spawnBirds() {
        birds.clear();
        for (int i = 0; i < MAX_BIRDS; i++) {
            birds.add(new Bird(Math.random() * 700 + 50, Math.random() * 400 + 50, i < FLOCKING_COUNT));
        }
    }

    // Initializes birds and starts game loop
    public void start() {
        // main game loop (runs every 16 ms ~ 60 FPS)
        gameTimer = new Timer(1000 / 60, this);
        gameTimer.start();

        new javax.swing.Timer(1000, e -> {
            if (!gameOver) {
                timeLeft--;
                if (timeLeft <= 0) {
                    endGame(score >= 15);
                }
            }
        }).start();
    }

    private void endGame(boolean won) {
        gameOver = true;
        gameWon = won;
        birds.clear();
        retryButton.setVisible(true);
        repaint();
    }

    // Resets game state
    private void resetGame() {
        score = 0;
        timeLeft = 60;
        gameOver = false;
        gameWon = false;
        retryButton.setVisible(false);
        spawnBirds();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            // Update all birds' positions and velocities
            for (Bird b : birds) {
                b.update(mouseX, mouseY, birds);
            }

            // Make sure there are always birds in the game
            while (birds.size() < MAX_BIRDS) {
                birds.add(new Bird(Math.random() * 700 + 50, Math.random() * 400 + 50, birds.size() < FLOCKING_COUNT));
            }
        }
        repaint();
    }

    @Override
    // Paints the game state
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (Bird b : birds) {
            b.draw(g);
        }

        g.setColor(Color.RED);
        g.drawLine(mouseX - 10, mouseY, mouseX + 10, mouseY);
        g.drawLine(mouseX, mouseY - 10, mouseX, mouseY + 10);

        g.setColor(Color.BLACK);
        g.drawString("Score: " + score, 10, 20);
        g.drawString("Time Left: " + timeLeft + "s", 10, 40);

        if (gameOver) {
            String message = gameWon ? "YOU WIN!" : "GAME OVER!";
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.drawString(message, getWidth() / 2 - 100, getHeight() / 2);
        }
    }

    @Override
    // checks for bird hits and updates score
    public void mouseClicked(MouseEvent e) {
        if (!gameOver) {
            for (int i = 0; i < birds.size(); i++) {
                Bird b = birds.get(i);
                if (b.contains(e.getX(), e.getY())) {
                    birds.remove(i);
                    score++;
                    if (score >= 15) {
                        endGame(true);
                    }
                    break;
                }
            }
        }
    }

    @Override
    // Tracks current mouse coordinates for fleeing and targeting
    public void mouseMoved(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }
    // Unused mouse event methods
    public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
    public void mouseDragged(MouseEvent e) {}
}
