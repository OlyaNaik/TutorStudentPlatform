package com.tutorapp.ui.student;

import com.tutorapp.model.Student;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class StudentLoginForm extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    // ====== HTTP ======
    private final HttpClient http = HttpClient.newHttpClient();

    private final String BASE_URL = "http://26.12.169.215:8080/server";

    public StudentLoginForm() {
        setTitle("ОсьмиУм - Вход");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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

        JLabel titleLabel = new JLabel("Вход для ученика");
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
                performLoginHttp();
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

    private void performLoginHttp() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Пожалуйста, заполните все поля!",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this,
                    "Пожалуйста, введите корректный email адрес!",
                    "Ошибка",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String body =
                    "email=" + enc(email) +
                            "&password=" + enc(password);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/student-login"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            String json = http.send(req, HttpResponse.BodyHandlers.ofString()).body();

            Student student = parseStudentJson(json);

            if (student != null) {
                this.dispose();
                new StudentDashboardFrame(student);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Неверный email или пароль",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка входа: " + e.getMessage(),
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
        // вырежем объект student:{...}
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

    private void goBack() {
        this.dispose();
        new StudentLoginFrame();
    }
}