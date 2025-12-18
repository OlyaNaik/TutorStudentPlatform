package com.tutorapp.ui.student;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import com.tutorapp.model.Student;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class StudentRegistrationFrame extends JFrame {

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField gradeField;
    private JTextField subjectsField;

    // ====== HTTP ======
    private final HttpClient http = HttpClient.newHttpClient();
    private final String BASE_URL = "http://26.12.169.215:8080/server";

    public StudentRegistrationFrame() {
        setTitle("ОсьмиУм");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon backgroundIcon = new ImageIcon("C:\\Users\\Admin\\Desktop\\TutorStudentPlatform\\wave_background_new.png");

        JLabel backgroundLabel = new JLabel(backgroundIcon);
        backgroundLabel.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Регистрация ученика");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;

        gbc.gridy = 1; gbc.gridx = 0;
        JLabel firstNameLabel = new JLabel("Имя:");
        firstNameLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        firstNameLabel.setForeground(Color.WHITE);
        formPanel.add(firstNameLabel, gbc);

        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        firstNameField = new JTextField(20);
        firstNameField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        firstNameField.setPreferredSize(new Dimension(300, 35));
        formPanel.add(firstNameField, gbc);

        gbc.gridy = 2; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        JLabel lastNameLabel = new JLabel("Фамилия:");
        lastNameLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lastNameLabel.setForeground(Color.WHITE);
        formPanel.add(lastNameLabel, gbc);

        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        lastNameField = new JTextField(20);
        lastNameField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lastNameField.setPreferredSize(new Dimension(300, 35));
        formPanel.add(lastNameField, gbc);

        gbc.gridy = 3; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        emailLabel.setForeground(Color.WHITE);
        formPanel.add(emailLabel, gbc);

        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        emailField = new JTextField(20);
        emailField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        emailField.setPreferredSize(new Dimension(300, 35));
        formPanel.add(emailField, gbc);

        gbc.gridy = 4; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        JLabel passwordLabel = new JLabel("Пароль:");
        passwordLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        passwordLabel.setForeground(Color.WHITE);
        formPanel.add(passwordLabel, gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        passwordField.setPreferredSize(new Dimension(300, 35));
        formPanel.add(passwordField, gbc);

        gbc.gridy = 5; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        JLabel gradeLabel = new JLabel("Класс:");
        gradeLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        gradeLabel.setForeground(Color.WHITE);
        formPanel.add(gradeLabel, gbc);

        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        gradeField = new JTextField(20);
        gradeField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        gradeField.setPreferredSize(new Dimension(300, 35));
        formPanel.add(gradeField, gbc);

        gbc.gridy = 6; gbc.gridx = 0; gbc.anchor = GridBagConstraints.EAST;
        JLabel subjectsLabel = new JLabel("Предметы (через запятую):");
        subjectsLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subjectsLabel.setForeground(Color.WHITE);
        formPanel.add(subjectsLabel, gbc);

        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        subjectsField = new JTextField(20);
        subjectsField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subjectsField.setPreferredSize(new Dimension(300, 35));
        formPanel.add(subjectsField, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));

        JButton registerButton = new JButton("Зарегистрироваться");
        registerButton.setFont(new Font("SansSerif", Font.BOLD, 20));
        registerButton.setPreferredSize(new Dimension(250, 50));
        registerButton.setBackground(new Color(76, 175, 80));
        registerButton.setForeground(Color.WHITE);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton cancelButton = new JButton("Отмена");
        cancelButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        cancelButton.setPreferredSize(new Dimension(150, 40));
        cancelButton.setBackground(new Color(244, 67, 54));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        gbc.gridy = 7;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(buttonPanel, gbc);

        JPanel formContainer = new JPanel();
        formContainer.setOpaque(false);
        formContainer.add(formPanel);

        backgroundLabel.add(formContainer, BorderLayout.CENTER);
        add(backgroundLabel);

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerStudentHttp();
            }
        });

        cancelButton.addActionListener(e -> goBackToLogin());

        setVisible(true);
    }

    private void registerStudentHttp() {
        try {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String grade = gradeField.getText().trim();
            String subjects = subjectsField.getText().trim();
            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() ||
            password.isEmpty() || grade.isEmpty() || subjects.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Пожалуйста, заполните все поля!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(this,
                        "Пожалуйста, введите корректный email!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (password.length() < 6) {
                JOptionPane.showMessageDialog(this,
                        "Пароль должен содержать минимум 6 символов!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String body =
                    "first_name=" + enc(firstName) +
                            "&last_name=" + enc(lastName) +
                            "&email=" + enc(email) +
                            "&password=" + enc(password) +
                            "&grade=" + enc(grade) +
                            "&subjects=" + enc(subjects);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/student-register"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            String json = http.send(req, HttpResponse.BodyHandlers.ofString()).body();

            Student registered = parseStudentJson(json);

            if (registered != null) {
                JOptionPane.showMessageDialog(this,
                        "Регистрация успешно завершена!",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();
                new StudentDashboardFrame(registered);

            } else {
                JOptionPane.showMessageDialog(this,
                        "Ошибка регистрации. Ответ сервера: " + json,
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка при регистрации: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private Student parseStudentJson(String json) {
        if (json == null) return null;
        String s = json.trim();
        if (!s.contains("\"ok\":true")) return null;
        int idx = s.indexOf("\"student\":");
        if (idx < 0) return null;
        int start = s.indexOf("{", idx);
        int end = s.lastIndexOf("}");
        if (start < 0 || end <= start) return null;

        String obj = s.substring(start, end + 1);

        Student st = new Student();
        st.setId((int) getLongField(obj, "id", 0));
        st.setFirst_name(getStringField(obj, "first_name", ""));
        st.setLast_name(getStringField(obj, "last_name", ""));
        st.setEmail(getStringField(obj, "email", ""));
        st.setPassword(getStringField(obj, "password", ""));
        st.setGrade(getStringField(obj, "grade", ""));
        st.setSubjects(getStringField(obj, "subjects", ""));
        if (st.getId() <= 0) return null;
        return st;
    }

    private String getStringField(String obj, String key, String def) {
        String needle = "\"" + key + "\":";
        int i = obj.indexOf(needle);
        if (i < 0) return def;
        int p = i + needle.length();
        while (p < obj.length() && Character.isWhitespace(obj.charAt(p))) p++;
        if (p >= obj.length() || obj.charAt(p) != '\"') return def;
        p++;
        StringBuilder sb = new StringBuilder();
        while (p < obj.length()) {
            char c = obj.charAt(p);
            if (c == '\\') {
                if (p + 1 < obj.length()) {
                    sb.append(obj.charAt(p + 1));
                    p += 2;
                    continue;
                }
            }
            if (c == '\"') break;
            sb.append(c);
            p++;
        }
        return sb.toString();
    }

    private long getLongField(String obj, String key, long def) {
        String needle = "\"" + key + "\":";
        int i = obj.indexOf(needle);
        if (i < 0) return def;
        int p = i + needle.length();
        String tail = obj.substring(p);
        String num = tail.replaceAll("^[^0-9-]*", "").replaceAll("[^0-9-].*$", "");
        if (num.isEmpty()) return def;
        return Long.parseLong(num);
    }

    private void goBackToLogin() {
        dispose();
        new StudentLoginFrame();
    }
}