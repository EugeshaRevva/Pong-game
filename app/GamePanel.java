import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    // Настройки экрана
    private final int WIDTH = 800, HEIGHT = 600;
    private final int PADDLE_W = 15, PADDLE_H = 80;
    private final int BALL_SIZE = 15;

    // Игровые объекты
    private double playerY = 260, aiY = 260;
    private double playerV = 0, aiV = 0;
    private double ballX = 400, ballY = 300, ballDX = 4, ballDY = 2;

    // Физика
    private final double ACCEL = 0.6;
    private final double FRICTION = 0.3;
    private final double MAX_SPEED = 8.0;

    // Состояние управления
    private boolean upPressed = false, downPressed = false;
    private int playerScore = 0, aiScore = 0;
    private Timer timer;

    public GamePanel() {
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(this);
        
        // 16 мс - 60 кадров в секунду
        timer = new Timer(16, this);
        timer.start();
        resetBall();
    }

    private void resetBall() {
        ballX = WIDTH / 2 - BALL_SIZE / 2;
        ballY = HEIGHT / 2 - BALL_SIZE / 2;
        Random r = new Random();
        ballDX = (r.nextBoolean() ? 1 : -1) * (4 + r.nextDouble() * 2);
        ballDY = (r.nextDouble() * 6 - 3); // Не строго вертикально
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updatePhysics();
        checkCollisions();
        repaint();
    }

    private void updatePhysics() {
        // 1. Инерция игрока
        if (upPressed) {
            playerV -= ACCEL;
        } else if (downPressed) {
            playerV += ACCEL;
        } else {
            // Замедление (трение)
            if (playerV > 0) playerV = Math.max(0, playerV - FRICTION);
            else if (playerV < 0) playerV = Math.min(0, playerV + FRICTION);
        }
        
        // Ограничение скорости и движение
        playerV = Math.max(-MAX_SPEED, Math.min(MAX_SPEED, playerV));
        playerY += playerV;

        // 2. Простейший AI с инерцией (следит за мячом)
        double aiCenter = aiY + PADDLE_H / 2;
        if (ballY < aiCenter - 10) aiV -= ACCEL;
        else if (ballY > aiCenter + 10) aiV += ACCEL;
        else {
            if (aiV > 0) aiV = Math.max(0, aiV - FRICTION);
            else if (aiV < 0) aiV = Math.min(0, aiV + FRICTION);
        }
        aiV = Math.max(-MAX_SPEED * 0.8, Math.min(MAX_SPEED * 0.8, aiV)); // AI чуть медленнее
        aiY += aiV;

        // Ограничение ракеток рамками экрана
        playerY = Math.max(0, Math.min(HEIGHT - PADDLE_H, playerY));
        aiY = Math.max(0, Math.min(HEIGHT - PADDLE_H, aiY));

        // 3. Движение мяча
        ballX += ballDX;
        ballY += ballDY;
    }

    private void checkCollisions() {
        // Отскок от верха/низа
        if (ballY <= 0 || ballY >= HEIGHT - BALL_SIZE) ballDY = -ballDY;

        // Отскок от ракеток
        Rectangle ballRect = new Rectangle((int)ballX, (int)ballY, BALL_SIZE, BALL_SIZE);
        Rectangle pRect = new Rectangle(20, (int)playerY, PADDLE_W, PADDLE_H);
        Rectangle aiRect = new Rectangle(WIDTH - 20 - PADDLE_W, (int)aiY, PADDLE_W, PADDLE_H);

        if (ballRect.intersects(pRect)) {
            ballDX = Math.abs(ballDX); // Только вправо
            ballDY += playerV * 0.4;    // Влияние скорости ракетки
        }
        if (ballRect.intersects(aiRect)) {
            ballDX = -Math.abs(ballDX); // Только влево
            ballDY += aiV * 0.4;
        }

        // Начисление очков
        if (ballX < 0) { aiScore++; resetBall(); }
        if (ballX > WIDTH) { playerScore++; resetBall(); }

        if (playerScore >= 10 || aiScore >= 10) {
            timer.stop();
            System.out.println("Game Over!");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.WHITE);
        
        // Сетка
        for(int i=0; i<HEIGHT; i+=40) g.fillRect(WIDTH/2, i, 2, 20);

        // Объекты
        g.fillRect(20, (int)playerY, PADDLE_W, PADDLE_H);
        g.fillRect(WIDTH - 20 - PADDLE_W, (int)aiY, PADDLE_W, PADDLE_H);
        g.fillOval((int)ballX, (int)ballY, BALL_SIZE, BALL_SIZE);

        // Счет
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString(String.valueOf(playerScore), WIDTH/2 - 50, 50);
        g.drawString(String.valueOf(aiScore), WIDTH/2 + 30, 50);
    }

    // Обработка клавиш без залипания
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_W) upPressed = true;
        if (e.getKeyCode() == KeyEvent.VK_S) downPressed = true;
    }
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_W) upPressed = false;
        if (e.getKeyCode() == KeyEvent.VK_S) downPressed = false;
    }
    public void keyTyped(KeyEvent e) {}
}