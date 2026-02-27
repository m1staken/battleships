package com.battleship;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.net.URL;

public class SetupDialog extends JDialog {
    private boolean autoSetup;
    private static final Color BUTTON_COLOR = new Color(255, 255, 255, 200); // Полупрозрачный белый для кнопок
    private static final Color BUTTON_HOVER_COLOR = new Color(255, 255, 255, 255); // Полностью белый при наведении

    public SetupDialog(JFrame parent) {
        super(parent, "Настройка игры", true);
        setLayout(new BorderLayout());
        
        // Получаем размер родительского окна
        Dimension parentSize = parent.getSize();
        setSize(parentSize);
        setLocationRelativeTo(parent);

        // Создаем основную панель с отступами
        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Создаем панель для заголовка игры
        JPanel gameTitlePanel = new JPanel(new BorderLayout());
        gameTitlePanel.setOpaque(false);
        JLabel gameTitleLabel = new JLabel("Морской бой", SwingConstants.CENTER);
        gameTitleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        gameTitleLabel.setForeground(Color.WHITE);
        gameTitlePanel.add(gameTitleLabel, BorderLayout.CENTER);

        // Создаем панель для вопроса
        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setOpaque(false);
        JLabel questionLabel = new JLabel("Как вы хотите расставить корабли?", SwingConstants.CENTER);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 24));
        questionLabel.setForeground(Color.WHITE);
        questionPanel.add(questionLabel, BorderLayout.CENTER);

        // Создаем панель для кнопок
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 40, 0));
        buttonPanel.setOpaque(false);
        
        // Создаем стильные кнопки
        JButton autoButton = createStyledButton("Автоматически");
        JButton manualButton = createStyledButton("Вручную");

        autoButton.addActionListener(e -> {
            autoSetup = true;
            dispose();
        });

        manualButton.addActionListener(e -> {
            autoSetup = false;
            dispose();
        });

        buttonPanel.add(autoButton);
        buttonPanel.add(manualButton);

        // Создаем центральную панель для вопроса
        JPanel centerPanel = new JPanel(new BorderLayout(0, 30));
        centerPanel.setOpaque(false);
        centerPanel.add(questionPanel, BorderLayout.CENTER);

        mainPanel.add(gameTitlePanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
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
        
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(200, 60));
        button.setBackground(BUTTON_COLOR);
        button.setForeground(new Color(0, 0, 139)); // Темно-синий цвет текста
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Добавляем эффект при наведении
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(BUTTON_HOVER_COLOR);
                button.repaint();
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(BUTTON_COLOR);
                button.repaint();
            }
        });
        
        return button;
    }

    public boolean isAutoSetup() {
        return autoSetup;
    }

    // Вложенный класс для панели с фоновым изображением
    private static class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel() {
            try {
                // Загружаем изображение из ресурсов
                URL imageUrl = getClass().getResource("C://Users//user//Desktop//sea.avif");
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