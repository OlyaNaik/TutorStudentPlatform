package com.tutorapp.ui.student;

import com.tutorapp.model.Student;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class EditStudent extends JFrame {
    private Student currentStudent;

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField gradeField;
    private JTextField subjectsField;

    private final HttpClient http = HttpClient.newHttpClient();

    private final String BASE_URL = "http://26.12.169.215:8080/server";

    public EditStudent(Student student) {
        this.currentStudent = student;

        initializeUI();
        loadStudentData();
    }

    private void initializeUI() {
        setTitle("Редактирование профиля");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 350);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Имя:"), gbc);

        gbc.gridx = 1;
        firstNameField = new JTextField(20);
        formPanel.add(firstNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Фамилия:"), gbc);

        gbc.gridx = 1;
        lastNameField = new JTextField(20);
        formPanel.add(lastNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        emailField = new JTextField(20);
        formPanel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Пароль:"), gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        formPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("Класс/Курс:"), gbc);

        gbc.gridx = 1;
        gradeField = new JTextField(20);
        formPanel.add(gradeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("Предметы:"), gbc);

        gbc.gridx = 1;
        subjectsField = new JTextField(20);
        formPanel.add(subjectsField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> saveChanges());

        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadStudentData() {
        firstNameField.setText(currentStudent.getFirst_name());
        lastNameField.setText(currentStudent.getLast_name());
        emailField.setText(currentStudent.getEmail());
        passwordField.setText(currentStudent.getPassword());
        gradeField.setText(currentStudent.getGrade());
        subjectsField.setText(currentStudent.getSubjects());
    }

    private void saveChanges() {
        try {
            if (!validateFields()) return;
            currentStudent.setFirst_name(firstNameField.getText().trim());
            currentStudent.setLast_name(lastNameField.getText().trim());
            currentStudent.setEmail(emailField.getText().trim());
            currentStudent.setPassword(new String(passwordField.getPassword()));
            currentStudent.setGrade(gradeField.getText().trim());
            currentStudent.setSubjects(subjectsField.getText().trim());

            boolean success = updateStudentOnServer(currentStudent);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Профиль успешно обновлен!",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при обновлении профиля (сервер вернул ok=false)",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private boolean updateStudentOnServer(Student s) throws Exception {
        String body =
                "id=" + s.getId() +
                        "&first_name=" + enc(s.getFirst_name()) +
                        "&last_name=" + enc(s.getLast_name()) +
                        "&email=" + enc(s.getEmail()) +
                        "&password=" + enc(s.getPassword()) +
                        "&grade=" + enc(s.getGrade()) +
                        "&subjects=" + enc(s.getSubjects());

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/student-update"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        String resp = http.send(req, HttpResponse.BodyHandlers.ofString()).body();

        return resp != null && resp.contains("\"ok\":true");
    }

    private String enc(String s) {
        if (s == null) s = "";
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private boolean validateFields() {
        if (firstNameField.getText().trim().isEmpty()
        || lastNameField.getText().trim().isEmpty()
        || emailField.getText().trim().isEmpty()
        || passwordField.getPassword().length == 0
        || gradeField.getText().trim().isEmpty()
        || subjectsField.getText().trim().isEmpty()) {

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

        return true;
    }
}