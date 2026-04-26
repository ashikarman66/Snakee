import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;

public class SnakeGame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private DashboardPanel dashboardPanel;
    private GamePanel gamePanel;
    private ScorePanel scorePanel;
    
    public SnakeGame() {
        setTitle("Snake Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        dashboardPanel = new DashboardPanel();
        gamePanel = new GamePanel(this);
        scorePanel = new ScorePanel(this);
        
        mainPanel.add(dashboardPanel, "Dashboard");
        mainPanel.add(gamePanel, "Game");
        mainPanel.add(scorePanel, "Score");
        
        add(mainPanel);
        pack();
        setLocationRelativeTo(null);
        
        dashboardPanel.setNewGameListener(e -> showNewGameDialog());
        dashboardPanel.setScoreListener(e -> showScorePanel());
    }
    
    private void showNewGameDialog() {
        String[] options = {"Classic", "Intermediate", "Hard"};
        String selection = (String) JOptionPane.showInputDialog(
            this,
            "Select game speed:",
            "New Game",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );
        
        if (selection != null) {
            int speed;
            switch (selection) {
                case "Classic": speed = 150; break;
                case "Intermediate": speed = 100; break;
                case "Hard": speed = 70; break;
                default: speed = 150;
            }
            startNewGame(speed);
        }
    }
    
    private void startNewGame(int speed) {
        gamePanel.startNewGame(speed);
        cardLayout.show(mainPanel, "Game");
        gamePanel.requestFocus();
    }
    
    private void showScorePanel() {
        scorePanel.updateScores();
        cardLayout.show(mainPanel, "Score");
    }
    
    public void showDashboard() {
        cardLayout.show(mainPanel, "Dashboard");
    }
    
    public void saveCurrentScore(int score) {
        scorePanel.addScore(score);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SnakeGame().setVisible(true);
        });
    }
}

class DashboardPanel extends JPanel {
    private JButton newGameBtn;
    private JButton scoreBtn;
    
    public DashboardPanel() {
        setLayout(new GridLayout(2, 1, 20, 20));
        setBackground(Color.DARK_GRAY);
        setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        
        newGameBtn = createButton("New Game", new Color(70, 130, 180));
        scoreBtn = createButton("High Scores", new Color(218, 165, 32));
        
        add(newGameBtn);
        add(scoreBtn);
    }
    
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 24));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setPreferredSize(new Dimension(300, 80));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    public void setNewGameListener(ActionListener listener) {
        newGameBtn.addActionListener(listener);
    }
    
    public void setScoreListener(ActionListener listener) {
        scoreBtn.addActionListener(listener);
    }
}

class GamePanel extends JPanel implements ActionListener {
    private static final long serialVersionUID = 1L;
    
    static final int WIDTH = 600;
    static final int HEIGHT = 600;
    static final int UNIT_SIZE = 25;
    static final int GAME_UNITS = (WIDTH * HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    
    final int[] x = new int[GAME_UNITS];
    final int[] y = new int[GAME_UNITS];
    
    int bodyParts = 6;
    int applesEaten;
    int appleX;
    int appleY;
    char direction = 'R';
    boolean running = false;
    boolean paused = false;
    Random random;
    Timer timer;
    SnakeGame mainFrame;
    
    public GamePanel(SnakeGame frame) {
        this.mainFrame = frame;
        random = new Random();
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        initializeGame();
    }
    
    private void initializeGame() {
        for (int i = 0; i < bodyParts; i++) {
            x[i] = (WIDTH / 2) - i * UNIT_SIZE;
            y[i] = HEIGHT / 2;
        }
        spawnApple();
        running = true;
        paused = false;
    }
    
    public void startNewGame(int speed) {
        bodyParts = 6;
        applesEaten = 0;
        direction = 'R';
        initializeGame();
        if (timer != null) timer.stop();
        timer = new Timer(speed, this);
        timer.start();
    }
    
    public void spawnApple() {
        boolean onSnake;
        do {
            onSnake = false;
            appleX = random.nextInt((int)(WIDTH / UNIT_SIZE)) * UNIT_SIZE;
            appleY = random.nextInt((int)(HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
            for (int i = 0; i < bodyParts; i++) {
                if (appleX == x[i] && appleY == y[i]) {
                    onSnake = true;
                    break;
                }
            }
        } while (onSnake);
    }
    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    
    public void draw(Graphics g) {
        if (running) {
            // Draw apple (white)
            g.setColor(Color.WHITE);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);
            
            // Draw snake with realistic design
            for (int i = 0; i < bodyParts; i++) {
                int segmentX = x[i];
                int segmentY = y[i];
                
                if (i == 0) {
                    // --- HEAD (more detailed) ---
                    Graphics2D g2d = (Graphics2D) g;
                    // Head shape: rounded rectangle
                    g2d.setColor(new Color(34, 139, 34));  // forest green
                    g2d.fillRoundRect(segmentX, segmentY, UNIT_SIZE, UNIT_SIZE, 12, 12);
                    // Lighter belly
                    g2d.setColor(new Color(144, 238, 144));
                    g2d.fillRoundRect(segmentX + 4, segmentY + 12, UNIT_SIZE - 8, UNIT_SIZE - 12, 6, 6);
                    // Eyes
                    g2d.setColor(Color.WHITE);
                    int eyeSize = 6;
                    if (direction == 'R') {
                        g2d.fillOval(segmentX + UNIT_SIZE - 9, segmentY + 5, eyeSize, eyeSize);
                        g2d.fillOval(segmentX + UNIT_SIZE - 9, segmentY + UNIT_SIZE - 11, eyeSize, eyeSize);
                        g2d.setColor(Color.BLACK);
                        g2d.fillOval(segmentX + UNIT_SIZE - 7, segmentY + 7, 3, 3);
                        g2d.fillOval(segmentX + UNIT_SIZE - 7, segmentY + UNIT_SIZE - 9, 3, 3);
                    } else if (direction == 'L') {
                        g2d.fillOval(segmentX + 3, segmentY + 5, eyeSize, eyeSize);
                        g2d.fillOval(segmentX + 3, segmentY + UNIT_SIZE - 11, eyeSize, eyeSize);
                        g2d.setColor(Color.BLACK);
                        g2d.fillOval(segmentX + 5, segmentY + 7, 3, 3);
                        g2d.fillOval(segmentX + 5, segmentY + UNIT_SIZE - 9, 3, 3);
                    } else if (direction == 'U') {
                        g2d.fillOval(segmentX + 5, segmentY + 3, eyeSize, eyeSize);
                        g2d.fillOval(segmentX + UNIT_SIZE - 11, segmentY + 3, eyeSize, eyeSize);
                        g2d.setColor(Color.BLACK);
                        g2d.fillOval(segmentX + 7, segmentY + 5, 3, 3);
                        g2d.fillOval(segmentX + UNIT_SIZE - 9, segmentY + 5, 3, 3);
                    } else { // 'D'
                        g2d.fillOval(segmentX + 5, segmentY + UNIT_SIZE - 9, eyeSize, eyeSize);
                        g2d.fillOval(segmentX + UNIT_SIZE - 11, segmentY + UNIT_SIZE - 9, eyeSize, eyeSize);
                        g2d.setColor(Color.BLACK);
                        g2d.fillOval(segmentX + 7, segmentY + UNIT_SIZE - 7, 3, 3);
                        g2d.fillOval(segmentX + UNIT_SIZE - 9, segmentY + UNIT_SIZE - 7, 3, 3);
                    }
                    // Tongue (forked)
                    g2d.setColor(Color.RED);
                    int tongueLen = 8;
                    if (direction == 'R') {
                        g2d.drawLine(segmentX + UNIT_SIZE - 2, segmentY + UNIT_SIZE/2 - 2, segmentX + UNIT_SIZE + tongueLen, segmentY + UNIT_SIZE/2 - 4);
                        g2d.drawLine(segmentX + UNIT_SIZE - 2, segmentY + UNIT_SIZE/2 + 2, segmentX + UNIT_SIZE + tongueLen, segmentY + UNIT_SIZE/2 + 4);
                    } else if (direction == 'L') {
                        g2d.drawLine(segmentX + 2, segmentY + UNIT_SIZE/2 - 2, segmentX - tongueLen, segmentY + UNIT_SIZE/2 - 4);
                        g2d.drawLine(segmentX + 2, segmentY + UNIT_SIZE/2 + 2, segmentX - tongueLen, segmentY + UNIT_SIZE/2 + 4);
                    } else if (direction == 'U') {
                        g2d.drawLine(segmentX + UNIT_SIZE/2 - 2, segmentY + 2, segmentX + UNIT_SIZE/2 - 4, segmentY - tongueLen);
                        g2d.drawLine(segmentX + UNIT_SIZE/2 + 2, segmentY + 2, segmentX + UNIT_SIZE/2 + 4, segmentY - tongueLen);
                    } else { // D
                        g2d.drawLine(segmentX + UNIT_SIZE/2 - 2, segmentY + UNIT_SIZE - 2, segmentX + UNIT_SIZE/2 - 4, segmentY + UNIT_SIZE + tongueLen);
                        g2d.drawLine(segmentX + UNIT_SIZE/2 + 2, segmentY + UNIT_SIZE - 2, segmentX + UNIT_SIZE/2 + 4, segmentY + UNIT_SIZE + tongueLen);
                    }
                    
                } else {
                    // --- BODY SEGMENTS (scale texture) ---
                    Graphics2D g2d = (Graphics2D) g;
                    // Base color
                    Color bodyColor = new Color(50, 120, 30);
                    if (i % 2 == 0) bodyColor = new Color(40, 100, 25);
                    g2d.setColor(bodyColor);
                    g2d.fillOval(segmentX, segmentY, UNIT_SIZE, UNIT_SIZE);
                    // Darker border
                    g2d.setColor(new Color(20, 70, 15));
                    g2d.drawOval(segmentX, segmentY, UNIT_SIZE, UNIT_SIZE);
                    // Scale pattern: small arcs
                    g2d.setColor(new Color(80, 160, 60));
                    for (int s = 0; s < 3; s++) {
                        int offX = segmentX + 5 + s * 7;
                        int offY = segmentY + 8;
                        g2d.drawArc(offX, offY, 5, 5, 0, 180);
                        g2d.drawArc(offX, offY + 6, 5, 5, 0, 180);
                    }
                    // Lighter belly line
                    g2d.setColor(new Color(170, 230, 140));
                    g2d.fillRect(segmentX + 5, segmentY + UNIT_SIZE - 6, UNIT_SIZE - 10, 3);
                }
            }
            
            // Draw score
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Score: " + applesEaten, 10, 25);
            
            // Draw pause message
            if (paused) {
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(0, 0, WIDTH, HEIGHT);
                g.setColor(Color.RED);
                g.setFont(new Font("Arial", Font.BOLD, 50));
                FontMetrics metrics = getFontMetrics(g.getFont());
                g.drawString("PAUSED", (WIDTH - metrics.stringWidth("PAUSED")) / 2, HEIGHT / 2);
            }
            
            // Draw red thicker wall
            Graphics2D g2d = (Graphics2D) g;
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(5));
            g2d.drawRect(2, 2, WIDTH - 5, HEIGHT - 5);
            
        } else {
            gameOver(g);
        }
    }
    
    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }
        switch (direction) {
            case 'U': y[0] = y[0] - UNIT_SIZE; break;
            case 'D': y[0] = y[0] + UNIT_SIZE; break;
            case 'L': x[0] = x[0] - UNIT_SIZE; break;
            case 'R': x[0] = x[0] + UNIT_SIZE; break;
        }
    }
    
    public void checkApple() {
        if (x[0] == appleX && y[0] == appleY) {
            bodyParts++;
            applesEaten++;
            spawnApple();
        }
    }
    
    public void checkCollisions() {
        for (int i = bodyParts; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) {
                running = false;
                break;
            }
        }
        if (x[0] < 0 || x[0] >= WIDTH || y[0] < 0 || y[0] >= HEIGHT) {
            running = false;
        }
        if (!running) {
            timer.stop();
            mainFrame.saveCurrentScore(applesEaten);
        }
    }
    
    public void gameOver(Graphics g) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("Game Over", (WIDTH - metrics1.stringWidth("Game Over")) / 2, HEIGHT / 2 - 50);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Score: " + applesEaten, (WIDTH - metrics2.stringWidth("Score: " + applesEaten)) / 2, HEIGHT / 2);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        FontMetrics metrics3 = getFontMetrics(g.getFont());
        g.drawString("Press SPACE to return to menu", (WIDTH - metrics3.stringWidth("Press SPACE to return to menu")) / 2, HEIGHT / 2 + 50);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running && !paused) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }
    
    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT: if (direction != 'R') direction = 'L'; break;
                case KeyEvent.VK_RIGHT: if (direction != 'L') direction = 'R'; break;
                case KeyEvent.VK_UP: if (direction != 'D') direction = 'U'; break;
                case KeyEvent.VK_DOWN: if (direction != 'U') direction = 'D'; break;
                case KeyEvent.VK_SPACE:
                    if (!running) mainFrame.showDashboard();
                    else paused = !paused;
                    break;
                case KeyEvent.VK_ESCAPE: mainFrame.showDashboard(); break;
                case KeyEvent.VK_P: if (running) paused = !paused; break;
            }
        }
    }
}

class ScorePanel extends JPanel {
    private JTextArea scoreArea;
    private JButton backButton;
    private JButton clearButton;
    private SnakeGame mainFrame;
    private List<Integer> scores;
    private JLabel sessionInfo;
    
    public ScorePanel(SnakeGame frame) {
        this.mainFrame = frame;
        this.scores = new ArrayList<>();
        setLayout(new BorderLayout(0, 20));
        setBackground(Color.DARK_GRAY);
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        JLabel title = new JLabel("High Scores", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(Color.YELLOW);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        sessionInfo = new JLabel("Current Session Scores", SwingConstants.CENTER);
        sessionInfo.setFont(new Font("Arial", Font.BOLD, 16));
        sessionInfo.setForeground(Color.CYAN);
        sessionInfo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        scoreArea = new JTextArea();
        scoreArea.setEditable(false);
        scoreArea.setBackground(Color.BLACK);
        scoreArea.setForeground(Color.GREEN);
        scoreArea.setFont(new Font("Courier New", Font.BOLD, 18));
        scoreArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JScrollPane scrollPane = new JScrollPane(scoreArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(Color.DARK_GRAY);
        
        backButton = new JButton("Back to Menu");
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBackground(Color.BLUE);
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        
        clearButton = new JButton("Clear Scores");
        clearButton.setFont(new Font("Arial", Font.BOLD, 18));
        clearButton.setBackground(Color.RED);
        clearButton.setForeground(Color.WHITE);
        clearButton.setFocusPainted(false);
        
        addButtonHoverEffect(backButton, Color.BLUE);
        addButtonHoverEffect(clearButton, Color.RED);
        
        buttonPanel.add(backButton);
        buttonPanel.add(clearButton);
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.DARK_GRAY);
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(sessionInfo, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        backButton.addActionListener(e -> mainFrame.showDashboard());
        clearButton.addActionListener(e -> clearScores());
        
        updateScores();
    }
    
    private void addButtonHoverEffect(JButton button, Color baseColor) {
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { button.setBackground(baseColor.brighter()); }
            public void mouseExited(MouseEvent e) { button.setBackground(baseColor); }
        });
    }
    
    public void addScore(int score) {
        if (score > 0) {
            scores.add(score);
            scores.sort((a, b) -> Integer.compare(b, a));
            if (scores.size() > 10) scores = new ArrayList<>(scores.subList(0, 10));
            updateScores();
        }
    }
    
    public void updateScores() {
        StringBuilder sb = new StringBuilder();
        if (scores.isEmpty()) {
            sb.append("    No scores recorded yet!\n\n    Play games to see your scores here.");
        } else {
            sb.append(" Rank    Score\n═══════════════\n\n");
            for (int i = 0; i < scores.size(); i++) {
                int score = scores.get(i);
                String rank;
                if (i == 0) rank = "🥇 1st";
                else if (i == 1) rank = "🥈 2nd";
                else if (i == 2) rank = "🥉 3rd";
                else rank = "   " + (i + 1) + "th";
                sb.append(String.format(" %-8s %4d points\n", rank, score));
                if (i < scores.size() - 1) sb.append("\n");
            }
            sb.append("\n═══════════════\n");
            sb.append(String.format(" Games Played: %d\n", scores.size()));
            sb.append(String.format(" Highest Score: %d", scores.isEmpty() ? 0 : scores.get(0)));
        }
        scoreArea.setText(sb.toString());
        scoreArea.setCaretPosition(0);
    }
    
    private void clearScores() {
        int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to clear all scores?\nThis cannot be undone.", "Clear Scores", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (result == JOptionPane.YES_OPTION) {
            scores.clear();
            updateScores();
            JOptionPane.showMessageDialog(this, "All scores have been cleared!");
        }
    }
}