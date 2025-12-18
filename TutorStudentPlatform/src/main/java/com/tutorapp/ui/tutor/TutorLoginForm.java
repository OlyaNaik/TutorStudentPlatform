package com.tutorapp.ui.tutor;

import com.tutorapp.model.Tutor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.nio.charset.StandardCharsets;

public class TutorLoginForm extends JFrame {

    private static final String BASE_URL = "http://26.12.169.215:8080/server";

    private final HttpClient http = HttpClient.newHttpClient();

    private JTextField emailField;
    private JPasswordField passwordField;

    public TutorLoginForm() {
        setTitle("ОсьмиУм - Вход");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon backgroundIcon = new ImageIcon("C:\\Users\\Admin\\Desktop\\TutorStudentPlatform\\wave_background_new.png");
        JLabel backgroundLabel = new JLabel(backgroundIcon);
        backgroundLabel.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridwidth = 2;

        JLabel titleLabel = new JLabel("Вход для репетитора");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(titleLabel, gbc);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        emailLabel.setForeground(Color.WHITE);

        emailField = new JTextField(20);
        emailField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        emailField.setPreferredSize(new Dimension(250, 35));

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        mainPanel.add(emailLabel, gbc);

        gbc.gridx = 1;
        mainPanel.add(emailField, gbc);

        JLabel passwordLabel = new JLabel("Пароль:");
        passwordLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        passwordLabel.setForeground(Color.WHITE);

        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        passwordField.setPreferredSize(new Dimension(250, 35));

        gbc.gridy = 2;
        gbc.gridx = 0;
        mainPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);

        JButton loginButton = new JButton("Войти");
        loginButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        loginButton.setPreferredSize(new Dimension(120, 40));
        loginButton.setBackground(new Color(60, 179, 113));
        loginButton.setForeground(Color.WHITE);

        JButton backButton = new JButton("Назад");
        backButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        backButton.setPreferredSize(new Dimension(120, 40));
        backButton.setBackground(new Color(169, 169, 169));
        backButton.setForeground(Color.WHITE);

        buttonPanel.add(loginButton);
        buttonPanel.add(backButton);

        gbc.gridwidth = 2;
        gbc.gridy = 3;
        gbc.gridx = 0;
        mainPanel.add(buttonPanel, gbc);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin();
            }
        });
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                goBack();
            }
        });

        backgroundLabel.add(mainPanel, BorderLayout.CENTER);
        add(backgroundLabel);

        setVisible(true);
    }

    private void performLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Заполните все поля",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this,
                    "Введите корректный email",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String bodyJson =
                    "{\"email\":\"" + escapeJson(email) + "\"," +
                            "\"password\":\"" + escapeJson(password) + "\"}";

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/tutor-login"))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(bodyJson, StandardCharsets.UTF_8))
                    .build();

            String resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).body();

            if (resp.contains("\"ok\":true")) {
                Tutor tutor = parseTutorFromJson(resp);
                if (tutor == null) {
                    JOptionPane.showMessageDialog(this, "Сервер вернул некорректные данные", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                this.dispose();
                new TutorDashboardFrame(tutor);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Неверный email или пароль",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка подключения к серверу: " + ex.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private Tutor parseTutorFromJson(String json) {
        try {
            int tStart = json.indexOf("\"tutor\":");
            if (tStart < 0) return null;

            int brace1 = json.indexOf("{", tStart);
            int brace2 = json.indexOf("}", brace1);
            if (brace1 < 0 || brace2 < 0) return null;

            String t = json.substring(brace1, brace2 + 1);

            Tutor tutor = new Tutor();
            tutor.setId(getInt(t, "id"));
            tutor.setFirst_name(getString(t, "first_name"));
            tutor.setLast_name(getString(t, "last_name"));
            tutor.setEmail(getString(t, "email"));
            tutor.setPassword(getString(t, "password"));
            tutor.setSpecialization(getString(t, "specialization"));
            tutor.setHourly_rate(getDouble(t, "hourly_rate"));
            tutor.setExperience_years(getInt(t, "experience_years"));

            return tutor;
        } catch (Exception e) {
            return null;
        }
    }

    private static String getString(String json, String key) {
        String pat = "\"" + key + "\":\"";
        int i = json.indexOf(pat);
        if (i < 0) return "";
        int s = i + pat.length();
        int e = json.indexOf("\"", s);
        if (e < 0) return "";
        return unescapeJson(json.substring(s, e));
    }
    private static int getInt(String json, String key) {
        String pat = "\"" + key + "\":";
        int i = json.indexOf(pat);
        if (i < 0) return 0;
        int s = i + pat.length();
        int e = findValueEnd(json, s);
        return Integer.parseInt(json.substring(s, e).trim());
    }

    private static double getDouble(String json, String key) {
        String pat = "\"" + key + "\":";
        int i = json.indexOf(pat);
        if (i < 0) return 0.0;
        int s = i + pat.length();
        int e = findValueEnd(json, s);
        return Double.parseDouble(json.substring(s, e).trim());
    }

    private static int findValueEnd(String json, int start) {
        int comma = json.indexOf(",", start);
        int brace = json.indexOf("}", start);
        if (comma < 0) return brace;
        return Math.min(comma, brace);
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private void goBack() {
        this.dispose();
        new TutorLoginFrame();
    }
}