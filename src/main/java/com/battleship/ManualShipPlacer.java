package com.battleship;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.net.URL;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ManualShipPlacer extends JFrame {
    private final Board board;
    private final GamePanel gamePanel;
    private final Game parentGame;
    private final int[] shipSizes = {4, 3, 3, 2, 2, 2, 1, 1, 1, 1}; // Правильные размеры кораблей
    private int currentShipIndex = 0;
    private Ship currentShip;
    private boolean isHorizontal = true;
    private JButton rotateButton;
    private JButton confirmButton;
    private JButton startButton;

    public ManualShipPlacer(Game parentGame, Board board, GamePanel gamePanel) {
        this.parentGame = parentGame;
        this.board = board;
        this.gamePanel = gamePanel;
        
        setTitle("Размещение кораблей");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Создаем панель для размещения кораблей
        JPanel placementPanel = new JPanel(new BorderLayout());
        placementPanel.setOpaque(false);
        placementPanel.add(gamePanel, BorderLayout.CENTER);

        // Создаем панель для кнопок
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buttonPanel.setOpaque(false);

        // Кнопка поворота корабля
        rotateButton = createStyledButton("Повернуть корабль");
        rotateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        rotateButton.addActionListener(e -> {
            if (currentShip != null) {
                isHorizontal = !isHorizontal;
                currentShip.setPosition(currentShip.getRow(), currentShip.getCol(), isHorizontal);
                gamePanel.setCurrentShip(currentShip);
                gamePanel.repaint();
            }
        });

        // Кнопка подтверждения размещения
        confirmButton = createStyledButton("Подтвердить размещение");
        confirmButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        confirmButton.addActionListener(e -> {
            if (currentShip != null) {
                try {
                    board.placeShip(currentShip.getRow(), currentShip.getCol(), 
                            currentShip.getSize(), currentShip.isHorizontal());
                    currentShip = null;
                    currentShipIndex++;
                    
                    if (currentShipIndex < shipSizes.length) {
                        // Не создаем новый корабль автоматически
                        gamePanel.setCurrentShip(null);
                    } else {
                        confirmButton.setVisible(false);
                        rotateButton.setVisible(false);
                        startButton.setVisible(true);
                    }
                    gamePanel.repaint();
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), 
                            "Ошибка размещения", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Кнопка начала игры
        startButton = createStyledButton("Начать игру");
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.setVisible(false);
        startButton.addActionListener(e -> {
            placementPanel.remove(gamePanel);
            parentGame.startGame(gamePanel);
            dispose();
        });

        buttonPanel.add(rotateButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        buttonPanel.add(confirmButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        buttonPanel.add(startButton);

        // Создаем основную панель с фоном
        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(placementPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.EAST);

        // Добавляем компоненты на форму
        add(mainPanel);

        // Устанавливаем размер окна
        int fieldSize = board.getSize() * GamePanel.MIN_CELL_SIZE + 2 * GamePanel.PADDING;
        setSize(fieldSize + 200, fieldSize + 100); // Добавляем место для кнопок
        setLocationRelativeTo(null);

        // Добавляем слушатель мыши для размещения кораблей
        gamePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int width = gamePanel.getWidth();
                int height = gamePanel.getHeight();
                int cellSize = Math.min(width, height) / board.getSize();
                int startX = (width - board.getSize() * cellSize) / 2;
                int startY = (height - board.getSize() * cellSize) / 2;
                
                int col = (e.getX() - startX) / cellSize;
                int row = (e.getY() - startY) / cellSize;
                
                if (row >= 0 && row < board.getSize() && col >= 0 && col < board.getSize()) {
                    handleMouseClick(row, col);
                }
            }
        });
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(180, 50));
        button.setBackground(new Color(255, 255, 255, 200));
        button.setForeground(new Color(0, 0, 139));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(255, 255, 255, 255));
                button.repaint();
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(255, 255, 255, 200));
                button.repaint();
            }
        });
        
        return button;
    }

    private void handleMouseClick(int row, int col) {
        if (currentShipIndex >= shipSizes.length) return;

        if (currentShip == null) {
            // Создаем новый корабль при первом клике
            currentShip = new Ship(shipSizes[currentShipIndex]);
            currentShip.setPosition(row, col, isHorizontal);
            gamePanel.setCurrentShip(currentShip);
            gamePanel.repaint();
        } else {
            // Обновляем позицию существующего корабля
            currentShip.setPosition(row, col, isHorizontal);
            gamePanel.setCurrentShip(currentShip);
            gamePanel.repaint();
        }
    }

    public void startPlacement() {
        setVisible(true);
    }

    // Вложенный класс для панели с фоновым изображением
    private static class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel() {
            try {
                URL imageUrl = getClass().getResource("/images/sea_background.jpg");
                if (imageUrl != null) {
                    backgroundImage = ImageIO.read(imageUrl);
                } else {
                    backgroundImage = createGradientBackground();
                }
            } catch (IOException e) {
                backgroundImage = createGradientBackground();
            }
        }

        private Image createGradientBackground() {
            BufferedImage image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();
            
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
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
} 