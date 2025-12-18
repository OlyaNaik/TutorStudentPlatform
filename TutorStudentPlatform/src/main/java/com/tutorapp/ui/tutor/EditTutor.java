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

public class EditTutor extends JFrame {
    private Tutor currentTutor;

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField specializationField;
    private JTextField hourlyRateField;
    private JTextField experienceField;

    private final HttpClient http = HttpClient.newHttpClient();

    private final String BASE_URL = "http://26.12.169.215:8080/server";

    public EditTutor(Tutor tutor) {
        this.currentTutor = tutor;

        initializeUI();
        loadTutorData();
    }

    private void initializeUI() {
        setTitle("Редактирование профиля");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Имя:"), gbc);
        gbc.gridx = 1;
        firstNameField = new JTextField(20);
        formPanel.add(firstNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Фамилия:"), gbc);
        gbc.gridx = 1;
        lastNameField = new JTextField(20);
        formPanel.add(lastNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        formPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Пароль:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Специализация:"), gbc);
        gbc.gridx = 1;
        specializationField = new JTextField(20);
        formPanel.add(specializationField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Ставка (руб/час):"), gbc);
        gbc.gridx = 1;
        hourlyRateField = new JTextField(20);
        formPanel.add(hourlyRateField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Опыт (лет):"), gbc);
        gbc.gridx = 1;
        experienceField = new JTextField(20);
        formPanel.add(experienceField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> saveChangesHttp());

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);
    }

    private void loadTutorData() {
        firstNameField.setText(currentTutor.getFirst_name());
        lastNameField.setText(currentTutor.getLast_name());
        emailField.setText(currentTutor.getEmail());
        passwordField.setText(currentTutor.getPassword());
        specializationField.setText(currentTutor.getSpecialization());
        hourlyRateField.setText(String.valueOf(currentTutor.getHourly_rate()));
        experienceField.setText(String.valueOf(currentTutor.getExperience_years()));
    }
    private void saveChangesHttp() {
        try {
            if (!validateFields()) return;

            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String specialization = specializationField.getText().trim();
            double hourlyRate = Double.parseDouble(hourlyRateField.getText().trim());
            int experience = Integer.parseInt(experienceField.getText().trim());

            String body =
                    "id=" + enc(String.valueOf(currentTutor.getId())) +
                            "&first_name=" + enc(firstName) +
                            "&last_name=" + enc(lastName) +
                            "&email=" + enc(email) +
                            "&password=" + enc(password) +
                            "&specialization=" + enc(specialization) +
                            "&hourly_rate=" + enc(String.valueOf(hourlyRate)) +
                            "&experience_years=" + enc(String.valueOf(experience));

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/tutor-update"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            String json = http.send(req, HttpResponse.BodyHandlers.ofString()).body();

            if (json != null && json.contains("\"ok\":true")) {

                currentTutor.setFirst_name(firstName);
                currentTutor.setLast_name(lastName);
                currentTutor.setEmail(email);
                currentTutor.setPassword(password);
                currentTutor.setSpecialization(specialization);
                currentTutor.setHourly_rate(hourlyRate);
                currentTutor.setExperience_years(experience);

                JOptionPane.showMessageDialog(this,
                        "Профиль успешно обновлен!",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при обновлении. Ответ сервера: " + json,
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Проверьте правильность ввода чисел (ставка, опыт)",
                    "Ошибка ввода",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private boolean validateFields() {
        if (firstNameField.getText().trim().isEmpty()
        || lastNameField.getText().trim().isEmpty()
        || emailField.getText().trim().isEmpty()
        || passwordField.getPassword().length == 0
        || specializationField.getText().trim().isEmpty()
        || hourlyRateField.getText().trim().isEmpty()
        || experienceField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Все поля должны быть заполнены!",
                    "Ошибка валидации",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        String email = emailField.getText().trim();
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this,
                    "Введите корректный email адрес",
                    "Ошибка валидации",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            double rate = Double.parseDouble(hourlyRateField.getText().trim());
            int experience = Integer.parseInt(experienceField.getText().trim());

            if (rate <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Ставка должна быть положительным числом",
                        "Ошибка валидации",
                        JOptionPane.WARNING_MESSAGE);
                return false;
            }

            if (experience < 0 || experience > 50) {
                JOptionPane.showMessageDialog(this,
                        "Опыт должен быть от 0 до 50 лет",
                        "Ошибка валидации",
                        JOptionPane.WARNING_MESSAGE);
                return false;
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Проверьте правильность ввода чисел",
                    "Ошибка валидации",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }
}