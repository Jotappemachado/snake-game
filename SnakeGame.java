// Author: João Pedro Machado 
// Github: https://github.com/Jotappemachado
// Linkedin: https://www.linkedin.com/in/jotape-machado/

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SnakeGame extends JFrame {

    public SnakeGame() {
        setTitle("Snake Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(new GamePanel());
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SnakeGame::new);
    }
}

class GamePanel extends JPanel implements ActionListener, KeyListener {

    private final int TILE_SIZE = 25;
    private final int GRID_WIDTH = 20;
    private final int GRID_HEIGHT = 20;
    private final int SCREEN_WIDTH = GRID_WIDTH * TILE_SIZE;
    private final int SCREEN_HEIGHT = GRID_HEIGHT * TILE_SIZE;

    private java.util.List<Point> snake;
    private Point food;
    private char direction;
    private boolean running;
    private boolean gameOver;
    private boolean startScreen;
    private javax.swing.Timer timer;
    private int score;

    private JButton upButton, downButton, leftButton, rightButton, restartButton;

    public GamePanel() {
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT + 90)); // Altura extra para os botões
        setBackground(new Color(30, 30, 30));
        setFocusable(true);
        requestFocusInWindow(); // Foco no teclado
        addKeyListener(this);
        setLayout(null);

        initButtons();
        startScreen = true;
        initGame();
    }

    private void initButtons() {
        upButton = createButton("↑");
        downButton = createButton("↓");
        leftButton = createButton("←");
        rightButton = createButton("→");
        restartButton = createButton("Reiniciar");

        int centerX = SCREEN_WIDTH / 2;

        upButton.setBounds(centerX - 25, SCREEN_HEIGHT + 5, 50, 30);
        downButton.setBounds(centerX - 25, SCREEN_HEIGHT + 45, 50, 30);
        leftButton.setBounds(centerX - 75, SCREEN_HEIGHT + 45, 50, 30);
        rightButton.setBounds(centerX + 25, SCREEN_HEIGHT + 45, 50, 30);
        restartButton.setBounds(SCREEN_WIDTH - 110, SCREEN_HEIGHT + 25, 100, 35);

        add(upButton);
        add(downButton);
        add(leftButton);
        add(rightButton);
        add(restartButton);

        upButton.addActionListener(e -> {
            changeDirection('U');
            requestFocusInWindow();
        });

        downButton.addActionListener(e -> {
            changeDirection('D');
            requestFocusInWindow();
        });

        leftButton.addActionListener(e -> {
            changeDirection('L');
            requestFocusInWindow();
        });

        rightButton.addActionListener(e -> {
            changeDirection('R');
            requestFocusInWindow();
        });

        restartButton.addActionListener(e -> {
            startScreen = false;
            initGame();
            requestFocusInWindow();
        });
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(60, 60, 60));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2, true));
        return btn;
    }

    private void initGame() {
        snake = new ArrayList<>();
        snake.add(new Point(GRID_WIDTH / 2, GRID_HEIGHT / 2));
        direction = 'R';
        score = 0;
        gameOver = false;
        running = true;
        spawnFood();

        if (timer != null) timer.stop();
        timer = new javax.swing.Timer(200, this); // Velocidade ajustada
        if (!startScreen) timer.start();

        repaint();
        requestFocusInWindow();
    }

    private void spawnFood() {
        Random rand = new Random();
        Point newFood;
        do {
            newFood = new Point(rand.nextInt(GRID_WIDTH), rand.nextInt(GRID_HEIGHT));
        } while (snake.contains(newFood));
        food = newFood;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkCollision();
        }
        repaint();
    }

    private void move() {
        Point head = new Point(snake.get(0));

        switch (direction) {
            case 'U' -> head.y -= 1;
            case 'D' -> head.y += 1;
            case 'L' -> head.x -= 1;
            case 'R' -> head.x += 1;
        }

        // Colisão com parede
        if (head.x < 0 || head.x >= GRID_WIDTH || head.y < 0 || head.y >= GRID_HEIGHT) {
            running = false;
            gameOver = true;
            timer.stop();
            return;
        }

        // Colisão com corpo
        if (snake.contains(head)) {
            running = false;
            gameOver = true;
            timer.stop();
            return;
        }

        snake.add(0, head);

        if (head.equals(food)) {
            score++;
            spawnFood();
        } else {
            snake.remove(snake.size() - 1);
        }
    }

    private void checkCollision() {
        // Já tratamos dentro de move()
    }

    private void changeDirection(char newDir) {
        if ((direction == 'U' && newDir != 'D') ||
            (direction == 'D' && newDir != 'U') ||
            (direction == 'L' && newDir != 'R') ||
            (direction == 'R' && newDir != 'L')) {
            direction = newDir;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (startScreen) {
            drawStartScreen(g2d);
        } else if (gameOver) {
            drawGameOver(g2d);
        } else {
            drawGrid(g2d);
            drawFood(g2d);
            drawSnake(g2d);
            drawScore(g2d);
        }
    }

    private void drawStartScreen(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 28));
        g.drawString("SNAKE GAME", SCREEN_WIDTH / 2 - 90, SCREEN_HEIGHT / 2 - 20);
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.drawString("Pressione qualquer tecla para começar", SCREEN_WIDTH / 2 - 150, SCREEN_HEIGHT / 2 + 20);
    }

    private void drawGameOver(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        g.setColor(Color.RED);
        g.setFont(new Font("SansSerif", Font.BOLD, 32));
        g.drawString("GAME OVER", SCREEN_WIDTH / 2 - 90, SCREEN_HEIGHT / 2 - 20);

        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.setColor(Color.WHITE);
        g.drawString("Pressione R ou clique em Reiniciar", SCREEN_WIDTH / 2 - 140, SCREEN_HEIGHT / 2 + 20);
    }

    private void drawGrid(Graphics2D g) {
        g.setColor(new Color(60, 60, 60));
        for (int i = 0; i < SCREEN_WIDTH; i += TILE_SIZE) {
            g.drawLine(i, 0, i, SCREEN_HEIGHT);
        }
        for (int i = 0; i < SCREEN_HEIGHT; i += TILE_SIZE) {
            g.drawLine(0, i, SCREEN_WIDTH, i);
        }
    }

    private void drawSnake(Graphics2D g) {
        for (int i = 0; i < snake.size(); i++) {
            g.setColor(i == 0 ? Color.YELLOW : Color.GREEN);
            Point p = snake.get(i);
            g.fillRoundRect(p.x * TILE_SIZE, p.y * TILE_SIZE, TILE_SIZE, TILE_SIZE, 8, 8);
        }
    }

    private void drawFood(Graphics2D g) {
        g.setColor(Color.RED);
        g.fillOval(food.x * TILE_SIZE + 4, food.y * TILE_SIZE + 4, TILE_SIZE - 8, TILE_SIZE - 8);
    }

    private void drawScore(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString("Score: " + score, 10, SCREEN_HEIGHT - 10);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        requestFocusInWindow(); // Manter foco

        if (startScreen) {
            startScreen = false;
            initGame();
            return;
        }

        if (gameOver && e.getKeyCode() == KeyEvent.VK_R) {
            startScreen = false;
            initGame();
            return;
        }

        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP -> changeDirection('U');
            case KeyEvent.VK_DOWN -> changeDirection('D');
            case KeyEvent.VK_LEFT -> changeDirection('L');
            case KeyEvent.VK_RIGHT -> changeDirection('R');
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}
}
