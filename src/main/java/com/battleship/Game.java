package com.battleship;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.net.URL;

public class Game extends JFrame implements GamePanel.ShootListener {
    private final Board playerBoard;
    private final Board computerBoard;
    private GamePanel playerPanel;
    private final GamePanel computerPanel;
    private final JLabel statusLabel;
    private boolean isPlayerTurn;

    public Game() {
        // Устанавливаем кодировку для всех текстовых компонентов
        System.setProperty("file.encoding", "UTF-8");
        
        setTitle("Морской бой");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Создаем игровые поля
        playerBoard = new Board();
        computerBoard = new Board();
        computerBoard.placeShips(); // Компьютер всегда размещает корабли автоматически

        // Создаем панели для отображения полей
        playerPanel = new GamePanel(playerBoard, true);
        computerPanel = new GamePanel(computerBoard, false);

        // Добавляем слушатели для стрельбы
        computerPanel.addShootListener(this);

        // Создаем панели с заголовками
        JPanel playerBoardPanel = createBoardPanel(playerPanel, "Ваше поле");
        JPanel computerBoardPanel = createBoardPanel(computerPanel, "Поле противника");

        // Создаем панель для полей с равными отступами
        JPanel boardsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        boardsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        boardsPanel.setOpaque(false);
        boardsPanel.add(playerBoardPanel);
        boardsPanel.add(computerBoardPanel);

        // Создаем метку статуса
        statusLabel = new JLabel("Ваш ход. Выберите клетку на поле противника.", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // Создаем основную панель с отступами
        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Создаем панель для заголовка с фоном
        JPanel titlePanel = new BackgroundPanel();
        titlePanel.setLayout(new BorderLayout());
        titlePanel.setPreferredSize(new Dimension(0, 100));
        JLabel titleLabel = new JLabel("Морской бой", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(boardsPanel, BorderLayout.CENTER);
        mainPanel.add(statusLabel, BorderLayout.SOUTH);

        // Добавляем основную панель на форму
        add(mainPanel);

        pack();
        setLocationRelativeTo(null);
        isPlayerTurn = true;
    }

    @Override
    public void playerShoot(int row, int col) {
        if (!isPlayerTurn) return;

        if (computerBoard.shoot(row, col)) {
            if (computerBoard.getCell(row, col).hasShip()) {
                statusLabel.setText("Попадание! Стреляйте снова.");
                if (computerBoard.isGameOver()) {
                    gameOver(true);
                }
            } else {
                statusLabel.setText("Промах! Ход компьютера.");
                isPlayerTurn = false;
                computerShoot();
            }
            repaint();
        }
    }

    public void startGame(GamePanel playerPanel) {
        this.playerPanel = playerPanel;
        // Обновляем отображение обоих полей
        playerPanel.repaint();
        computerPanel.repaint();

        playerPanel.setVisible(true);
        computerPanel.setVisible(true);
        
        // Пересобираем окно
        revalidate();
        repaint();
        
        // Делаем окно видимым
        setVisible(true);
        
        // Принудительно обновляем отображение
        SwingUtilities.invokeLater(() -> {
            playerPanel.repaint();
            computerPanel.repaint();
        });
    }

    private void setupPlayerShips() {
        SetupDialog setupDialog = new SetupDialog(this);
        setupDialog.setVisible(true);

        if (setupDialog.isAutoSetup()) {
            playerBoard.placeShips();
            startGame(playerPanel);
        } else {
            ManualShipPlacer shipPlacer = new ManualShipPlacer(this, playerBoard, new GamePanel(playerBoard, true));
            setVisible(false); // Скрываем основное окно
            shipPlacer.startPlacement();
        }
    }

    private JPanel createBoardPanel(GamePanel gamePanel, String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(gamePanel, BorderLayout.CENTER);
        
        return panel;
    }

    private void computerShoot() {
        int row, col;
        do {
            row = (int) (Math.random() * playerBoard.getSize());
            col = (int) (Math.random() * playerBoard.getSize());
        } while (playerBoard.getCell(row, col).isHit());

        if (playerBoard.shoot(row, col)) {
            if (playerBoard.getCell(row, col).hasShip()) {
                statusLabel.setText("Компьютер попал! Его ход продолжается.");
                if (playerBoard.isGameOver()) {
                    gameOver(false);
                } else {
                    computerShoot();
                }
            } else {
                statusLabel.setText("Компьютер промахнулся! Ваш ход.");
                isPlayerTurn = true;
            }
            repaint();
        }
    }

    private void gameOver(boolean playerWon) {
        isPlayerTurn = false;
        String message = playerWon ? "Поздравляем! Вы победили!" : "Игра окончена! Победил компьютер.";
        
        // Создаем диалоговое окно
        JDialog gameOverDialog = new JDialog(this, "Игра окончена", true);
        gameOverDialog.setLayout(new BorderLayout());
        
        // Создаем панель с сообщением
        JPanel messagePanel = new JPanel();
        messagePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel messageLabel = new JLabel(message, SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 16));
        messagePanel.add(messageLabel);
        
        // Создаем панель с кнопками
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton playAgainButton = new JButton("Играть снова");
        playAgainButton.addActionListener(e -> {
            gameOverDialog.dispose();
            dispose();
            newGame();
        });
        
        JButton exitButton = new JButton("Закрыть игру");
        exitButton.addActionListener(e -> {
            gameOverDialog.dispose();
            System.exit(0);
        });
        
        buttonPanel.add(playAgainButton);
        buttonPanel.add(exitButton);
        
        // Добавляем компоненты на диалог
        gameOverDialog.add(messagePanel, BorderLayout.CENTER);
        gameOverDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        // Устанавливаем размер и позицию диалога
        gameOverDialog.pack();
        gameOverDialog.setLocationRelativeTo(this);
        gameOverDialog.setVisible(true);
    }

    private void newGame() {
        SwingUtilities.invokeLater(() -> {
            Game game = new Game();
            game.setupPlayerShips();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Game game = new Game();
            game.setupPlayerShips();
        });
    }

    // Вложенный класс для панели с фоновым изображением
    private static class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel() {
            try {
                // Загружаем изображение из ресурсов
                URL imageUrl = getClass().getResource("/images/sea_background.jpg");
                if (imageUrl != null) {
                    backgroundImage = ImageIO.read(imageUrl);
                } else {
                    // Если изображение не найдено, создаем градиентный фон
                    backgroundImage = createGradientBackground();
                }
            } catch (IOException e) {
                // В случае ошибки создаем градиентный фон
                backgroundImage = createGradientBackground();
            }
        }

        private Image createGradientBackground() {
            BufferedImage image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();
            
            // Создаем градиент от светло-голубого к темно-синему
            GradientPaint gradient = new GradientPaint(
                0, 0, new Color(135, 206, 235),
                0, image.getHeight(), new Color(0, 0, 139)
            );
            
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, image.getWidth(), image.getHeight());
            g2d.dispose();
            
            return image;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                // Растягиваем изображение на всю панель
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
} 