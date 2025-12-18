package com.tutorapp.ui.tutor;

import com.tutorapp.model.Tutor;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class TutorRegistrationFrame extends JFrame {

    private static final String BASE_URL = "http://26.12.169.215:8080/server";

    private final HttpClient http = HttpClient.newHttpClient();

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField specializationField;
    private JTextField hourlyRateField;
    private JTextField experienceField;

    public TutorRegistrationFrame() {
        setTitle("ОсьмиУм");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon backgroundIcon = new ImageIcon("C:\\Users\\Admin\\Desktop\\TutorStudentPlatform\\wave_background_new.png");
        JLabel backgroundLabel = new JLabel(backgroundIcon);
        backgroundLabel.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Регистрация репетитора");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.EAST;

        gbc.gridy = 1; gbc.gridx = 0;
        formPanel.add(label("Имя:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        firstNameField = field();
        formPanel.add(firstNameField, gbc);

        gbc.gridy = 2; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(label("Фамилия:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        lastNameField = field();
        formPanel.add(lastNameField, gbc);

        gbc.gridy = 3; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(label("Email:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        emailField = field();
        formPanel.add(emailField, gbc);

        gbc.gridy = 4; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(label("Пароль:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        formPanel.add(passwordField, gbc);

        gbc.gridy = 5; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(label("Специализация:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        specializationField = field();
        formPanel.add(specializationField, gbc);

        gbc.gridy = 6; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(label("Часовая ставка (₽):"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        hourlyRateField = field();
        formPanel.add(hourlyRateField, gbc);

        gbc.gridy = 7; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(label("Опыт работы (лет):"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        experienceField = field();
        formPanel.add(experienceField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setOpaque(false);
        JButton registerButton = new JButton("Зарегистрироваться");
        registerButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        registerButton.setPreferredSize(new Dimension(250, 50));
        registerButton.setBackground(new Color(76, 175, 80));
        registerButton.setForeground(Color.WHITE);

        JButton cancelButton = new JButton("Отмена");
        cancelButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        cancelButton.setPreferredSize(new Dimension(150, 40));
        cancelButton.setBackground(new Color(244, 67, 54));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        gbc.gridy = 8; gbc.gridx = 0; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(buttonPanel, gbc);

        JPanel formContainer = new JPanel();
        formContainer.setOpaque(false);
        formContainer.add(formPanel);

        backgroundLabel.add(formContainer, BorderLayout.CENTER);
        add(backgroundLabel);

        registerButton.addActionListener(e -> registerTutorHTTP());
        cancelButton.addActionListener(e -> { dispose(); new TutorLoginFrame(); });

        setVisible(true);
    }

    private JLabel label(String s) {
        JLabel l = new JLabel(s);
        l.setFont(new Font("SansSerif", Font.PLAIN, 18));
        l.setForeground(Color.WHITE);
        return l;
    }

    private JTextField field() {
        JTextField f = new JTextField(20);
        f.setFont(new Font("SansSerif", Font.PLAIN, 16));
        f.setPreferredSize(new Dimension(300, 35));
        return f;
    }

    private void registerTutorHTTP() {
        try {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String specialization = specializationField.getText().trim();
            String rateStr = hourlyRateField.getText().trim();
            String expStr = experienceField.getText().trim();

            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() ||
            password.isEmpty() || specialization.isEmpty() || rateStr.isEmpty() || expStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Заполните все поля!", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(this, "Введите корректный email!", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (password.length() < 6) {
                JOptionPane.showMessageDialog(this, "Пароль минимум 6 символов!", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double hourlyRate;
            int experience;
            try {
                hourlyRate = Double.parseDouble(rateStr.replace(",", "."));
                experience = Integer.parseInt(expStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ставка и опыт должны быть числами!", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (hourlyRate <= 0) {
                JOptionPane.showMessageDialog(this, "Ставка должна быть > 0", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (experience < 0 || experience > 60) {
                JOptionPane.showMessageDialog(this, "Опыт должен быть 0..60", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String body =
                    "first_name=" + enc(firstName) +
                            "&last_name=" + enc(lastName) +
                            "&email=" + enc(email) +
                            "&password=" + enc(password) +
                            "&specialization=" + enc(specialization) +
                            "&hourly_rate=" + enc(String.valueOf(hourlyRate)) +
                            "&experience_years=" + enc(String.valueOf(experience));

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/tutors/register"))
                    .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

            if (resp.statusCode() != 200) {
                JOptionPane.showMessageDialog(this,
                        "Сервер вернул ошибку: " + resp.statusCode() + "\n" + resp.body(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Tutor tutor = parseTutorJson(resp.body());
            if (tutor == null) {
                JOptionPane.showMessageDialog(this,
                        "Не смогли распарсить ответ сервера:\n" + resp.body(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this, "Регистрация успешна!", "Успех", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new TutorDashboardFrame(tutor);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static Tutor parseTutorJson(String json) {
        try {
            String j = json.trim();
            if (!j.startsWith("{") || !j.endsWith("}")) return null;

            Tutor t = new Tutor();
            t.setId((int) getLong(j, "id"));
            t.setFirst_name(getString(j, "first_name"));
            t.setLast_name(getString(j, "last_name"));
            t.setEmail(getString(j, "email"));
            t.setPassword(getString(j, "password"));
            t.setSpecialization(getString(j, "specialization"));
            t.setHourly_rate(getDouble(j, "hourly_rate"));
            t.setExperience_years((int) getLong(j, "experience_years"));
            return t;
        } catch (Exception e) {
            return null;
        }
    }

    private static String getString(String json, String key) {
        String p = "\"" + key + "\":";
        int i = json.indexOf(p);
        if (i < 0) return null;
        i += p.length();
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        if (json.charAt(i) != '"') return null;
        int start = ++i;
        StringBuilder sb = new StringBuilder();
        while (i < json.length()) {
            char c = json.charAt(i++);
            if (c == '\\') {
                if (i < json.length()) sb.append(json.charAt(i++));
            } else if (c == '"') {
                break;
            } else sb.append(c);
        }
        return sb.toString();
    }
    private static long getLong(String json, String key) {
        String p = "\"" + key + "\":";
        int i = json.indexOf(p);
        if (i < 0) return 0;
        i += p.length();
        while (i < json.length() && (json.charAt(i) == ' ')) i++;
        int start = i;
        while (i < json.length() && "-0123456789".indexOf(json.charAt(i)) >= 0) i++;
        return Long.parseLong(json.substring(start, i));
    }

    private static double getDouble(String json, String key) {
        String p = "\"" + key + "\":";
        int i = json.indexOf(p);
        if (i < 0) return 0;
        i += p.length();
        while (i < json.length() && (json.charAt(i) == ' ')) i++;
        int start = i;
        while (i < json.length() && "-0123456789.".indexOf(json.charAt(i)) >= 0) i++;
        return Double.parseDouble(json.substring(start, i));
    }
}