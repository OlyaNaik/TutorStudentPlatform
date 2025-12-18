package com.tutorapp.ui.common;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Desktop;
import java.net.URI;

public class EducationalMaterials extends JFrame {

    public EducationalMaterials() {
        initComponents();
    }

    private void initComponents() {
        setTitle("ОсьмиУм - Учебные материалы");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon backgroundIcon = new ImageIcon("C:\\Users\\Admin\\Desktop\\TutorStudentPlatform\\wave_background_new.png");
        JLabel backgroundLabel = new JLabel(backgroundIcon);
        backgroundLabel.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setOpaque(false);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(0, 0, 0, 0));

        JLabel titleLabel = new JLabel("Учебные материалы");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(true);
        titlePanel.setBackground(new Color(0, 0, 0, 180));
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        titlePanel.add(titleLabel);
        titlePanel.setMaximumSize(new Dimension(800, 60));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JLabel subtitleLabel = new JLabel("Бесплатные образовательные ресурсы");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 20));
        subtitleLabel.setForeground(new Color(255, 255, 255));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel subtitlePanel = new JPanel();
        subtitlePanel.setOpaque(true);
        subtitlePanel.setBackground(new Color(0, 0, 0, 160));
        subtitlePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        subtitlePanel.add(subtitleLabel);
        subtitlePanel.setMaximumSize(new Dimension(800, 40));
        subtitlePanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        JPanel linksPanel = new JPanel();
        linksPanel.setOpaque(false);
        linksPanel.setLayout(new GridLayout(10, 1, 10, 15));
        linksPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        String[] linkTitles = {
                "Stepik - интерактивные курсы",
                "Открытое образование - лекции вузов",
                "Coursera - курсы от университетов",
                "Khan Academy - бесплатное образование",
                "Яндекс.Учебник - школьные предметы",
                "Фоксфорд - онлайн-школа",
                "Учи.ру - интерактивная платформа",
                "InternetUrok - видеоуроки",
                "Lektorium - онлайн-лекции",
                "Arzamas - гуманитарные науки"
        };
        String[] linkURLs = {
                "https://stepik.org",
                "https://openedu.ru",
                "https://coursera.org",
                "https://khanacademy.org",
                "https://education.yandex.ru",
                "https://foxford.ru",
                "https://uchi.ru",
                "https://interneturok.ru",
                "https://lektorium.tv",
                "https://arzamas.academy"
        };

        String[] linkDescriptions = {
                "Бесплатные курсы по программированию, математике и другим наукам",
                "Онлайн-курсы от ведущих российских университетов",
                "Международная платформа с курсами от топ-университетов",
                "Бесплатная образовательная платформа для всех возрастов",
                "Цифровой образовательный ресурс для школьников",
                "Онлайн-школа для учеников 1-11 классов",
                "Образовательная онлайн-платформа для школьников",
                "Библиотека видеоуроков по школьной программе",
                "Онлайн-курсы и лекции от преподавателей вузов",
                "Образовательный проект о культуре и искусстве"
        };

        for (int i = 0; i < 10; i++) {
            JPanel linkPanel = createLinkPanel(linkTitles[i], linkDescriptions[i], linkURLs[i], i + 1);
            linksPanel.add(linkPanel);
        }

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JButton backButton = new JButton("Назад");
        backButton.setFont(new Font("SansSerif", Font.PLAIN, 24));
        backButton.setPreferredSize(new Dimension(300, 60));
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        buttonPanel.add(backButton);

        mainPanel.add(Box.createVerticalGlue());
        mainPanel.add(titlePanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(subtitlePanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        mainPanel.add(linksPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalGlue());

        backgroundLabel.add(scrollPane, BorderLayout.CENTER);
        add(backgroundLabel);

        setVisible(true);
    }

    private JPanel createLinkPanel(String title, String description, String url, int number) {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setOpaque(true);
        panel.setBackground(new Color(0, 0, 0, 200));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 150), 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titlePanel.setOpaque(false);

        JLabel numberLabel = new JLabel(number + ". ");
        numberLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        numberLabel.setForeground(new Color(255, 215, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);

        titlePanel.add(numberLabel);
        titlePanel.add(titleLabel);

        JLabel descLabel = new JLabel("<html><i>" + description + "</i></html>");
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descLabel.setForeground(new Color(220, 220, 220));

        JButton linkButton = new JButton("Перейти →");
        linkButton.setFont(new Font("SansSerif", Font.PLAIN, 14));
        linkButton.setBackground(new Color(30, 144, 255));
        linkButton.setForeground(Color.WHITE);
        linkButton.setFocusPainted(false);
        linkButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        linkButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        final String finalUrl = url;
        linkButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openWebPage(finalUrl);
            }
        });

        JLabel urlLabel = new JLabel(url);
        urlLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        urlLabel.setForeground(new Color(200, 200, 200));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(urlLabel, BorderLayout.WEST);
        bottomPanel.add(linkButton, BorderLayout.EAST);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(descLabel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                panel.setBackground(new Color(20, 20, 20, 220));
                panel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255, 255, 255, 200), 2),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                panel.setBackground(new Color(0, 0, 0, 200));
                panel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255, 255, 255, 150), 2),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
        });

        return panel;
    }

    private void openWebPage(String url) {
        try {
            Desktop desktop = Desktop.isDesktopSupported() ? Desktop.getDesktop() : null;
            if (desktop != null && desktop.isSupported(Desktop.Action.BROWSE)) {
                desktop.browse(new URI(url));
            } else {
                JOptionPane.showMessageDialog(this,
                        "Не удается открыть браузер. Скопируйте ссылку:\n" + url,
                        "Ошибка",
                        JOptionPane.WARNING_MESSAGE);

                java.awt.datatransfer.StringSelection stringSelection =
                        new java.awt.datatransfer.StringSelection(url);
                java.awt.datatransfer.Clipboard clipboard =
                        Toolkit.getDefaultToolkit().getSystemClipboard();
                clipboard.setContents(stringSelection, null);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при открытии ссылки: " + e.getMessage() +
                            "\nСсылка: " + url,
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}