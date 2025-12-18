package com.tutorapp.ui.tutor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import com.tutorapp.model.Tutor;
import com.tutorapp.ui.common.EducationalMaterials;
import com.tutorapp.ui.common.RoleSelectionFrame;
import com.tutorapp.ui.common.OnlinePlatform;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class TutorDashboardFrame extends JFrame {
    private Tutor currentTutor;

    private JLabel welcomeLabel;
    private JLabel specializationValue;
    private JLabel experienceValue;
    private JLabel rateValue;

    private final HttpClient http = HttpClient.newHttpClient();

    private final String BASE_URL = "http://26.12.169.215:8080/server";

    public TutorDashboardFrame(Tutor tutor) {
        this.currentTutor = tutor;
        initComponents();
    }

    private void initComponents() {
        setTitle("ОсьмиУм");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon backgroundIcon = new ImageIcon("C:\\Users\\Admin\\Desktop\\TutorStudentPlatform\\wave_background_new.png");
        JLabel backgroundLabel = new JLabel(backgroundIcon);
        backgroundLabel.setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Панель репетитора");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        welcomeLabel = new JLabel("Добро пожаловать, " + currentTutor.getFirst_name() + "!");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new GridLayout(3, 2, 20, 10));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));

        JLabel specializationLabel = new JLabel("Специализация:");
        specializationLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        specializationLabel.setForeground(Color.WHITE);
        specializationLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        specializationValue = new JLabel(currentTutor.getSpecialization());
        specializationValue.setFont(new Font("SansSerif", Font.PLAIN, 16));
        specializationValue.setForeground(new Color(255, 255, 200));
        specializationValue.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel experienceLabel = new JLabel("Опыт:");
        experienceLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        experienceLabel.setForeground(Color.WHITE);
        experienceLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        experienceValue = new JLabel(currentTutor.getExperience_years() + " лет");
        experienceValue.setFont(new Font("SansSerif", Font.PLAIN, 16));
        experienceValue.setForeground(new Color(255, 255, 200));
        experienceValue.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel rateLabel = new JLabel("Ставка:");
        rateLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        rateLabel.setForeground(Color.WHITE);
        rateLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        rateValue = new JLabel(String.format("%.0f руб/час", currentTutor.getHourly_rate()));
        rateValue.setFont(new Font("SansSerif", Font.PLAIN, 16));
        rateValue.setForeground(new Color(255, 255, 200));
        rateValue.setHorizontalAlignment(SwingConstants.LEFT);
        infoPanel.add(specializationLabel);
        infoPanel.add(specializationValue);
        infoPanel.add(experienceLabel);
        infoPanel.add(experienceValue);
        infoPanel.add(rateLabel);
        infoPanel.add(rateValue);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new GridLayout(3, 2, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));

        JButton materialsButton = createMenuButton("Учебные материалы");
        JButton platformButton = createMenuButton("Онлайн платформа");
        JButton requestsButton = createMenuButton("Заявки на занятия");
        JButton financeButton = createMenuButton("Финансы");
        JButton editProfileButton = createMenuButton("Редактировать профиль");
        JButton logoutButton = createMenuButton("Выйти");

        buttonPanel.add(materialsButton);
        buttonPanel.add(platformButton);
        buttonPanel.add(requestsButton);
        buttonPanel.add(financeButton);
        buttonPanel.add(editProfileButton);
        buttonPanel.add(logoutButton);

        contentPanel.add(Box.createVerticalGlue());
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(welcomeLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(infoPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(buttonPanel);
        contentPanel.add(Box.createVerticalGlue());

        backgroundLabel.add(contentPanel, BorderLayout.CENTER);
        add(backgroundLabel);

        materialsButton.addActionListener(e -> {
            EducationalMaterials materialsFrame = new EducationalMaterials();
            materialsFrame.setVisible(true);
        });

        platformButton.addActionListener(e -> {
            JFrame platformFrame = new JFrame("Онлайн-платформа");
            platformFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JPanel drawingPanel = OnlinePlatform.createDrawingPanel();
            platformFrame.add(drawingPanel);

            platformFrame.pack();
            platformFrame.setLocationRelativeTo(null);
            platformFrame.setVisible(true);
        });

        requestsButton.addActionListener(e -> openTutorRequests());
        financeButton.addActionListener(e -> openFinance());
        editProfileButton.addActionListener(e -> openEditProfile());
        logoutButton.addActionListener(e -> confirmAndLogout());

        setVisible(true);
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.PLAIN, 24));
        button.setPreferredSize(new Dimension(300, 60));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void openTutorRequests() {
        try {
            TutorRequestDialog dialog = new TutorRequestDialog(this, currentTutor);
            dialog.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка открытия заявок: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void openFinance() {
        try {
            TutorFinanceFrame dialog = new TutorFinanceFrame(currentTutor);
            dialog.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка открытия финансов: " + e.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void openEditProfile() {
        EditTutor editFrame = new EditTutor(currentTutor);
        editFrame.setVisible(true);
        editFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refreshTutorDataHttp();
            }
        });
    }

    private void refreshTutorDataHttp() {
        try {
            String url = BASE_URL + "/api/tutor-get?id=" + enc(String.valueOf(currentTutor.getId()));
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            String json = http.send(req, HttpResponse.BodyHandlers.ofString()).body();

            Tutor updatedTutor = parseTutorJson(json);

            if (updatedTutor != null) {
                currentTutor = updatedTutor;
                updateUIWithNewData();

                JOptionPane.showMessageDialog(this,
                        "Данные профиля успешно обновлены!",
                        "Обновление",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Не удалось загрузить обновленные данные профиля. Ответ: " + json,
                        "Ошибка",
                        JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка обновления: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void updateUIWithNewData() {
        welcomeLabel.setText("Добро пожаловать, " + currentTutor.getFirst_name() + "!");
        specializationValue.setText(currentTutor.getSpecialization());
        experienceValue.setText(currentTutor.getExperience_years() + " лет");
        rateValue.setText(String.format("%.0f руб/час", currentTutor.getHourly_rate()));

        revalidate();
        repaint();
    }

    private void confirmAndLogout() {
        String[] options = {"Удалить аккаунт и выйти", "Просто выйти", "Отмена"};
        int choice = JOptionPane.showOptionDialog(this,
                "<html><b>Вы уверены, что хотите выйти?</b><br>" +
                        "Выберите 'Удалить аккаунт и выйти' для полного удаления вашего профиля.<br>" +
                        "Это действие нельзя будет отменить!</html>",
                "Подтверждение выхода",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[2]);

        if (choice == 0) {
            boolean deleted = deleteTutorHttp(currentTutor.getId());
            if (deleted) {
                JOptionPane.showMessageDialog(this,
                        "Ваш аккаунт успешно удален",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();
                new RoleSelectionFrame().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при удалении аккаунта",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        } else if (choice == 1) {
            dispose();
            new RoleSelectionFrame().setVisible(true);
        }
    }

    private boolean deleteTutorHttp(int tutorId) {
        try {
            String body = "id=" + enc(String.valueOf(tutorId));
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/tutor-delete"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            String json = http.send(req, HttpResponse.BodyHandlers.ofString()).body();
            return json != null && json.contains("\"ok\":true");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    private String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private Tutor parseTutorJson(String json) {
        if (json == null) return null;
        if (!json.contains("\"ok\":true")) return null;

        Tutor t = new Tutor();

        t.setId(getInt(json, "\"id\":"));
        t.setFirst_name(getStr(json, "\"first_name\":\""));
        t.setLast_name(getStr(json, "\"last_name\":\""));
        t.setEmail(getStr(json, "\"email\":\""));
        t.setPassword(getStr(json, "\"password\":\""));
        t.setSpecialization(getStr(json, "\"specialization\":\""));
        t.setHourly_rate(getDouble(json, "\"hourly_rate\":"));
        t.setExperience_years(getInt(json, "\"experience_years\":"));

        return t;
    }

    private String getStr(String json, String key) {
        int i = json.indexOf(key);
        if (i < 0) return "";
        i += key.length();
        int j = json.indexOf("\"", i);
        if (j < 0) return "";
        return json.substring(i, j);
    }

    private int getInt(String json, String key) {
        try {
            int i = json.indexOf(key);
            if (i < 0) return 0;
            i += key.length();
            int j = i;
            while (j < json.length() && (Character.isDigit(json.charAt(j)) || json.charAt(j) == '-')) j++;
            return Integer.parseInt(json.substring(i, j));
        } catch (Exception e) {
            return 0;
        }
    }

    private double getDouble(String json, String key) {
        try {
            int i = json.indexOf(key);
            if (i < 0) return 0.0;
            i += key.length();
            int j = i;
            while (j < json.length() && ("0123456789.-".indexOf(json.charAt(j)) >= 0)) j++;
            return Double.parseDouble(json.substring(i, j));
        } catch (Exception e) {
            return 0.0;
        }
    }
}