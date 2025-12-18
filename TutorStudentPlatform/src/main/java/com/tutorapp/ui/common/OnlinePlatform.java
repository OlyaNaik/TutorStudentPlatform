package com.tutorapp.ui.common;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

public class OnlinePlatform {

    static class DrawingElement {
        private List<Point> points;
        private Color color;
        private int strokeWidth;

        public DrawingElement(Color color, int strokeWidth) {
            this.points = new ArrayList<>();
            this.color = color;
            this.strokeWidth = strokeWidth;
        }

        public void addPoint(Point point) {
            points.add(point);
        }

        public void draw(Graphics2D g2d) {
            if (points.size() < 2) return;

            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            Path2D path = new Path2D.Double();
            path.moveTo(points.get(0).x, points.get(0).y);

            for (int i = 1; i < points.size(); i++) {
                path.lineTo(points.get(i).x, points.get(i).y);
            }

            g2d.draw(path);
        }

        public int getPointCount() {
            return points.size();
        }
    }

    static class DrawingPanel extends JPanel {
        private List<DrawingElement> drawings;
        private DrawingElement currentDrawing;
        private Color currentColor;
        private int strokeWidth;
        private boolean isDrawing;

        private JButton blackButton, redButton, blueButton, greenButton, eraseButton;
        private JButton clearButton;

        public DrawingPanel() {
            drawings = new ArrayList<>();
            currentColor = Color.BLACK;
            strokeWidth = 3;
            isDrawing = false;

            setupUI();
            setupListeners();
        }

        private void setupUI() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(800, 600));

            JPanel toolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            toolPanel.setBackground(new Color(240, 240, 240));

            blackButton = createColorButton("Черный", Color.BLACK);
            redButton = createColorButton("Красный", Color.RED);
            blueButton = createColorButton("Синий", Color.BLUE);
            greenButton = createColorButton("Зеленый", new Color(0, 150, 0));
            eraseButton = createColorButton("Ластик", Color.WHITE);

            clearButton = new JButton("Очистить");
            clearButton.setBackground(Color.WHITE);
            clearButton.setFocusPainted(false);

            JLabel infoLabel = new JLabel("Зажмите левую кнопку мыши для рисования");
            infoLabel.setForeground(Color.DARK_GRAY);

            toolPanel.add(blackButton);
            toolPanel.add(redButton);
            toolPanel.add(blueButton);
            toolPanel.add(greenButton);
            toolPanel.add(eraseButton);
            toolPanel.add(Box.createHorizontalStrut(20));
            toolPanel.add(clearButton);
            toolPanel.add(Box.createHorizontalStrut(20));
            toolPanel.add(infoLabel);

            add(toolPanel, BorderLayout.NORTH);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        startDrawing(e.getPoint());
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        finishDrawing();
                    }
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e) && isDrawing) {
                        continueDrawing(e.getPoint());
                    }
                }
            });
        }

        private JButton createColorButton(String tooltip, Color color) {
            JButton button = new JButton();
            button.setBackground(color);
            button.setPreferredSize(new Dimension(30, 30));
            button.setToolTipText(tooltip);
            button.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            button.setFocusPainted(false);

            button.setContentAreaFilled(false);
            button.setOpaque(true);

            return button;
        }

        private void setupListeners() {
            ActionListener colorListener = new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    JButton source = (JButton) e.getSource();
                    if (source == eraseButton) {
                        currentColor = Color.WHITE;
                        strokeWidth = 10;
                    } else {
                        currentColor = source.getBackground();
                        strokeWidth = 3;
                    }

                    blackButton.setBorder(BorderFactory.createLineBorder(
                            currentColor == Color.BLACK ? Color.BLACK : Color.GRAY,
                            currentColor == Color.BLACK ? 3 : 1));
                    redButton.setBorder(BorderFactory.createLineBorder(
                            currentColor == Color.RED ? Color.BLACK : Color.GRAY,
                            currentColor == Color.RED ? 3 : 1));
                    blueButton.setBorder(BorderFactory.createLineBorder(
                            currentColor == Color.BLUE ? Color.BLACK : Color.GRAY,
                            currentColor == Color.BLUE ? 3 : 1));
                    greenButton.setBorder(BorderFactory.createLineBorder(
                            currentColor == new Color(0, 150, 0) ? Color.BLACK : Color.GRAY,
                            currentColor == new Color(0, 150, 0) ? 3 : 1));
                    eraseButton.setBorder(BorderFactory.createLineBorder(
                            currentColor == Color.WHITE ? Color.BLACK : Color.GRAY,
                            currentColor == Color.WHITE ? 3 : 1));
                }
            };

            blackButton.addActionListener(colorListener);
            redButton.addActionListener(colorListener);
            blueButton.addActionListener(colorListener);
            greenButton.addActionListener(colorListener);
            eraseButton.addActionListener(colorListener);

            blackButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));

            clearButton.addActionListener(e -> {
                drawings.clear();
                repaint();
            });
        }

        private void startDrawing(Point point) {
            currentDrawing = new DrawingElement(currentColor, strokeWidth);
            currentDrawing.addPoint(point);
            drawings.add(currentDrawing);
            isDrawing = true;
        }

        private void continueDrawing(Point point) {
            if (currentDrawing != null) {
                currentDrawing.addPoint(point);
                repaint();
            }
        }

        private void finishDrawing() {
            isDrawing = false;
            currentDrawing = null;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            for (DrawingElement element : drawings) {
                element.draw(g2d);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            createAndShowGUI();
        });
    }

    private static void createAndShowGUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        JFrame frame = new JFrame("Интерактивная доска для репетиторов и учеников");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        DrawingPanel drawingPanel = new DrawingPanel();
        frame.add(drawingPanel);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        System.out.println("Приложение запущено!");
        System.out.println("Инструкция:");
        System.out.println("1. Выберите цвет или ластик (белая кнопка)");
        System.out.println("2. Зажмите левую кнопку мыши и рисуйте на белом холсте");
        System.out.println("3. Кнопка 'Очистить' удалит все рисунки");
    }

    public static JPanel createDrawingPanel() {
        return new DrawingPanel();
    }
}