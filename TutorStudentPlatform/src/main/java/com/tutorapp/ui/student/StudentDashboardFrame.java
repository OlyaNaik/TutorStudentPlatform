package com.tutorapp.ui.student;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import com.tutorapp.model.Student;
import com.tutorapp.ui.common.RoleSelectionFrame;
import com.tutorapp.ui.common.EducationalMaterials;
import com.tutorapp.ui.common.OnlinePlatform;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class StudentDashboardFrame extends JFrame {
    private Student currentStudent;

    private JLabel welcomeLabel;
    private JLabel gradeValue;
    private JLabel subjectValue;
    private JLabel emailValue;

    private final HttpClient http = HttpClient.newHttpClient();
    private final String BASE_URL = "http://26.12.169.215:8080/server";

    public StudentDashboardFrame(Student student) {
        this.currentStudent = student;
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

        JLabel titleLabel = new JLabel("Панель ученика");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        welcomeLabel = new JLabel("Добро пожаловать, " + currentStudent.getFirst_name() + "!");
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new GridLayout(4, 2, 20, 10));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));

        JLabel gradeLabel = new JLabel("Класс/Курс:");
        gradeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        gradeLabel.setForeground(Color.WHITE);
        gradeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        gradeValue = new JLabel(String.valueOf(currentStudent.getGrade()));
        gradeValue.setFont(new Font("SansSerif", Font.PLAIN, 16));
        gradeValue.setForeground(new Color(255, 255, 200));
        gradeValue.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel subjectLabel = new JLabel("Предмет:");
        subjectLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        subjectLabel.setForeground(Color.WHITE);
        subjectLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        subjectValue = new JLabel(currentStudent.getSubjects());
        subjectValue.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subjectValue.setForeground(new Color(255, 255, 200));
        subjectValue.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel emailLabel = new JLabel("Электронная почта:");
        emailLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        emailLabel.setForeground(Color.WHITE);
        emailLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        emailValue = new JLabel(currentStudent.getEmail());
        emailValue.setFont(new Font("SansSerif", Font.PLAIN, 16));
        emailValue.setForeground(new Color(255, 255, 200));
        emailValue.setHorizontalAlignment(SwingConstants.LEFT);
        infoPanel.add(gradeLabel);
        infoPanel.add(gradeValue);
        infoPanel.add(subjectLabel);
        infoPanel.add(subjectValue);
        infoPanel.add(emailLabel);
        infoPanel.add(emailValue);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new GridLayout(3, 2, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));

        JButton materialsButton = createMenuButton("Учебные материалы");
        JButton platformButton = createMenuButton("Онлайн платформа");
        JButton lessonsButton = createMenuButton("Занятия");
        JButton bookingButton = createMenuButton("Запись на занятие");
        JButton editProfileButton = createMenuButton("Редактировать профиль");
        JButton logoutButton = createMenuButton("Выйти");

        buttonPanel.add(materialsButton);
        buttonPanel.add(platformButton);
        buttonPanel.add(lessonsButton);
        buttonPanel.add(bookingButton);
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

        materialsButton.addActionListener(e -> openEducationalMaterials());

        platformButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFrame platformFrame = new JFrame("Онлайн-платформа");
                platformFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

                JPanel drawingPanel = OnlinePlatform.createDrawingPanel();
                platformFrame.add(drawingPanel);

                platformFrame.pack();
                platformFrame.setLocationRelativeTo(null);
                platformFrame.setVisible(true);
            }
        });

        lessonsButton.addActionListener(e -> openLessons());
        bookingButton.addActionListener(e -> openBooking());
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

    private void openEducationalMaterials() {
        EducationalMaterials materialsFrame = new EducationalMaterials();
        materialsFrame.setVisible(true);
    }

    private void openLessons() {
        try {
            LessonsFrame lessonsFrame = new LessonsFrame(currentStudent);
            lessonsFrame.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка открытия календаря занятий: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void openBooking() {
        try {
            BookLessonDialog bookingDialog = new BookLessonDialog(this, currentStudent);
            bookingDialog.setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка открытия окна записи: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    private void openEditProfile() {
        EditStudent editFrame = new EditStudent(currentStudent);
        editFrame.setVisible(true);

        editFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refreshStudentDataHttp();
            }
        });
    }

    private void refreshStudentDataHttp() {
        try {
            String url = BASE_URL + "/api/student-get?id=" + currentStudent.getId();
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            String json = http.send(req, HttpResponse.BodyHandlers.ofString()).body();

            Student updated = parseStudentJson(json);
            if (updated != null) {
                currentStudent = updated;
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
                    "Ошибка обновления профиля: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void updateUIWithNewData() {
        welcomeLabel.setText("Добро пожаловать, " + currentStudent.getFirst_name() + "!");
        gradeValue.setText(String.valueOf(currentStudent.getGrade()));
        subjectValue.setText(currentStudent.getSubjects());
        emailValue.setText(currentStudent.getEmail());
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
            boolean deleted = deleteStudentHttp(currentStudent.getId());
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

    private boolean deleteStudentHttp(int studentId) {
        try {
            String body = "id=" + studentId;

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/api/student-delete"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            String resp = http.send(req, HttpResponse.BodyHandlers.ofString()).body();
            return resp != null && resp.contains("\"ok\":true");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка удаления: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }

    private Student parseStudentJson(String json) {
        if (json == null) return null;
        String s = json.trim();
        if (!s.startsWith("{") || !s.endsWith("}")) return null;

        Student st = new Student();

        st.setId((int) getLongField(s, "id", 0));
        st.setFirst_name(getStringField(s, "first_name", ""));
        st.setLast_name(getStringField(s, "last_name", ""));
        st.setEmail(getStringField(s, "email", ""));
        st.setPassword(getStringField(s, "password", ""));
        st.setGrade(getStringField(s, "grade", ""));
        st.setSubjects(getStringField(s, "subjects", ""));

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
        String num = obj.substring(p).replaceAll("^[^0-9-]*", "").replaceAll("[^0-9-].*$", "");
        if (num.isEmpty()) return def;
        return Long.parseLong(num);
    }
}